package com.example.data.firebase

import android.util.Log
import com.example.data.model.JobListing
import com.example.data.model.SalaryReport
import com.example.data.model.School
import com.example.data.model.SchoolReview
import com.example.data.model.SchoolWithLiveMetrics
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.Locale

private const val TAG = "AiInsightsRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
  "unavailable",
  "overloaded",
  "high demand",
  "resource exhausted",
  "resource_exhausted",
  "quota",
  "rate limit",
  "too many requests",
  "deadline exceeded",
)

data class NaturalSearchFilters(
  val queryText: String = "",
  val city: String = "",
  val state: String = "",
  val board: String = "",
  val schoolType: String = "",
  val minRating: Double = 0.0,
  val summaryNote: String = "",
)

class AiInsightsRepository {
  private fun createTextModel(modelName: String, level: ThinkingLevel): GenerativeModel =
    Firebase.ai.generativeModel(
      modelName = modelName,
      generationConfig = generationConfig {
        thinkingConfig = thinkingConfig {
          thinkingLevel = level
        }
      },
    )

  private val searchSchema = Schema.obj(
    properties = mapOf(
      "queryText" to Schema.string(description = "Keyword or school name if specified, else empty string"),
      "city" to Schema.string(description = "Indian city name if specified, else empty string"),
      "state" to Schema.string(description = "Indian state or UT name if specified, else empty string"),
      "board" to Schema.string(description = "Board: CBSE, ICSE, CISCE, IB, Cambridge, State Board, or empty"),
      "schoolType" to Schema.string(description = "Type: Private, Government, Aided, International, Kendriya Vidyalaya, Jawahar Navodaya Vidyalaya, Religious/Minority, or empty"),
      "minRating" to Schema.double(description = "Minimum star rating 0.0 to 5.0 if quality is requested"),
      "summaryNote" to Schema.string(description = "Short explanation of interpreted filters"),
    ),
  )

  private fun createSearchModel(modelName: String, level: ThinkingLevel): GenerativeModel =
    Firebase.ai.generativeModel(
      modelName = modelName,
      generationConfig = generationConfig {
        responseMimeType = "application/json"
        responseSchema = searchSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
          thinkingLevel = level
        }
      },
    )

  private val primaryTextModel by lazy { createTextModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
  private val fallbackTextModel by lazy { createTextModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }
  private val primarySearchModel by lazy { createSearchModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
  private val fallbackSearchModel by lazy { createSearchModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

  private fun isTransientAiFailure(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) return true
    if (e is ServerException) {
      val message = e.message.orEmpty().lowercase()
      if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
        return false
      }
      return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
        TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
    }
    return false
  }

  private suspend fun <T> runWithFallback(
    primary: GenerativeModel,
    fallback: GenerativeModel,
    block: suspend (GenerativeModel) -> T,
  ): T {
    try {
      return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientAiFailure(e)) throw e
      Log.w(TAG, "Primary model hit transient error; falling back", e)
    }
    return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
  }

  suspend fun parseNaturalLanguageSchoolSearch(naturalQuery: String): Result<NaturalSearchFilters> {
    if (naturalQuery.isBlank()) return Result.success(NaturalSearchFilters())
    return try {
      val prompt = """
        Convert this Indian school search query into structured search filters.
        Query: "$naturalQuery"
        Only pick board from [CBSE, ICSE, CISCE, IB, Cambridge, State Board] if mentioned.
        If user asks for "good", "top", or "well rated" teacher reviews, set minRating to 3.8.
      """.trimIndent()
      val jsonString = runWithFallback(primarySearchModel, fallbackSearchModel) { model ->
        val buffer = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
          buffer.append(chunk.text.orEmpty())
        }
        buffer.toString()
      }
      val json = JSONObject(jsonString)
      Result.success(
        NaturalSearchFilters(
          queryText = json.optString("queryText", ""),
          city = json.optString("city", ""),
          state = json.optString("state", ""),
          board = json.optString("board", ""),
          schoolType = json.optString("schoolType", ""),
          minRating = json.optDouble("minRating", 0.0),
          summaryNote = json.optString("summaryNote", "AI-interpreted search filters"),
        ),
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e(TAG, "Natural-language search failed", e)
      Result.failure(e)
    }
  }

  fun streamReviewSummary(
    school: School,
    reviews: List<SchoolReview>,
  ): Flow<String> = flow {
    require(reviews.isNotEmpty()) {
      "Cannot generate an AI review summary without submitted reviews."
    }
    val digest = reviews.take(15).mapIndexed { index, r ->
      "Review ${index + 1} (${r.employeeStatus}, ${r.designation}, Overall ${r.overallRating}/5, Work-Life ${r.workLifeRating}/5, Salary ${r.salaryRating}/5, Mgmt ${r.managementRating}/5): Pros: ${r.pros} | Cons: ${r.cons} | Advice: ${r.adviceToManagement}"
    }.joinToString("\n")

    val prompt = """
      You are SchoolScope AI analyzing ${reviews.size} actual anonymous employee reviews for "${school.name}" (${school.city}, ${school.state}, ${school.board}).
      STRICT RULES:
      - Base your analysis ONLY on the ${reviews.size} submitted reviews below. Never invent facts, ratings, or salaries.
      - If sample size < 3, explicitly note low sample confidence.
      - Format with these exact 6 concise plain-text headings:
        1. What employees appreciate most
        2. Most frequently reported concerns
        3. Management strengths
        4. Workplace culture
        5. Salary satisfaction
        6. Common employee recommendations
      Keep total output around 150-200 words.

      Submitted Reviews:
      $digest
    """.trimIndent()

    streamFromModels(prompt) { emit(it) }
  }

  fun streamSalaryInsights(salaries: List<SalaryReport>, filterLabel: String): Flow<String> = flow {
    require(salaries.isNotEmpty()) { "Submit at least one salary entry to analyze trends." }
    val digest = salaries.take(20).joinToString("\n") { s ->
      "${s.designation} at ${s.schoolName} (${s.city}): ₹${s.monthlySalaryInr}/mo, ${s.experienceYears} yrs exp, ${s.employmentType}, Verified=${s.verified}"
    }
    val prompt = """
      Analyze these real Indian school salary records ($filterLabel, sample=${salaries.size}). Never fabricate numbers outside this dataset.
      Give a concise 3-bullet summary covering pay range, experience progression, and verified vs self-reported parity.
      Data:
      $digest
    """.trimIndent()

    streamFromModels(prompt) { emit(it) }
  }

  fun streamJobRecommendations(
    candidateDesignation: String,
    candidateCity: String,
    jobs: List<JobListing>,
  ): Flow<String> = flow {
    require(jobs.isNotEmpty()) { "No open school vacancies available to match right now." }
    val jobDigest = jobs.take(15).joinToString("\n") { j ->
      "- ${j.title} at ${j.schoolName} (${j.city}, ${j.board}, ${j.employmentType}, ₹${j.minSalaryInr}–₹${j.maxSalaryInr}/mo, ${j.minExperienceYears}+ yrs)"
    }
    val prompt = """
      Recommend the best matching school jobs from the real open listings below for an educator targeting "$candidateDesignation" near "$candidateCity".
      Never invent jobs. Reference only the listings provided below and explain why they fit in 3 crisp bullets.
      Open Listings:
      $jobDigest
    """.trimIndent()

    streamFromModels(prompt) { emit(it) }
  }

  fun streamResumeCoachFeedback(profile: UserProfile, targetJobs: List<JobListing>): Flow<String> = flow {
    val jobContext = if (targetJobs.isEmpty()) "No open jobs listed yet."
    else targetJobs.take(8).joinToString("\n") { "- ${it.title} (${it.board}, ${it.city}, ${it.requirements})" }
    val prompt = """
      You are SchoolScope AI Career Coach for Indian school teachers and staff.
      Evaluate this educator profile and provide 4 specific, actionable resume & interview prep suggestions tailored to Indian CBSE/ICSE/IB school hiring (such as NEP 2020 pedagogy, demo lesson tips, TET/CTET/B.Ed highlights).
      Profile:
      - Role: ${profile.designation.ifBlank { "School Teacher" }}
      - Experience: ${profile.experienceYears} years
      - Qualifications: ${profile.qualifications.ifBlank { "Not specified" }}
      - Skills: ${profile.skillsSummary.ifBlank { "Not specified" }}
      - Resume Summary: ${profile.resumeSummary.ifBlank { "Not provided yet" }}
      Sample Open Vacancies:
      $jobContext
    """.trimIndent()

    streamFromModels(prompt) { emit(it) }
  }

  fun streamSchoolScopeAssistantReply(
    question: String,
    schools: List<SchoolWithLiveMetrics>,
    reviews: List<SchoolReview>,
    salaries: List<SalaryReport>,
    jobs: List<JobListing>,
    userProfile: UserProfile?,
  ): Flow<String> = flow {
    require(question.isNotBlank()) { "Enter a question for SchoolScope AI." }

    val schoolContext = if (schools.isEmpty()) {
      "No schools currently in the directory."
    } else {
      schools.take(20).joinToString("\n") { s ->
        val ratingStr = if (s.employeeReviewCount > 0) String.format(Locale.US, "%.1f/5 (%d reviews)", s.overallRating, s.employeeReviewCount) else "0 reviews yet"
        val cultureStr = if (s.cultureIndex.hasSufficientData) "Culture ${s.cultureIndex.score}/100" else "Culture insufficient data"
        "- ${s.school.name} | ${s.school.city}, ${s.school.state} | ${s.school.board} (${s.school.schoolType}) | Rating: $ratingStr | Work-Life: ${String.format(Locale.US, "%.1f", s.workLifeRating)} | Mgmt: ${String.format(Locale.US, "%.1f", s.managementRating)} | $cultureStr | Open jobs: ${s.openVacanciesCount}"
      }
    }

    val reviewSnippets = reviews.take(15).joinToString("\n") { r ->
      "- ${r.schoolName} (${r.designation}, ${r.overallRating}/5): Pros=${r.pros.take(120)} | Cons=${r.cons.take(120)}"
    }

    val salarySnippets = salaries.take(15).joinToString("\n") { sal ->
      "- ${sal.designation} at ${sal.schoolName} (${sal.city}): ₹${sal.monthlySalaryInr}/mo, ${sal.experienceYears} yrs exp (${if (sal.verified) "Verified" else "Reported"})"
    }

    val jobSnippets = jobs.take(12).joinToString("\n") { j ->
      "- ${j.title} at ${j.schoolName} (${j.city}, ${j.board}, ₹${j.minSalaryInr}–₹${j.maxSalaryInr}/mo)"
    }

    val prompt = """
      You are SchoolScope AI, an authoritative assistant for India's school transparency and educator career platform.
      GROUNDING RULES (CRITICAL):
      1. Answer using ONLY the actual platform data below whenever referring to specific schools, ratings, salaries, or open jobs.
      2. Cite exact school names and review counts (e.g., "0 reviews yet" or "4.2/5 across 3 reviews").
      3. Explicitly communicate uncertainty if there are 0 or fewer than 2 reviews or salary reports for a requested school/city. Never invent ratings, salaries, or jobs.
      4. If the user asks general preparation advice (e.g., "What questions should I ask before joining a school?"), combine practical Indian school guidance with any relevant signals from the data below.

      Current User Context:
      Role=${userProfile?.designation.orEmpty().ifBlank { "Educator" }}, City=${userProfile?.city.orEmpty().ifBlank { "India" }}

      Platform Schools (${schools.size} total):
      $schoolContext

      Recent Approved Reviews (${reviews.size} total):
      ${reviewSnippets.ifBlank { "None submitted yet." }}

      Salary Records (${salaries.size} total):
      ${salarySnippets.ifBlank { "None submitted yet." }}

      Open Jobs (${jobs.size} total):
      ${jobSnippets.ifBlank { "None posted yet." }}

      User Question:
      "$question"
    """.trimIndent()

    streamFromModels(prompt) { emit(it) }
  }

  private suspend fun streamFromModels(prompt: String, onChunk: suspend (String) -> Unit) {
    val result = runWithFallback(primaryTextModel, fallbackTextModel) { model ->
      val buffer = StringBuilder()
      model.generateContentStream(prompt).collect { chunk ->
        val delta = chunk.text
        if (!delta.isNullOrEmpty()) {
          buffer.append(delta)
          onChunk(buffer.toString())
        }
      }
      buffer.toString()
    }
    if (result.isBlank()) {
      error("Model returned an empty response.")
    }
  }
}
