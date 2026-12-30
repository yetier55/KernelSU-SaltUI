@file:OptIn(com.moriafly.salt.ui.UnstableSaltUiApi::class)

package me.weishu.kernelsu.ui.screen.sulog

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moriafly.salt.ui.Button
import com.moriafly.salt.ui.ButtonAppearance
import com.moriafly.salt.ui.ButtonIntent
import com.moriafly.salt.ui.Icon
import com.moriafly.salt.ui.Item
import com.moriafly.salt.ui.ItemArrowType
import com.moriafly.salt.ui.ItemCheck
import com.moriafly.salt.ui.ItemDropdown
import com.moriafly.salt.ui.RoundedColumn
import com.moriafly.salt.ui.RoundedColumnType
import com.moriafly.salt.ui.SaltTheme
import com.moriafly.salt.ui.Text
import com.moriafly.salt.ui.dialog.BasicDialog
import com.moriafly.salt.ui.popup.PopupMenuItem
import com.moriafly.salt.ui.screen.BasicScreen
import com.moriafly.salt.ui.screen.TitleBarButton
import com.moriafly.salt.ui.sheet.Sheet
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.ScrollToTopOnChange
import me.weishu.kernelsu.ui.component.salt.SaltEmptyHint
import me.weishu.kernelsu.ui.component.salt.SaltFilterChip
import me.weishu.kernelsu.ui.component.salt.SaltLoadingContent
import me.weishu.kernelsu.ui.component.salt.SaltSearchField
import me.weishu.kernelsu.ui.component.salt.SaltTag
import me.weishu.kernelsu.ui.util.SulogEntry
import me.weishu.kernelsu.ui.util.SulogEventFilter

@Composable
fun SulogSalt(
    state: SulogScreenState,
    actions: SulogActions,
) {
    val listState = rememberLazyListState()
    val fileSelector = remember(state.files, state.selectedFilePath) {
        buildSulogFileSelector(state.files, state.selectedFilePath)
    }
    var selectedEntry by remember { mutableStateOf<SulogEntry?>(null) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var localSearchText by remember { mutableStateOf(state.searchText) }

    LaunchedEffect(state.searchText) {
        localSearchText = state.searchText
    }

    val isSearching = state.searchText.isNotBlank()
    val displayedEntries = if (isSearching) state.visibleEntries else state.browseEntries
    val latestEntries = rememberUpdatedState(displayedEntries)

    val title = stringResource(R.string.settings_sulog)
    val cleanLabel = stringResource(R.string.sulog_clean_title)
    val filterLabel = stringResource(R.string.sulog_filter_title)

    BasicScreen(
        onBack = actions.onBack,
        title = title,
        modifier = Modifier.fillMaxSize(),
        toolButtons = {
            TitleBarButton(onClick = actions.onRefresh) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = title,
                    tint = SaltTheme.colors.text,
                    modifier = Modifier.size(22.dp),
                )
            }
            TitleBarButton(onClick = actions.onCleanFile) {
                Icon(
                    imageVector = Icons.Filled.DeleteSweep,
                    contentDescription = cleanLabel,
                    tint = SaltTheme.colors.text,
                    modifier = Modifier.size(22.dp),
                )
            }
            TitleBarButton(onClick = { showFilterSheet = true }) {
                Icon(
                    imageVector = Icons.Filled.FilterList,
                    contentDescription = filterLabel,
                    tint = SaltTheme.colors.text,
                    modifier = Modifier.size(22.dp),
                )
            }
        },
    ) { innerPadding ->
        Sheet(
            visible = showFilterSheet,
            onDismissRequest = { showFilterSheet = false },
            title = filterLabel,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                SulogEventFilter.entries.forEach { filter ->
                    ItemCheck(
                        state = filter in state.selectedFilters,
                        onChange = { actions.onToggleFilter(filter) },
                        text = sulogFilterLabel(filter),
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
        }

        val currentSelectedEntry = selectedEntry
        if (currentSelectedEntry != null) {
            BasicDialog(onDismissRequest = { selectedEntry = null }) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = sulogEntryTitle(currentSelectedEntry),
                        color = SaltTheme.colors.text,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(12.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        SelectionContainer {
                            Text(
                                text = sulogEntryDetailText(currentSelectedEntry),
                                color = SaltTheme.colors.text,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace,
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        Button(
                            onClick = { selectedEntry = null },
                            text = stringResource(android.R.string.ok),
                            appearance = ButtonAppearance.Filled,
                        )
                    }
                }
            }
        }

        ScrollToTopOnChange(
            listState,
            state.selectedFilters,
            state.selectedFilePath,
            isSearching,
            state.searchText,
        ) { latestEntries.value }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
        ) {
            SaltSearchField(
                value = localSearchText,
                onValueChange = {
                    localSearchText = it
                    actions.onSearchTextChange(it)
                },
                placeholder = stringResource(android.R.string.search_go),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SulogEventFilter.entries.forEach { filter ->
                    SaltFilterChip(
                        selected = filter in state.selectedFilters,
                        onClick = { actions.onToggleFilter(filter) },
                        label = sulogFilterLabel(filter),
                    )
                }
            }

            if (state.isLoading && displayedEntries.isEmpty() && state.errorMessage == null) {
                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    SaltLoadingContent(modifier = Modifier.fillMaxSize())
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(
                        top = 4.dp,
                        bottom = innerPadding.calculateBottomPadding() + 12.dp,
                    ),
                ) {
                    if (!isSearching) {
                        item(key = "status") {
                            SulogSaltStatus(state = state, onEnable = actions.onEnableSulog)
                        }
                        item(key = "file_selector") {
                            RoundedColumn {
                                ItemDropdown(
                                    text = stringResource(R.string.sulog_log_files),
                                    value = fileSelector.items.getOrNull(fileSelector.selectedIndex).orEmpty(),
                                    enabled = fileSelector.items.isNotEmpty(),
                                ) {
                                    fileSelector.items.forEachIndexed { index, label ->
                                        PopupMenuItem(
                                            onClick = {
                                                state.files.getOrNull(index)?.let { file ->
                                                    actions.onSelectFile(file.path)
                                                }
                                                this@ItemDropdown.state.dismiss()
                                            },
                                            selected = index == fileSelector.selectedIndex,
                                            text = label,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    sulogSaltEntries(
                        entries = displayedEntries,
                        errorMessage = state.errorMessage,
                        onRetry = actions.onRefresh,
                        onEntryClick = { selectedEntry = it },
                    )
                }
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.sulogSaltEntries(
    entries: List<SulogEntry>,
    errorMessage: String?,
    onRetry: () -> Unit,
    onEntryClick: (SulogEntry) -> Unit,
) {
    when {
        errorMessage != null -> item(key = "error") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 220.dp)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = stringResource(R.string.sulog_failed_to_load),
                    color = SaltTheme.colors.text,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = errorMessage,
                    color = SaltTheme.colors.subText,
                    fontSize = 13.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onRetry,
                    text = stringResource(R.string.network_retry),
                    appearance = ButtonAppearance.Subtle,
                )
            }
        }

        entries.isEmpty() -> item(key = "empty") {
            SaltEmptyHint(text = "No log entries")
        }

        else -> itemsIndexed(
            items = entries,
            key = { index, entry -> "$index-${entry.key}" },
        ) { _, entry ->
            RoundedColumn(type = RoundedColumnType.InList) {
                val subtitleParts = listOfNotNull(
                    sulogEntryDescription(entry)?.takeIf { it.isNotBlank() },
                    entry.timestampText,
                )
                Item(
                    onClick = { onEntryClick(entry) },
                    text = sulogEntryTitle(entry),
                    arrowType = ItemArrowType.Arrow,
                    tag = sulogEntryStatus(entry),
                    subContent = {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            subtitleParts.forEach { line ->
                                Text(
                                    text = line,
                                    color = SaltTheme.colors.subText,
                                    fontSize = 12.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            val tags = sulogEntrySummaryTags(entry)
                            if (tags.isNotEmpty()) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    tags.forEach { tag ->
                                        SaltTag(
                                            text = tag,
                                            color = SaltTheme.colors.highlight,
                                        )
                                    }
                                }
                            }
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun SulogSaltStatus(
    state: SulogScreenState,
    onEnable: () -> Unit,
) {
    val message = when (state.sulogStatus) {
        "unsupported" -> stringResource(R.string.sulog_unsupported_title)
        "managed" -> stringResource(R.string.feature_status_managed_summary)
        "forced" -> stringResource(R.string.feature_status_forced_summary)
        "supported" if !state.isSulogEnabled -> stringResource(R.string.sulog_disabled_title)
        else -> null
    }
    if (message != null) {
        RoundedColumn {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = message,
                    modifier = Modifier.weight(1f),
                    color = SaltTheme.colors.text,
                    fontSize = 14.sp,
                )
                if (state.sulogStatus == "supported" && !state.isSulogEnabled) {
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onEnable,
                        text = stringResource(R.string.sulog_enable_action),
                        appearance = ButtonAppearance.Filled,
                        intent = ButtonIntent.Destructive,
                    )
                }
            }
        }
    }
}
