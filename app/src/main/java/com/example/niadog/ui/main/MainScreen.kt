package com.example.niadog.ui.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import coil.compose.AsyncImage
import com.example.niadog.core.data.UserDog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
  onItemClick: (NavKey) -> Unit,
  modifier: Modifier = Modifier,
  viewModel: MainScreenViewModel = hiltViewModel(),
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()

  Scaffold(
      topBar = {
          TopAppBar(
              title = {
                  Column {
                      Text(
                          text = "NiaDog",
                          fontWeight = FontWeight.Bold,
                          fontSize = 20.sp
                      )
                      Text(
                          text = "Offline-First Dog Feed",
                          fontSize = 12.sp,
                          color = MaterialTheme.colorScheme.onSurfaceVariant
                      )
                  }
              },
              actions = {
                  if (isSyncing) {
                      CircularProgressIndicator(
                          modifier = Modifier
                              .padding(horizontal = 16.dp)
                              .size(24.dp),
                          strokeWidth = 2.dp,
                          color = MaterialTheme.colorScheme.primary
                      )
                  } else {
                      IconButton(onClick = viewModel::requestSync) {
                          Icon(
                              imageVector = Icons.Default.Refresh,
                              contentDescription = "Sync Data"
                          )
                      }
                  }
              },
              colors = TopAppBarDefaults.topAppBarColors(
                  containerColor = MaterialTheme.colorScheme.surfaceContainer
              )
          )
      }
  ) { paddingValues ->
      Box(
          modifier = modifier
              .fillMaxSize()
              .padding(paddingValues)
      ) {
          when (val s = state) {
              MainScreenUiState.Loading -> {
                  Box(
                      modifier = Modifier.fillMaxSize(),
                      contentAlignment = Alignment.Center
                  ) {
                      CircularProgressIndicator()
                  }
              }
              is MainScreenUiState.Success -> {
                  if (s.dogs.isEmpty()) {
                      Box(
                          modifier = Modifier.fillMaxSize(),
                          contentAlignment = Alignment.Center
                      ) {
                          Column(horizontalAlignment = Alignment.CenterHorizontally) {
                              Text(
                                  text = "No dogs found.",
                                  fontWeight = FontWeight.Medium,
                                  color = MaterialTheme.colorScheme.onSurfaceVariant
                              )
                              Spacer(modifier = Modifier.height(8.dp))
                              Text(
                                  text = "Try syncing when online.",
                                  fontSize = 14.sp,
                                  color = MaterialTheme.colorScheme.onSurfaceVariant
                              )
                          }
                      }
                  } else {
                      LazyVerticalGrid(
                          columns = GridCells.Adaptive(300.dp),
                          contentPadding = PaddingValues(16.dp),
                          horizontalArrangement = Arrangement.spacedBy(16.dp),
                          verticalArrangement = Arrangement.spacedBy(16.dp),
                          modifier = Modifier.fillMaxSize()
                      ) {
                          items(
                              items = s.dogs,
                              key = { it.dog.id }
                          ) { userDog ->
                              DogCard(
                                  userDog = userDog,
                                  onFavoriteToggle = { isFav ->
                                      viewModel.toggleFavorite(userDog.dog.id, isFav)
                                  }
                              )
                          }
                      }
                  }
              }
              is MainScreenUiState.Error -> {
                  Box(
                      modifier = Modifier.fillMaxSize(),
                      contentAlignment = Alignment.Center
                  ) {
                      Text(
                          text = "Error loading data: ${s.throwable.localizedMessage}",
                          color = MaterialTheme.colorScheme.error,
                          modifier = Modifier.padding(24.dp)
                      )
                  }
              }
          }
      }
  }
}

@Composable
fun DogCard(
    userDog: UserDog,
    onFavoriteToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box {
                AsyncImage(
                    model = userDog.dog.imageUrl,
                    contentDescription = userDog.dog.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                        .background(Color.LightGray)
                )

                IconButton(
                    onClick = { onFavoriteToggle(!userDog.isFavorite) },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .background(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(50)
                        )
                ) {
                    Icon(
                        imageVector = if (userDog.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite Toggle",
                        tint = if (userDog.isFavorite) Color.Red else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = userDog.dog.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = userDog.dog.breed,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = userDog.dog.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
