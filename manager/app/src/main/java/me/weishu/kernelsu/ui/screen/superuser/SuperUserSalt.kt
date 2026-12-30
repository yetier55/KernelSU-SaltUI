@file:OptIn(
    androidx.compose.foundation.ExperimentalFoundationApi::class,
    com.moriafly.salt.ui.UnstableSaltUiApi::class,
)

package me.weishu.kernelsu.ui.screen.superuser

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moriafly.salt.ui.Icon
import com.moriafly.salt.ui.ItemOuterTitle
import com.moriafly.salt.ui.SaltTheme
import com.moriafly.salt.ui.Text
import com.moriafly.salt.ui.popup.PopupActionMenu
import com.moriafly.salt.ui.popup.popupMenuAnchor
import com.moriafly.salt.ui.popup.rememberPopupMenuAnchor
import com.moriafly.salt.ui.screen.BasicScreen
import com.moriafly.salt.ui.screen.TitleBarButton
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.model.AppInfo
import me.weishu.kernelsu.ui.component.AppIconImage
import me.weishu.kernelsu.ui.component.ScrollToTopOnChange
import me.weishu.kernelsu.ui.component.SearchStatus
import me.weishu.kernelsu.ui.component.salt.SaltEmptyHint
import me.weishu.kernelsu.ui.component.salt.SaltSearchField
import me.weishu.kernelsu.ui.component.salt.saltContentPadding
import me.weishu.kernelsu.ui.component.statustag.StatusTag
import me.weishu.kernelsu.ui.util.ownerNameForUid
import me.weishu.kernelsu.ui.viewmodel.AppSortType

@Composable
fun SuperUserPagerSalt(
    uiState: SuperUserUiState,
    actions: SuperUserActions,
    bottomInnerPadding: Dp,
) {
    val listState = rememberLazyListState()
    val searchListState = rememberLazyListState()
    val refreshTick = remember { mutableIntStateOf(0) }
    val haptic = LocalHapticFeedback.current
    val searchStatus = uiState.searchStatus

    var localSearchText by remember { mutableStateOf(searchStatus.searchText) }
    LaunchedEffect(searchStatus.searchText) {
        localSearchText = searchStatus.searchText
    }
    LaunchedEffect(localSearchText) {
        searchListState.scrollToItem(0)
    }

    val expandedUids = remember { mutableStateOf(setOf<Int>()) }
    val expandedSearchUids = remember { mutableStateOf(setOf<Int>()) }
    LaunchedEffect(uiState.searchResults) {
        expandedSearchUids.value = uiState.searchResults
            .filter { it.apps.size > 1 }
            .map { it.uid }
            .toSet()
    }

    val latestGroupedApps = rememberUpdatedState(uiState.groupedApps)
    val latestRefreshing = rememberUpdatedState(uiState.isRefreshing)
    ScrollToTopOnChange(
        listState,
        uiState.sortConfig,
        uiState.showSystemApps,
        uiState.showOnlyPrimaryUserApps,
        refreshTick.intValue,
        isBusy = { latestRefreshing.value },
    ) { latestGroupedApps.value }

    val onRefresh: () -> Unit = {
        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
        actions.onRefresh()
        refreshTick.intValue++
    }
    val collapseSearch: () -> Unit = {
        actions.onClearSearch()
        actions.onSearchStatusChange(
            searchStatus.copy(searchText = "", current = SearchStatus.Status.COLLAPSED),
        )
    }

    BasicScreen(
        actionButton = null,
        title = stringResource(R.string.superuser),
        toolButtons = {
            TitleBarButton(onClick = actions.onOpenSulog) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Article,
                    contentDescription = stringResource(R.string.settings_sulog),
                    tint = SaltTheme.colors.text,
                )
            }

            val sortAnchor = rememberPopupMenuAnchor()
            var showSortMenu by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .popupMenuAnchor(sortAnchor)
                    .clickable { sortAnchor.open { showSortMenu = true } },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Sort,
                    contentDescription = stringResource(R.string.menu_sort),
                    tint = SaltTheme.colors.text,
                )
            }
            PopupActionMenu(
                expanded = showSortMenu,
                onDismissRequest = { showSortMenu = false },
                anchor = sortAnchor,
                items = {
                    val sortEntries = listOf(
                        AppSortType.NAME to R.string.sort_by_name,
                        AppSortType.PACKAGE_NAME to R.string.sort_by_package_name,
                        AppSortType.INSTALL_TIME to R.string.sort_by_install_time,
                        AppSortType.UPDATE_TIME to R.string.sort_by_update_time,
                    )
                    val sortConfig = uiState.sortConfig
                    sortEntries.forEach { (type, resId) ->
                        radioItem(
                            text = { Text(stringResource(resId)) },
                            selected = sortConfig.sortType == type,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                actions.onUpdateSortConfig(sortConfig.withType(type))
                            },
                        )
                    }
                    divider()
                    toggleItem(
                        text = { Text(stringResource(R.string.sort_reverse)) },
                        checked = sortConfig.reversed,
                        onCheckedChange = {
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            actions.onUpdateSortConfig(sortConfig.toggleReversed())
                        },
                    )
                },
            )

            val moreAnchor = rememberPopupMenuAnchor()
            var showMoreMenu by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .popupMenuAnchor(moreAnchor)
                    .clickable { moreAnchor.open { showMoreMenu = true } },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = stringResource(R.string.settings),
                    tint = SaltTheme.colors.text,
                )
            }
            PopupActionMenu(
                expanded = showMoreMenu,
                onDismissRequest = { showMoreMenu = false },
                anchor = moreAnchor,
                items = {
                    toggleItem(
                        text = { Text(stringResource(R.string.show_system_apps)) },
                        checked = uiState.showSystemApps,
                        onCheckedChange = {
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            actions.onToggleShowSystemApps()
                        },
                    )
                    if (uiState.userIds.size > 1) {
                        toggleItem(
                            text = { Text(stringResource(R.string.show_only_primary_user_apps)) },
                            checked = uiState.showOnlyPrimaryUserApps,
                            onCheckedChange = {
                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                actions.onToggleShowOnlyPrimaryUserApps()
                            },
                        )
                    }
                    divider()
                    item(
                        text = { Text(stringResource(R.string.refresh_refresh)) },
                        onClick = onRefresh,
                    )
                },
            )
        },
        modifier = Modifier
            .fillMaxSize()
            .background(SaltTheme.colors.background),
        contentPadding = saltContentPadding(bottomExtra = bottomInnerPadding),
    ) { contentPadding ->
        val bottomPadding = contentPadding.calculateBottomPadding() + 16.dp
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = contentPadding.calculateTopPadding()),
        ) {
            SaltSearchField(
                value = localSearchText,
                onValueChange = { text ->
                    localSearchText = text
                    if (text.isEmpty()) {
                        actions.onClearSearch()
                    } else {
                        actions.onSearchTextChange(text)
                    }
                    if (searchStatus.isCollapsed()) {
                        actions.onSearchStatusChange(
                            searchStatus.copy(current = SearchStatus.Status.EXPANDED),
                        )
                    }
                },
                placeholder = stringResource(android.R.string.search_go),
                trailing = if (searchStatus.shouldExpand()) {
                    {
                        Icon(
                            imageVector = Icons.Filled.ExpandLess,
                            contentDescription = null,
                            tint = SaltTheme.colors.subText,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable(onClick = collapseSearch),
                        )
                    }
                } else {
                    null
                },
            )

            if (uiState.isRefreshing) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(28.dp),
                        color = SaltTheme.colors.highlight,
                    )
                }
            }

            if (searchStatus.shouldExpand()) {
                LazyColumn(
                    state = searchListState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = bottomPadding),
                ) {
                    if (localSearchText.isEmpty()) {
                        if (uiState.recentlyInstalledResults.isNotEmpty()) {
                            item(key = "recent_header") {
                                ItemOuterTitle(text = stringResource(R.string.recently_installed))
                            }
                            items(
                                items = uiState.recentlyInstalledResults,
                                key = { "recent_${it.uid}" },
                                contentType = { "recent-group" },
                            ) { group ->
                                GroupBlock(
                                    group = group,
                                    expanded = false,
                                    onToggleExpand = {},
                                    onOpenProfile = {
                                        collapseSearch()
                                        actions.onOpenProfile(group)
                                    },
                                    autoShowChildren = true,
                                )
                            }
                        }
                    } else {
                        if (uiState.searchResults.isEmpty() &&
                            searchStatus.resultStatus != SearchStatus.ResultStatus.LOAD
                        ) {
                            item(key = "search_empty") {
                                SaltEmptyHint(text = "No matching apps")
                            }
                        }
                        items(
                            items = uiState.searchResults,
                            key = { "search_${it.uid}" },
                            contentType = { "search-group" },
                        ) { group ->
                            val expanded = expandedSearchUids.value.contains(group.uid)
                            GroupBlock(
                                group = group,
                                expanded = expanded,
                                onToggleExpand = {
                                    if (group.apps.size > 1) {
                                        expandedSearchUids.value =
                                            if (expanded) expandedSearchUids.value - group.uid
                                            else expandedSearchUids.value + group.uid
                                    }
                                },
                                onOpenProfile = {
                                    collapseSearch()
                                    actions.onOpenProfile(group)
                                },
                                autoShowChildren = false,
                                highlightMatched = true,
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = bottomPadding),
                ) {
                    items(
                        items = uiState.groupedApps,
                        key = { it.uid },
                        contentType = { "group" },
                    ) { group ->
                        val expanded = expandedUids.value.contains(group.uid)
                        GroupBlock(
                            group = group,
                            expanded = expanded,
                            onToggleExpand = {
                                if (group.apps.size > 1) {
                                    expandedUids.value =
                                        if (expanded) expandedUids.value - group.uid
                                        else expandedUids.value + group.uid
                                }
                            },
                            onOpenProfile = { actions.onOpenProfile(group) },
                            autoShowChildren = false,
                            highlightMatched = false,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupBlock(
    group: GroupedApps,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenProfile: () -> Unit,
    autoShowChildren: Boolean,
    highlightMatched: Boolean = false,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        SuperUserGroupRow(
            group = group,
            selected = expanded,
            onToggleExpand = onToggleExpand,
            onClickPrimary = onOpenProfile,
        )
        val showChildren = if (autoShowChildren) group.apps.size > 1 else expanded && group.apps.size > 1
        AnimatedVisibility(
            visible = showChildren,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Column {
                group.apps.forEach { app ->
                    SimpleAppItem(
                        app = app,
                        matched = highlightMatched && group.matchedIdentifiers.contains(app.displayIdentifier),
                        onNavigate = onOpenProfile,
                    )
                }
                Spacer(Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun SimpleAppItem(
    app: AppInfo,
    matched: Boolean = false,
    onNavigate: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = SaltTheme.dimens.padding + 24.dp,
                end = SaltTheme.dimens.padding,
                top = 2.dp,
                bottom = 2.dp,
            )
            .clip(SaltTheme.shapes.medium)
            .background(
                if (matched) SaltTheme.colors.highlight.copy(alpha = 0.14f)
                else SaltTheme.colors.subBackground,
            )
            .clickable(onClick = onNavigate)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIconImage(
            packageInfo = app.packageInfo,
            label = app.label,
            modifier = Modifier.size(40.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = app.label,
                color = SaltTheme.colors.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = app.displayIdentifier,
                color = SaltTheme.colors.subText,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        Icon(
            imageVector = Icons.Filled.Remove,
            contentDescription = null,
            tint = SaltTheme.colors.subText,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun SuperUserGroupRow(
    group: GroupedApps,
    selected: Boolean,
    onToggleExpand: () -> Unit,
    onClickPrimary: () -> Unit,
) {
    val userId = group.uid / 100000
    val tags = buildList {
        if (group.anyAllowSu) {
            add(
                StatusMeta(
                    label = "ROOT",
                    bg = SaltTheme.colors.highlight,
                    fg = SaltTheme.colors.onHighlight,
                )
            )
        }
        if (group.shouldUmount) {
            add(
                StatusMeta(
                    label = "UMOUNT",
                    bg = SaltTheme.colors.warning.copy(alpha = 0.22f),
                    fg = SaltTheme.colors.warning,
                )
            )
        }
        if (group.anyCustom) {
            add(
                StatusMeta(
                    label = "CUSTOM",
                    bg = SaltTheme.colors.highlight.copy(alpha = 0.16f),
                    fg = SaltTheme.colors.highlight,
                )
            )
        }
        if (userId != 0) {
            add(
                StatusMeta(
                    label = "USER $userId",
                    bg = SaltTheme.colors.subText.copy(alpha = 0.2f),
                    fg = SaltTheme.colors.text,
                )
            )
        }
    }
    val summaryText = if (group.apps.size > 1) {
        stringResource(R.string.group_contains_apps, group.apps.size)
    } else {
        group.primary.displayIdentifier
    }
    val titleText = if (group.apps.size > 1) ownerNameForUid(group.uid) else group.primary.label

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SaltTheme.dimens.padding, vertical = 4.dp)
            .clip(SaltTheme.shapes.medium)
            .background(
                if (selected) SaltTheme.colors.highlight.copy(alpha = 0.12f)
                else SaltTheme.colors.subBackground,
            )
            .combinedClickable(
                onClick = onClickPrimary,
                onLongClick = if (group.apps.size > 1) onToggleExpand else null,
            )
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIconImage(
            packageInfo = group.primary.packageInfo,
            label = group.primary.label,
            modifier = Modifier.size(48.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = titleText,
                color = SaltTheme.colors.text,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = summaryText,
                color = SaltTheme.colors.subText,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (tags.isNotEmpty()) {
            Spacer(Modifier.width(8.dp))
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                tags.forEach { tag ->
                    StatusTag(
                        label = tag.label,
                        backgroundColor = tag.bg,
                        contentColor = tag.fg,
                    )
                }
            }
        }
        if (group.apps.size > 1) {
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = if (selected) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = null,
                tint = SaltTheme.colors.subText,
                modifier = Modifier
                    .size(22.dp)
                    .clickable(onClick = onToggleExpand),
            )
        }
    }
}
