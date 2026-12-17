package com.example.data.model

import java.util.Locale

data class IndianCityHub(
  val city: String,
  val state: String,
  val region: String,
  val lat: Double,
  val lng: Double,
)

object IndiaDirectoryData {
  val statesAndUTs: List<String> = listOf(
    "Andhra Pradesh", "Arunachal Pradesh", "Assam", "Bihar", "Chhattisgarh",
    "Goa", "Gujarat", "Haryana", "Himachal Pradesh", "Jharkhand",
    "Karnataka", "Kerala", "Madhya Pradesh", "Maharashtra", "Manipur",
    "Meghalaya", "Mizoram", "Nagaland", "Odisha", "Punjab",
    "Rajasthan", "Sikkim", "Tamil Nadu", "Telangana", "Tripura",
    "Uttar Pradesh", "Uttarakhand", "West Bengal",
    "Andaman and Nicobar Islands", "Chandigarh",
    "Dadra and Nagar Haveli and Daman and Diu", "Delhi",
    "Jammu and Kashmir", "Ladakh", "Lakshadweep", "Puducherry",
  )

  val popularCities: List<String> = listOf(
    "Bengaluru", "New Delhi", "Mumbai", "Pune", "Hyderabad",
    "Chennai", "Kolkata", "Jaipur", "Lucknow", "Kochi", "Chandigarh", "Ahmedabad",
  )

  // Verified reference coordinates of major Indian educational hubs for regional geo-discovery
  val cityHubs: List<IndianCityHub> = listOf(
    IndianCityHub("New Delhi", "Delhi", "North India", 28.6139, 77.2090),
    IndianCityHub("Chandigarh", "Chandigarh", "North India", 30.7333, 76.7794),
    IndianCityHub("Jaipur", "Rajasthan", "North India", 26.9124, 75.7873),
    IndianCityHub("Lucknow", "Uttar Pradesh", "North India", 26.8467, 80.9462),
    IndianCityHub("Mumbai", "Maharashtra", "West India", 19.0760, 72.8777),
    IndianCityHub("Pune", "Maharashtra", "West India", 18.5204, 73.8567),
    IndianCityHub("Ahmedabad", "Gujarat", "West India", 23.0225, 72.5714),
    IndianCityHub("Kolkata", "West Bengal", "East India", 22.5726, 88.3639),
    IndianCityHub("Bengaluru", "Karnataka", "South India", 12.9716, 77.5946),
    IndianCityHub("Hyderabad", "Telangana", "South India", 17.3850, 78.4867),
    IndianCityHub("Chennai", "Tamil Nadu", "South India", 13.0827, 80.2707),
    IndianCityHub("Kochi", "Kerala", "South India", 9.9312, 76.2673),
  )

  val boards: List<String> = listOf(
    "CBSE", "ICSE", "CISCE", "IB", "Cambridge", "State Board",
  )

  val schoolTypes: List<String> = listOf(
    "Private",
    "Government",
    "Aided",
    "International",
    "Kendriya Vidyalaya",
    "Jawahar Navodaya Vidyalaya",
    "Religious/Minority",
  )

  val designations: List<String> = listOf(
    "PRT Teacher",
    "TGT Teacher",
    "PGT Teacher",
    "Nursery Teacher",
    "Principal",
    "Vice Principal",
    "Academic Coordinator",
    "School Administrator",
    "Accountant",
    "Librarian",
    "Lab Assistant",
    "Receptionist",
    "Counsellor",
    "Special Educator",
    "Sports Teacher",
  )

  val benefitCategories: List<String> = listOf(
    "Paid Leaves",
    "Medical Insurance",
    "Provident Fund",
    "Gratuity",
    "Maternity Benefits",
    "Transportation",
    "Housing Allowance",
    "Meal Facilities",
    "Staff Discounts",
    "Training Allowances",
    "Annual Increments",
    "Bonus",
    "Retirement Benefits",
  )

  val communityTopics: List<String> = listOf(
    "Teacher Discussions",
    "Career Advice",
    "Interview Prep",
    "Teaching Resources",
    "Workplace Experiences",
    "Salary Discussions",
    "Career Growth",
    "Professional Development",
  )

  val employmentTypes: List<String> = listOf(
    "Permanent", "Contractual", "Part-time", "Full-time",
  )

  val jobEmploymentTypes: List<String> = listOf(
    "Full-time", "Part-time", "Contractual", "Permanent",
  )

  val durations: List<String> = listOf(
    "Less than 1 year", "1–2 years", "3–5 years", "5–10 years", "10+ years",
  )

  private val emailRegex = Regex("[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}")
  private val phoneRegex = Regex("(?:\\+91[\\s\\-]?|0)?[6-9]\\d{9}\\b")

  fun detectPiiWarnings(vararg texts: String): List<String> {
    val combined = texts.joinToString("\n")
    val warnings = mutableListOf<String>()
    if (emailRegex.containsMatchIn(combined)) {
      warnings += "Email address detected — remove personal or staff emails to protect anonymity."
    }
    if (phoneRegex.containsMatchIn(combined)) {
      warnings += "Indian phone number detected — remove phone numbers before publishing."
    }
    return warnings
  }

  fun toSeoSlug(value: String): String =
    value.lowercase(Locale.ROOT)
      .replace(Regex("[^a-z0-9]+"), "-")
      .trim('-')
      .ifBlank { "school" }

  fun buildSchoolDeepLink(school: School): String =
    "https://schoolscope.in/schools/${toSeoSlug(school.city)}/${toSeoSlug(school.name)}?id=${school.id}"

  fun formatInr(amount: Long): String {
    if (amount <= 0L) return "₹0"
    val s = amount.toString()
    if (s.length <= 3) return "₹$s"
    val last3 = s.takeLast(3)
    val rest = s.dropLast(3)
    val grouped = rest.reversed().chunked(2).joinToString(",").reversed()
    return "₹$grouped,$last3"
  }

  fun starterCatalogSchools(ownerUid: String): List<Pair<String, School>> = listOf(
    "sch_kv_andrews_ganj" to School(
      ownerUid = ownerUid,
      name = "Kendriya Vidyalaya Andrews Ganj",
      city = "New Delhi",
      district = "South Delhi",
      state = "Delhi",
      pinCode = "110049",
      address = "Sector 3, Andrews Ganj, New Delhi",
      board = "CBSE",
      schoolType = "Kendriya Vidyalaya",
      classesOffered = "Class I - Class XII",
      establishedYear = 1966L,
      website = "https://andrewsgunj.kvs.ac.in",
      logoInitials = "KV",
      verified = false,
      active = true,
    ),
    "sch_jnv_bengaluru" to School(
      ownerUid = ownerUid,
      name = "Jawahar Navodaya Vidyalaya Bengaluru Urban",
      city = "Bengaluru",
      district = "Bengaluru Urban",
      state = "Karnataka",
      pinCode = "562125",
      address = "Doddaballapur Road, Bagalur Cross, Bengaluru",
      board = "CBSE",
      schoolType = "Jawahar Navodaya Vidyalaya",
      classesOffered = "Class VI - Class XII",
      establishedYear = 1986L,
      website = "https://navodaya.gov.in",
      logoInitials = "JNV",
      verified = false,
      active = true,
    ),
    "sch_nps_indiranagar" to School(
      ownerUid = ownerUid,
      name = "National Public School Indiranagar",
      city = "Bengaluru",
      district = "Bengaluru Urban",
      state = "Karnataka",
      pinCode = "560038",
      address = "12th A Main, HAL 2nd Stage, Indiranagar, Bengaluru",
      board = "CBSE",
      schoolType = "Private",
      classesOffered = "Nursery - Class XII",
      establishedYear = 1982L,
      website = "https://npsinr.com",
      logoInitials = "NPS",
      verified = false,
      active = true,
    ),
    "sch_dps_rk_puram" to School(
      ownerUid = ownerUid,
      name = "Delhi Public School R.K. Puram",
      city = "New Delhi",
      district = "South West Delhi",
      state = "Delhi",
      pinCode = "110022",
      address = "Kaifi Azmi Marg, Sector 12, R.K. Puram, New Delhi",
      board = "CBSE",
      schoolType = "Private",
      classesOffered = "Class VI - Class XII",
      establishedYear = 1972L,
      website = "https://dpsrkp.net",
      logoInitials = "DPS",
      verified = false,
      active = true,
    ),
    "sch_cathedral_mumbai" to School(
      ownerUid = ownerUid,
      name = "The Cathedral & John Connon School",
      city = "Mumbai",
      district = "Mumbai City",
      state = "Maharashtra",
      pinCode = "400001",
      address = "6, Purshottamdas Thakurdas Marg, Fort, Mumbai",
      board = "CISCE",
      schoolType = "Private",
      classesOffered = "Nursery - Class XII",
      establishedYear = 1860L,
      website = "https://cathedral-school.com",
      logoInitials = "CJC",
      verified = false,
      active = true,
    ),
    "sch_oakridge_hyd" to School(
      ownerUid = ownerUid,
      name = "Oakridge International School Gachibowli",
      city = "Hyderabad",
      district = "Rangareddy",
      state = "Telangana",
      pinCode = "500008",
      address = "Khajaguda, Nanakramguda Road, Hyderabad",
      board = "IB",
      schoolType = "International",
      classesOffered = "Nursery - Class XII",
      establishedYear = 2001L,
      website = "https://oakridge.in",
      logoInitials = "OIS",
      verified = false,
      active = true,
    ),
    "sch_psbb_chennai" to School(
      ownerUid = ownerUid,
      name = "PSBB Senior Secondary School Nungambakkam",
      city = "Chennai",
      district = "Chennai",
      state = "Tamil Nadu",
      pinCode = "600034",
      address = "29, Alagirisamy Salai, Nungambakkam, Chennai",
      board = "CBSE",
      schoolType = "Private",
      classesOffered = "Pre-KG - Class XII",
      establishedYear = 1958L,
      website = "https://psbbschools.ac.in",
      logoInitials = "PSBB",
      verified = false,
      active = true,
    ),
    "sch_st_xaviers_kolkata" to School(
      ownerUid = ownerUid,
      name = "St. Xavier's Collegiate School",
      city = "Kolkata",
      district = "Kolkata",
      state = "West Bengal",
      pinCode = "700016",
      address = "30, Mother Teresa Sarani, Park Street, Kolkata",
      board = "ICSE",
      schoolType = "Religious/Minority",
      classesOffered = "Primary - Class XII",
      establishedYear = 1860L,
      website = "https://sxcs.edu.in",
      logoInitials = "SXCS",
      verified = false,
      active = true,
    ),
  )
}
