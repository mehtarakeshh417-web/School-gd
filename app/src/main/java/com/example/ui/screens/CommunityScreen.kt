package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.CommunityPost
import com.example.data.model.CommunityReply
import com.example.data.model.IndiaDirectoryData
import com.example.data.model.UiState
import com.example.ui.components.BoardChip
import com.example.ui.components.EmptyStateBanner
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(
  postsState: UiState<List<CommunityPost>>,
  onObserveReplies: (String) -> Flow<List<CommunityReply>>,
  onCreatePost: (String, String, String, Boolean, () -> Unit) -> Unit,
  onUpvotePost: (String) -> Unit,
  onAddReply: (String, String, Boolean, () -> Unit) -> Unit,
  onReportPost: (String) -> Unit,
) {
  var selectedTopic by remember { mutableStateOf("All") }
  var trendingSort by remember { mutableStateOf(true) }
  var showCreateSheet by remember { mutableStateOf(false) }
  var activeThreadPost by remember { mutableStateOf<CommunityPost?>(null) }

  val allPosts = (postsState as? UiState.Success)?.data.orEmpty()
  val filtered = remember(allPosts, selectedTopic, trendingSort) {
    val base = if (selectedTopic == "All") allPosts
    else allPosts.filter { it.topic.equals(selectedTopic, ignoreCase = true) }
    if (trendingSort) {
      base.sortedByDescending { it.upvotesCount + it.repliesCount * 2L }
    } else {
      base.sortedByDescending { it.createdAt?.seconds ?: 0L }
    }
  }

  Scaffold(
    floatingActionButton = {
      FloatingActionButton(
        onClick = { showCreateSheet = true },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.testTag("fab_new_discussion"),
      ) {
        Icon(Icons.Filled.Add, contentDescription = "Start educator discussion")
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 880.dp)
          .align(Alignment.TopCenter),
      ) {
        item {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(Icons.Filled.Forum, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column(modifier = Modifier.weight(1f)) {
              Text("Educator Community & Knowledge Hub", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
              Text(
                "Ask questions, prepare for demo rounds, and discuss Indian school workplace trends anonymously or openly.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        item {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = trendingSort, onClick = { trendingSort = true }, label = { Text("Trending") })
            FilterChip(selected = !trendingSort, onClick = { trendingSort = false }, label = { Text("Recent") })
          }
        }

        item {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("All") + IndiaDirectoryData.communityTopics) { topic ->
              FilterChip(
                selected = selectedTopic == topic,
                onClick = { selectedTopic = topic },
                label = { Text(topic) },
              )
            }
          }
        }

        when (postsState) {
          UiState.Loading -> item {
            Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
              CircularProgressIndicator()
            }
          }
          is UiState.Error -> item {
            Text(postsState.message, color = MaterialTheme.colorScheme.error)
          }
          is UiState.Success -> {
            if (filtered.isEmpty()) {
              item {
                EmptyStateBanner(
                  title = "Start the first educator discussion",
                  subtitle = "Ask about CBSE/ICSE demo interviews, salary negotiations, NEP 2020 lesson planning, or school workplace policies.",
                  actionLabel = "Start Discussion",
                  onAction = { showCreateSheet = true },
                )
              }
            } else {
              items(filtered, key = { it.id }) { post ->
                Card(
                  onClick = { activeThreadPost = post },
                  shape = MaterialTheme.shapes.medium,
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                      BoardChip(post.topic)
                      Text(
                        text = post.authorDisplayLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    Text(post.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(post.body, style = MaterialTheme.typography.bodySmall)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Row {
                        TextButton(onClick = { onUpvotePost(post.id) }) {
                          Icon(Icons.Filled.ThumbUp, contentDescription = null, modifier = Modifier.size(16.dp))
                          Spacer(Modifier.width(4.dp))
                          Text("Upvote (${post.upvotesCount})")
                        }
                        TextButton(onClick = { activeThreadPost = post }) {
                          Icon(Icons.Filled.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                          Spacer(Modifier.width(4.dp))
                          Text("Replies (${post.repliesCount})")
                        }
                      }
                      TextButton(onClick = { onReportPost(post.id) }) {
                        Icon(Icons.Filled.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Report")
                      }
                    }
                  }
                }
              }
            }
          }
        }
        item { Spacer(Modifier.height(72.dp)) }
      }
    }
  }

  if (showCreateSheet) {
    CreateCommunityPostSheet(
      onDismiss = { showCreateSheet = false },
      onSubmit = { topic, title, body, anon ->
        onCreatePost(topic, title, body, anon) { showCreateSheet = false }
      },
    )
  }

  activeThreadPost?.let { post ->
    CommunityThreadSheet(
      post = post,
      repliesFlow = onObserveReplies(post.id),
      onDismiss = { activeThreadPost = null },
      onAddReply = { body, anon, done -> onAddReply(post.id, body, anon, done) },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateCommunityPostSheet(
  onDismiss: () -> Unit,
  onSubmit: (String, String, String, Boolean) -> Unit,
) {
  var topic by remember { mutableStateOf(IndiaDirectoryData.communityTopics.first()) }
  var topicExpanded by remember { mutableStateOf(false) }
  var title by remember { mutableStateOf("") }
  var body by remember { mutableStateOf("") }
  var anonymous by remember { mutableStateOf(true) }
  var error by remember { mutableStateOf<String?>(null) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text("Start Educator Discussion", style = MaterialTheme.typography.titleLarge)

      ExposedDropdownMenuBox(expanded = topicExpanded, onExpandedChange = { topicExpanded = !topicExpanded }) {
        OutlinedTextField(
          value = topic,
          onValueChange = {},
          readOnly = true,
          label = { Text("Topic") },
          trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = topicExpanded) },
          modifier = Modifier.menuAnchor().fillMaxWidth(),
        )
        ExposedDropdownMenu(expanded = topicExpanded, onDismissRequest = { topicExpanded = false }) {
          IndiaDirectoryData.communityTopics.forEach { t ->
            DropdownMenuItem(text = { Text(t) }, onClick = { topic = t; topicExpanded = false })
          }
        }
      }

      OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Discussion Title *") }, modifier = Modifier.fillMaxWidth())
      OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Share question, advice, or context *") }, minLines = 4, modifier = Modifier.fillMaxWidth())

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Post Anonymously (recommended for sensitive topics)", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        Switch(checked = anonymous, onCheckedChange = { anonymous = it })
      }

      if (error != null) Text(error ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)

      Button(
        onClick = {
          when {
            title.trim().length < 5 -> error = "Title must be at least 5 characters."
            body.trim().length < 10 -> error = "Body must be at least 10 characters."
            else -> onSubmit(topic, title.trim(), body.trim(), anonymous)
          }
        },
        modifier = Modifier.fillMaxWidth(),
      ) { Text("Publish Discussion") }
      Spacer(Modifier.height(16.dp))
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CommunityThreadSheet(
  post: CommunityPost,
  repliesFlow: Flow<List<CommunityReply>>,
  onDismiss: () -> Unit,
  onAddReply: (String, Boolean, () -> Unit) -> Unit,
) {
  val replies by repliesFlow.collectAsStateWithLifecycle(initialValue = emptyList())
  var replyText by remember { mutableStateOf("") }
  var anonymous by remember { mutableStateOf(true) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      BoardChip(post.topic)
      Text(post.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
      Text(post.body, style = MaterialTheme.typography.bodyMedium)
      HorizontalDivider()
      Text("Replies (${replies.size})", style = MaterialTheme.typography.titleSmall)

      if (replies.isEmpty()) {
        Text("No replies yet. Be the first educator to respond.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      } else {
        replies.forEach { rep ->
          Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(rep.authorDisplayLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
              Text(rep.body, style = MaterialTheme.typography.bodySmall)
            }
          }
        }
      }

      OutlinedTextField(
        value = replyText,
        onValueChange = { replyText = it },
        label = { Text("Write a helpful reply...") },
        minLines = 2,
        modifier = Modifier.fillMaxWidth(),
      )
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Reply Anonymously", style = MaterialTheme.typography.bodySmall)
        Switch(checked = anonymous, onCheckedChange = { anonymous = it })
      }
      Button(
        onClick = {
          if (replyText.trim().length >= 3) {
            onAddReply(replyText.trim(), anonymous) { replyText = "" }
          }
        },
        modifier = Modifier.fillMaxWidth(),
      ) { Text("Post Reply") }
      Spacer(Modifier.height(16.dp))
    }
  }
}
