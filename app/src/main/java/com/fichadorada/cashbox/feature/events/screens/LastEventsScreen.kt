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
import com.fichadorada.cashbox.R
import com.fichadorada.cashbox.feature.events.presentation.LastEventsViewModel
import com.fichadorada.cashbox.feature.game.roulette13.ui.Skin
import com.fichadorada.cashbox.http.api.CashierApi
import com.fichadorada.cashbox.utils.getRouletteNumColor
import kotlinx.coroutines.delay

enum class EventSkin {
    MINIMALITOS,
    LOTTO100,
    LOTTO100V3,
    ANIMALITOS,
    UNKNOWN,
}

@Composable
fun LastEventsRoute(gameId: String, gameName: String, api: CashierApi, onBack: () -> Unit) {
    val vm: LastEventsViewModel = viewModel(factory = LastEventsViewModel.factory(api))

    val state = vm.state.value

    LaunchedEffect(gameId) {
        vm.refetch(gameId)
    }

    val skin = when {
        gameName.lowercase().contains("lotto100v3") -> EventSkin.LOTTO100V3
        gameName.lowercase().contains("loto100") -> EventSkin.LOTTO100
        gameName.lowercase().contains("minimalitos") -> EventSkin.MINIMALITOS
        gameName.lowercase().contains("animalitos") -> EventSkin.ANIMALITOS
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
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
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
                                cursorColor = MaterialTheme.colorScheme.onPrimary,
                                focusedTextColor = MaterialTheme.colorScheme.onPrimary,
                                unfocusedTextColor = MaterialTheme.colorScheme.onPrimary,
                                focusedTrailingIconColor = MaterialTheme.colorScheme.onPrimary,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                unfocusedPlaceholderColor = MaterialTheme.colorScheme.onPrimary.copy(
                                    0.8f
                                ),
                                focusedPlaceholderColor = MaterialTheme.colorScheme.onPrimary.copy(
                                    0.8f
                                )
                            ),
                            trailingIcon = {
                                Row {
                                    if (query.isNotEmpty()) {
                                        IconButton(onClick = { query = "" }) {
                                            Icon(Icons.Outlined.Delete, contentDescription = null)
                                        }
                                    }
                                    IconButton(onClick = {
                                        isSearching = false
                                        query = ""
                                        onRefresh()
                                        kb?.hide()
                                    }) {
                                        Icon(Icons.Outlined.Close, contentDescription = null)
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
                        Text(stringResource(R.string.results))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    if (!isSearching) {
                        IconButton(onClick = { isSearching = true }) {
                            Icon(Icons.Outlined.Search, contentDescription = "Search")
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

@Composable
fun EventCard(id: String, skin: EventSkin, result: String, date: String) {

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.raffle) + " #" + id,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }


                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = date,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            when (skin) {
                EventSkin.LOTTO100 -> {
                    Lotto100Avatar(n = result)
                }

                EventSkin.LOTTO100V3 -> {
                    result.split("-").forEach {
                        Lotto100Avatar(
                            n = it,
                            size = 38.dp,
                            textStyle = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.width(4.dp))
                    }
                }

                EventSkin.MINIMALITOS -> {
                    Image(
                        modifier = Modifier
                            .size(48.dp),
                        painter = painterResource(getImageId(result)),
                        contentDescription = null
                    )
                }

                EventSkin.ANIMALITOS -> {
                    AnimalitosAvatar(n = result)
                }

                EventSkin.UNKNOWN -> {
                    Text(result)
                }
            }
        }
    }
}

@Composable
private fun Lotto100Avatar(
    n: String,
    size: Dp = 48.dp,
    textStyle: TextStyle = MaterialTheme.typography.headlineSmall
) {
    Box(
        modifier = Modifier
            .size(size)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape = CircleShape)
    ) {
        Text(
            n,
            modifier = Modifier.align(Alignment.Center),
            style = textStyle,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun AnimalitosAvatar(
    n: String,
    size: Dp = 48.dp,
    textStyle: TextStyle = MaterialTheme.typography.headlineSmall
) {
    Box(
        modifier = Modifier
            .size(size)
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape = CircleShape)
        )
        Image(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            painter = painterResource(getImageId(n, Skin.ANIMALITOS)),
            contentDescription = null
        )
        Row(
            Modifier
                .align(Alignment.BottomCenter),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                n,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                modifier = Modifier
                    .width(24.dp)
                    .height(16.dp)
                    .background(getRouletteNumColor(n), MaterialTheme.shapes.medium)
            )
        }
    }
}

private fun getImageId(n: String, skin: Skin = Skin.MINIMALITOS): Int {
    val resName = when (skin) {
        Skin.ANIMALITOS -> "animalitos_${n}"
        else -> "minimalitos_${n}"
    }

    val resId = runCatching {
        R.drawable::class.java.getField(resName).getInt(null)
    }.getOrElse {
        if (skin == Skin.ANIMALITOS) R.drawable.animalitos_00 else R.drawable.minimalitos_00
    }

    return resId
}