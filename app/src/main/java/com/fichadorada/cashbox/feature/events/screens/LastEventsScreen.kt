package com.fichadorada.cashbox.feature.events.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Search
import com.composables.icons.lucide.Trash2
import com.composables.icons.lucide.X
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.events.presentation.LastEventsViewModel
import com.fichadorada.cashbox.feature.events.ui.EventCard
import com.fichadorada.cashbox.feature.game.roulette13.ui.Skin
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.http.api.GameApi
import com.fichadorada.cashbox.utils.getRouletteNumColor
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel

enum class EventSkin {
    MINIMALITOS,
    LOTTO100,
    LOTTO100V3,
    ANIMALITOS,
    KENO,
    LUCKY6,
    UNKNOWN,
}

@Composable
fun LastEventsRoute(gameId: String, gameName: String, onBack: () -> Unit) {
    val vm: LastEventsViewModel = koinViewModel()

    val state = vm.state.value

    LaunchedEffect(gameId) {
        vm.refetch(gameId)
    }

    val skin = when {
        gameName.lowercase().contains("lotto100v3") -> EventSkin.LOTTO100V3
        gameName.lowercase().contains("loto100") -> EventSkin.LOTTO100
        gameName.lowercase().contains("minimalitos") -> EventSkin.MINIMALITOS
        gameName.lowercase().contains("animalitos") -> EventSkin.ANIMALITOS
        gameName.lowercase().contains("keno") -> EventSkin.KENO
        gameName.lowercase().contains("lucky") -> EventSkin.LUCKY6
        else -> EventSkin.UNKNOWN
    }


    LastEventsScreen(
        state = state,
        skin = skin,
        onBack = onBack,
        onRefresh = { vm.refetch(gameId) },
        onSearch = { vm.search(gameId, eventId = it) })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LastEventsScreen(
    state: LastEventsViewModel.State,
    skin: EventSkin,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onSearch: (id: String) -> Unit
) {
    var isSearching by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val kb = LocalSoftwareKeyboardController.current

    LaunchedEffect(isSearching) {
        if (isSearching) {
            delay(100)
            focusRequester.requestFocus()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurface
                ),
                title = {
                    if (isSearching) {
                        TextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            placeholder = { Text(text = "Search") },
                            textStyle = MaterialTheme.typography.titleMedium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester),
                            colors = TextFieldDefaults.colors(
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                cursorColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                focusedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                unfocusedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                focusedTrailingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                unfocusedPlaceholderColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(
                                    0.8f
                                ),
                                focusedPlaceholderColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(
                                    0.8f
                                )
                            ),
                            trailingIcon = {
                                Row {
                                    if (query.isNotEmpty()) {
                                        IconButton(onClick = { query = "" }) {
                                            Icon(Lucide.Trash2, contentDescription = null)
                                        }
                                    }
                                    IconButton(onClick = {
                                        isSearching = false
                                        query = ""
                                        onRefresh()
                                        kb?.hide()
                                    }) {
                                        Icon(Lucide.X, contentDescription = null)
                                    }
                                }
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Search
                            ),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    val trimmed = query.trim()
                                    if (trimmed.isNotEmpty()) onSearch(trimmed)
                                    kb?.hide()
                                }
                            )
                        )
                    } else {
                        Text(stringResource(R.string.results), fontWeight = FontWeight.SemiBold)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Lucide.ArrowLeft, contentDescription = null)
                    }
                },
                actions = {
                    if (!isSearching) {
                        IconButton(onClick = { isSearching = true }) {
                            Icon(Lucide.Search, contentDescription = "Search")
                        }
                    }
                }
            )
        }
    ) { inner ->
        Column(Modifier.padding(inner)) {
            PullToRefreshBox(
                isRefreshing = state.isLoading,
                onRefresh = onRefresh,
                modifier = Modifier.padding(12.dp)
            ) {
                LazyColumn(Modifier.fillMaxSize()) {
                    items(state.events) {
                        EventCard(
                            id = it.tir,
                            result = it.result,
                            date = it.eventDate,
                            skin = skin,
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EventCardPreview() {
    EventCard(
        id = "83762907",
        result = "0",
        date = "15.10.2025 07:37:21",
        skin = EventSkin.ANIMALITOS
    )
}