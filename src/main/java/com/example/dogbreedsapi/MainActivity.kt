package com.example.dogbreedsapi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFF3F3F3) // light gray background
                ) {
                    DogApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DogApp(viewModel: DogViewModel = viewModel()) {
    val state by viewModel.uiState

    Column(modifier = Modifier.fillMaxSize()) {
        // Fixed Top Bar
        CenterAlignedTopAppBar(
            title = { Text(text = "🐾 Dog Breeds Viewer (Offline)") }
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                state.isLoading -> CircularProgressIndicator()
                state.error != null && state.images.isEmpty() ->
                    Text(text = "Error: ${state.error}")
                else -> {
                    LazyColumn {
                        items(state.images) { item ->
                            // If image is from URL → use AsyncImage
                            if (item.startsWith("http")) {
                                AsyncImage(
                                    model = item,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(240.dp)
                                        .padding(8.dp)
                                )
                            } else {
                                // Local drawable images (offline)
                                val resId = when (item) {
                                    "dog1" -> R.drawable.dog1
                                    "dog2" -> R.drawable.dog2
                                    "dog3" -> R.drawable.dog3
                                    "dog4" -> R.drawable.dog4
                                    "dog5" -> R.drawable.dog5
                                    else -> R.drawable.dog1
                                }
                                Image(
                                    painter = painterResource(id = resId),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(240.dp)
                                        .padding(8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
