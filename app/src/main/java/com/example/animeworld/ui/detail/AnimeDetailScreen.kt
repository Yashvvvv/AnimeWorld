@file:OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.example.animeworld.ui.detail

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import com.example.animeworld.ui.common.UiState

@Composable
fun AnimeDetailScreen(
    viewModel: AnimeDetailViewModel,
    onBack: () -> Unit,
    showImages: Boolean = true,
    onToggleShowImages: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(topBar = {
        LargeTopAppBar(
            title = { Text("Anime Details") },
            navigationIcon = {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            },
            actions = {
                IconButton(onClick = { viewModel.refresh() }) { Icon(Icons.Filled.Refresh, contentDescription = "Refresh") }
                IconButton(onClick = onToggleShowImages) {
                    if (showImages) Icon(Icons.Filled.VisibilityOff, contentDescription = "Hide Images") else Icon(Icons.Filled.Visibility, contentDescription = "Show Images")
                }
                if (state is UiState.Success) {
                    val a = (state as UiState.Success).data
                    IconButton(onClick = {
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, a.title)
                            putExtra(Intent.EXTRA_TEXT, "${a.title} - https://myanimelist.net/anime/${a.id}")
                        }
                        context.startActivity(Intent.createChooser(share, "Share via"))
                    }) { Icon(Icons.Filled.Share, contentDescription = "Share") }
                }
            },
            scrollBehavior = scrollBehavior
        )
    }, modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)) { inner ->
        when (val s = state) {
            is UiState.Loading -> Box(Modifier.fillMaxSize().padding(inner)) { CircularProgressIndicator(Modifier.align(androidx.compose.ui.Alignment.Center)) }
            is UiState.Error -> Box(Modifier.fillMaxSize().padding(inner)) {
                Column(Modifier.align(androidx.compose.ui.Alignment.Center)) {
                    Text(s.message)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = viewModel::refresh) { Text("Retry") }
                }
            }
            is UiState.Success -> {
                val a = s.data
                val scroll = rememberScrollState()
                Column(Modifier.fillMaxSize().padding(inner).verticalScroll(scroll).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    a.trailerEmbedUrl?.let { TrailerWebView(url = it) } ?: run {
                        if (showImages) {
                            SubcomposeAsyncImage(
                                model = a.imageUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(220.dp)
                            ) {
                                val st = painter.state
                                if (st is coil.compose.AsyncImagePainter.State.Loading || st is coil.compose.AsyncImagePainter.State.Error) {
                                    Box(Modifier.fillMaxWidth().height(220.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                                        CircularProgressIndicator()
                                    }
                                } else {
                                    SubcomposeAsyncImageContent()
                                }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Text(a.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        a.trailerUrl?.let { url ->
                            OutlinedButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }) {
                                Icon(Icons.Filled.OpenInNew, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Open Trailer")
                            }
                        }
                    }
                    a.synopsis?.let { Text(it) }
                    AssistInfoChips(episodes = a.episodes, score = a.score)
                    a.genres?.takeIf { it.isNotBlank() }?.let { GenresChips(it) }
                    a.mainCast?.takeIf { it.isNotBlank() }?.let { CastChips(it) }
                }
            }
        }
    }
}

@Composable
private fun AssistInfoChips(episodes: Int?, score: Double?) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AssistChip(onClick = {}, label = { Text("Episodes: ${episodes ?: "?"}") })
        AssistChip(onClick = {}, label = { Text("Rating: ${score ?: "-"}") })
    }
}

@Composable
private fun GenresChips(genres: String) {
    val parts = genres.split(',').map { it.trim() }.filter { it.isNotEmpty() }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Genres", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            parts.forEach { g -> AssistChip(onClick = {}, label = { Text(g) }) }
        }
    }
}

@Composable
private fun CastChips(cast: String) {
    val parts = cast.split(',').map { it.trim() }.filter { it.isNotEmpty() }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Main Cast", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            parts.forEach { n -> SuggestionChip(onClick = {}, label = { Text(n) }) }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun TrailerWebView(url: String) {
    AndroidView(
        modifier = Modifier.fillMaxWidth().height(220.dp),
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                webViewClient = WebViewClient()
                loadUrl(url)
            }
        },
        update = { it.loadUrl(url) }
    )
}
