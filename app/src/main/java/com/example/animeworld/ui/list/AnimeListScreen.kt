@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.animeworld.ui.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import com.example.animeworld.data.local.AnimeEntity
import com.example.animeworld.ui.common.UiState

private enum class SortOption { Rank, Score, Title }

@Composable
fun AnimeListScreen(
    viewModel: AnimeListViewModel,
    onAnimeClick: (Int) -> Unit,
    showImages: Boolean = true,
    onToggleShowImages: () -> Unit = {},
    onOpenSettings: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()

    var query by remember { mutableStateOf("") }
    var searching by remember { mutableStateOf(false) }
    var sortOption by remember { mutableStateOf(SortOption.Rank) }
    var menuExpanded by remember { mutableStateOf(false) }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { if (!searching) Text("Top Anime") else OutlinedTextField(value = query, onValueChange = { query = it }, singleLine = true, placeholder = { Text("Search…") }) },
                actions = {
                    IconButton(onClick = onOpenSettings) { Icon(Icons.Filled.Settings, contentDescription = "Settings") }
                    IconButton(onClick = { searching = !searching; if (!searching) query = "" }) {
                        if (searching) Icon(Icons.Filled.Close, contentDescription = "Close Search") else Icon(Icons.Filled.Search, contentDescription = "Search")
                    }
                    IconButton(onClick = onToggleShowImages) {
                        if (showImages) Icon(Icons.Filled.VisibilityOff, contentDescription = "Hide Images") else Icon(Icons.Filled.Visibility, contentDescription = "Show Images")
                    }
                    IconButton(onClick = { menuExpanded = true }) { Icon(Icons.Filled.Sort, contentDescription = "Sort") }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        DropdownMenuItem(text = { Text("Sort by Rank") }, onClick = { sortOption = SortOption.Rank; menuExpanded = false })
                        DropdownMenuItem(text = { Text("Sort by Score") }, onClick = { sortOption = SortOption.Score; menuExpanded = false })
                        DropdownMenuItem(text = { Text("Sort by Title") }, onClick = { sortOption = SortOption.Title; menuExpanded = false })
                    }
                    IconButton(onClick = { viewModel.refresh() }) { Icon(Icons.Filled.Refresh, contentDescription = "Refresh") }
                },
                scrollBehavior = scrollBehavior
            )
        }
    ) { inner ->
        Box(Modifier.fillMaxSize().padding(inner)) {
            when (val s = state) {
                is UiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                is UiState.Error -> ErrorView(message = s.message, onRetry = viewModel::refresh)
                is UiState.Success -> {
                    val filtered = remember(s.data, query, sortOption) {
                        s.data
                            .filter { it.title.contains(query, ignoreCase = true) }
                            .let { list ->
                                when (sortOption) {
                                    SortOption.Rank -> list.sortedBy { it.rank ?: Int.MAX_VALUE }
                                    SortOption.Score -> list.sortedByDescending { it.score ?: Double.MIN_VALUE }
                                    SortOption.Title -> list.sortedBy { it.title }
                                }
                            }
                    }
                    if (filtered.isEmpty()) {
                        EmptyState(query = query)
                    } else {
                        AnimeList(list = filtered, onAnimeClick = onAnimeClick, showImages = showImages)
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimeList(
    list: List<AnimeEntity>,
    onAnimeClick: (Int) -> Unit,
    showImages: Boolean
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(list, key = { it.id }) { anime ->
            AnimeRow(anime, onAnimeClick, showImages)
        }
    }
}

@Composable
private fun AnimeRow(anime: AnimeEntity, onAnimeClick: (Int) -> Unit, showImages: Boolean) {
    ElevatedCard(Modifier.fillMaxWidth().clickable { onAnimeClick(anime.id) }) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            if (showImages) {
                SubcomposeAsyncImage(
                    model = anime.imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(80.dp)
                ) {
                    val state = painter.state
                    if (state is coil.compose.AsyncImagePainter.State.Loading || state is coil.compose.AsyncImagePainter.State.Error) {
                        Box(Modifier.size(80.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp))
                        }
                    } else {
                        SubcomposeAsyncImageContent()
                    }
                }
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(anime.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Text("${anime.score ?: "-"}")
                    Text("•")
                    Text("Ep ${anime.episodes ?: "?"}")
                }
            }
        }
    }
}

@Composable
private fun ErrorView(message: String, onRetry: () -> Unit) {
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(message)
        Spacer(Modifier.height(12.dp))
        Button(onClick = onRetry) { Text("Retry") }
    }
}

@Composable
private fun EmptyState(query: String) {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text(text = if (query.isBlank()) "No items available." else "No results for \"$query\"")
    }
}
