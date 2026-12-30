@file:OptIn(com.moriafly.salt.ui.UnstableSaltUiApi::class)

package me.weishu.kernelsu.ui.screen.modulerepo

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.rounded.Star
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moriafly.salt.ui.Button
import com.moriafly.salt.ui.ButtonAppearance
import com.moriafly.salt.ui.Card
import com.moriafly.salt.ui.Icon
import com.moriafly.salt.ui.Item
import com.moriafly.salt.ui.ItemArrowType
import com.moriafly.salt.ui.ItemDivider
import com.moriafly.salt.ui.ItemDropdown
import com.moriafly.salt.ui.ItemOuterTitle
import com.moriafly.salt.ui.ItemValue
import com.moriafly.salt.ui.RoundedColumn
import com.moriafly.salt.ui.SaltTheme
import com.moriafly.salt.ui.Text
import com.moriafly.salt.ui.popup.PopupMenuItem
import com.moriafly.salt.ui.screen.BasicScreen
import com.moriafly.salt.ui.screen.TitleBarButton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.model.RepoModule
import me.weishu.kernelsu.data.model.RepoRelease
import me.weishu.kernelsu.ui.component.ScrollToTopOnChange
import me.weishu.kernelsu.ui.component.dialog.ConfirmDialogHandle
import me.weishu.kernelsu.ui.component.dialog.rememberConfirmDialog
import me.weishu.kernelsu.ui.component.markdown.MarkdownContent
import me.weishu.kernelsu.ui.component.markdown.NativeDocumentContent
import me.weishu.kernelsu.ui.component.markdown.rememberNativeDocument
import me.weishu.kernelsu.ui.component.salt.SaltEmptyHint
import me.weishu.kernelsu.ui.component.salt.SaltFilterChip
import me.weishu.kernelsu.ui.component.salt.SaltLoadingContent
import me.weishu.kernelsu.ui.component.salt.SaltProgressBar
import me.weishu.kernelsu.ui.component.salt.SaltSearchField
import me.weishu.kernelsu.ui.component.salt.SaltTag
import me.weishu.kernelsu.ui.screen.module.ExpandableDescriptionText
import me.weishu.kernelsu.ui.screen.scriptrun.lastRunText
import me.weishu.kernelsu.ui.theme.LocalModuleDescriptionMaxLines
import me.weishu.kernelsu.ui.util.isDownloadAvailable
import me.weishu.kernelsu.ui.util.rememberContentReady
import java.text.NumberFormat

private val repoSortOptions = listOf(
    RepoSort.UPDATED to R.string.module_repos_sort_updated,
    RepoSort.NAME to R.string.module_repos_sort_name,
    RepoSort.STARS to R.string.module_repos_sort_stars,
)

@Composable
private fun repoSortLabel(sort: RepoSort): String = when (sort) {
    RepoSort.UPDATED -> stringResource(R.string.module_repos_sort_updated)
    RepoSort.NAME -> stringResource(R.string.module_repos_sort_name)
    RepoSort.STARS -> stringResource(R.string.module_repos_sort_stars)
}

@Composable
fun ModuleRepoSalt(
    state: ModuleRepoUiState,
    actions: ModuleRepoActions,
) {
    val iconLoader = rememberRepoIconLoader()
    val browseListState = rememberLazyListState()
    val searchListState = rememberLazyListState()
    val refreshTick = remember { mutableIntStateOf(0) }
    val isSearching = state.searchStatus.searchText.isNotEmpty()

    val isLoading = state.modules.isEmpty()
    val hadDataOnEntry = remember { state.modules.isNotEmpty() }
    val contentReady = hadDataOnEntry || rememberContentReady()

    val latestModules = rememberUpdatedState(state.modules)
    val latestSearchResults = rememberUpdatedState(state.searchResults)
    val latestRefreshing = rememberUpdatedState(state.isRefreshing)
    ScrollToTopOnChange(
        browseListState,
        state.sortOrder,
        refreshTick.intValue,
        isBusy = { latestRefreshing.value },
    ) { latestModules.value }
    ScrollToTopOnChange(searchListState, state.searchStatus.searchText) { latestSearchResults.value }

    BasicScreen(
        onBack = actions.onBack,
        title = stringResource(R.string.module_repos),
        modifier = Modifier
            .fillMaxSize()
            .background(SaltTheme.colors.background),
        toolButtons = {
            TitleBarButton(
                onClick = {
                    actions.onRefresh()
                    refreshTick.intValue++
                },
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = stringResource(R.string.refresh_refresh),
                    tint = SaltTheme.colors.text,
                    modifier = Modifier.size(22.dp),
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
        ) {
            SaltSearchField(
                value = state.searchStatus.searchText,
                onValueChange = {
                    if (it.isEmpty()) actions.onClearSearch() else actions.onSearchTextChange(it)
                },
                placeholder = stringResource(android.R.string.search_go),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                repoSortOptions.forEach { (order, resId) ->
                    SaltFilterChip(
                        selected = state.sortOrder == order,
                        onClick = { actions.onSetSortOrder(order) },
                        label = stringResource(resId),
                    )
                }
            }

            val bottomPadding = innerPadding.calculateBottomPadding() + 16.dp
            if (!isSearching && (!contentReady || isLoading)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    val emptyMessage = state.emptyStateMessage
                    if (emptyMessage != null) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = stringResource(emptyMessage),
                                color = SaltTheme.colors.subText,
                                fontSize = 15.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 24.dp),
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = actions.onRefresh,
                                text = stringResource(R.string.network_retry),
                                appearance = ButtonAppearance.Subtle,
                            )
                        }
                    } else {
                        SaltLoadingContent(modifier = Modifier.fillMaxSize())
                    }
                }
            } else {
                LazyColumn(
                    state = if (isSearching) searchListState else browseListState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(top = 4.dp, bottom = bottomPadding),
                ) {
                    if (!isSearching && state.stale) {
                        item(key = "__notice_stale", contentType = "notice") {
                            Text(
                                text = stringResource(R.string.module_repo_using_cache),
                                fontSize = 12.sp,
                                color = SaltTheme.colors.subText,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                            )
                        }
                    }
                    if (!isSearching) {
                        item(key = "__sort_dropdown", contentType = "sort") {
                            RoundedColumn(
                                paddingValues = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                            ) {
                                ItemDropdown(
                                    text = stringResource(R.string.menu_sort),
                                    value = repoSortLabel(state.sortOrder),
                                ) {
                                    repoSortOptions.forEach { (order, resId) ->
                                        PopupMenuItem(
                                            onClick = {
                                                actions.onSetSortOrder(order)
                                                this@ItemDropdown.state.dismiss()
                                            },
                                            selected = state.sortOrder == order,
                                            text = stringResource(resId),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    val modules = if (isSearching) state.searchResults else state.modules
                    if (isSearching && modules.isEmpty()) {
                        item(key = "__search_empty") {
                            SaltEmptyHint(text = stringResource(R.string.module_repo_empty))
                        }
                    } else {
                        items(modules, key = { it.moduleId }, contentType = { "module" }) { module ->
                            RepoModuleSaltCard(
                                module = module,
                                state = state,
                                iconLoader = iconLoader,
                                onClick = { actions.onOpenRepoDetail(module) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RepoModuleSaltCard(
    module: RepoModule,
    state: ModuleRepoUiState,
    iconLoader: RepoIconLoader,
    onClick: () -> Unit,
) {
    val moduleAuthor = stringResource(id = R.string.module_author)
    val installState = repoInstallStateOf(module, state.installedVersions)
    val maxLinesLimit = LocalModuleDescriptionMaxLines.current
    var summaryExpanded by rememberSaveable(module.moduleId) { mutableStateOf(false) }
    var summaryCanExpand by rememberSaveable(module.moduleId) { mutableStateOf(true) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            if (module.moduleName.isNotEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(SaltTheme.colors.subBackground),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = module.moduleName.take(1).uppercase(),
                            color = SaltTheme.colors.subText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        RepoModuleIcon(iconLoader, module.iconUrl, size = 32.dp)
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = module.moduleName,
                        modifier = Modifier.weight(1f),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SaltTheme.colors.text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            RepoSaltBadges(
                metamodule = module.metamodule,
                isScript = module.isScript,
                installState = installState,
                tags = module.tags,
            )
            if (module.moduleId.isNotEmpty()) {
                Text(
                    text = "ID: ${module.moduleId}",
                    fontSize = 12.sp,
                    color = SaltTheme.colors.subText,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            if (module.authors.isNotEmpty()) {
                Text(
                    text = "$moduleAuthor: ${module.authors}",
                    fontSize = 12.sp,
                    color = SaltTheme.colors.subText,
                    modifier = Modifier.padding(top = 1.dp),
                )
            }
            if (module.summary.isNotEmpty()) {
                ExpandableDescriptionText(
                    text = module.summary,
                    expanded = summaryExpanded,
                    maxLinesLimit = maxLinesLimit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            if (summaryCanExpand) {
                                summaryExpanded = !summaryExpanded
                            } else {
                                onClick()
                            }
                        },
                    color = SaltTheme.colors.subText,
                    fontSize = 14.sp,
                    onCanExpandChange = { summaryCanExpand = it },
                )
            }
            ItemDivider(modifier = Modifier.padding(top = 10.dp, bottom = 8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = module.latestVersion,
                    fontSize = 12.sp,
                    color = SaltTheme.colors.subText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                module.stars?.takeIf { it > 0 }?.let { stars ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = stringResource(R.string.module_repos_sort_stars),
                            tint = SaltTheme.colors.subText,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = formatStarCount(stars),
                            fontSize = 12.sp,
                            color = SaltTheme.colors.subText,
                            modifier = Modifier.padding(start = 4.dp),
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                if (module.latestReleaseTime.isNotEmpty()) {
                    Text(
                        text = module.latestReleaseTime,
                        fontSize = 12.sp,
                        color = SaltTheme.colors.subText,
                        textAlign = TextAlign.End,
                    )
                }
            }
        }
    }
}

@Composable
private fun RepoSaltBadges(
    metamodule: Boolean,
    isScript: Boolean,
    installState: RepoInstallState,
    tags: List<String>,
) {
    if (!metamodule && !isScript && installState == RepoInstallState.NONE && tags.isEmpty()) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(top = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (metamodule) {
            SaltTag(text = "META", color = SaltTheme.colors.highlight)
        }
        if (isScript) {
            SaltTag(text = stringResource(R.string.module_repo_script_badge), color = SaltTheme.colors.success)
        }
        when (installState) {
            RepoInstallState.UPDATABLE -> SaltTag(
                text = stringResource(R.string.module_repo_update_available),
                color = SaltTheme.colors.warning,
            )
            RepoInstallState.INSTALLED -> SaltTag(
                text = stringResource(R.string.module_repo_installed),
                color = SaltTheme.colors.success,
            )
            RepoInstallState.NONE -> Unit
        }
        tags.take(5).forEach { tag ->
            SaltTag(text = tag, color = SaltTheme.colors.subText)
        }
    }
}

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun ModuleRepoDetailSalt(
    state: ModuleRepoDetailUiState,
    actions: ModuleRepoDetailActions,
) {
    val module = state.module
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val confirmTitle = stringResource(if (state.isScript) R.string.script_run_title else R.string.module_install)
    var pendingDownload by remember { mutableStateOf<(() -> Unit)?>(null) }
    val confirmDialog = rememberConfirmDialog(onConfirm = { pendingDownload?.invoke() })
    val webLinkLabel = stringResource(R.string.module_repo_homepage)

    BasicScreen(
        onBack = actions.onBack,
        title = state.detail?.module?.moduleName ?: module.moduleName,
        modifier = Modifier
            .fillMaxSize()
            .background(SaltTheme.colors.background),
        toolButtons = {
            if (state.webUrl.isNotEmpty()) {
                TitleBarButton(onClick = actions.onOpenWebUrl) {
                    Icon(
                        imageVector = Icons.Outlined.Link,
                        contentDescription = webLinkLabel,
                        tint = SaltTheme.colors.text,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        },
    ) { innerPadding ->
        val tabs = listOf(
            stringResource(R.string.tab_readme),
            stringResource(R.string.tab_releases),
            stringResource(R.string.tab_info),
        )
        var selectedTab by rememberSaveable { mutableIntStateOf(0) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                tabs.forEachIndexed { index, label ->
                    SaltFilterChip(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        label = label,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                val bottomPadding = innerPadding.calculateBottomPadding() + 16.dp
                when (selectedTab) {
                    0 -> RepoSaltReadme(
                        state = state,
                        onRetry = actions.onRetry,
                        modifier = Modifier.fillMaxSize(),
                    )

                    1 -> RepoSaltReleases(
                        state = state,
                        onRetry = actions.onRetry,
                        bottomPadding = bottomPadding,
                        confirmTitle = confirmTitle,
                        confirmDialog = confirmDialog,
                        scope = scope,
                        onInstallModule = actions.onInstallModule,
                        context = context,
                        setPendingDownload = { pendingDownload = it },
                        onOpenUrl = actions.onOpenUrl,
                    )

                    else -> RepoSaltInfo(
                        state = state,
                        bottomPadding = bottomPadding,
                        onOpenUrl = actions.onOpenUrl,
                    )
                }
            }
        }
    }
}

@Composable
private fun RepoSaltDetailPlaceholder(
    state: ModuleRepoDetailUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when {
            state.notInIndex -> Text(
                text = stringResource(R.string.module_repo_not_in_index),
                color = SaltTheme.colors.subText,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp),
            )

            state.detail == null && state.loaded && state.loadFailed -> Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.module_repo_load_failed),
                    color = SaltTheme.colors.subText,
                    fontSize = 15.sp,
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onRetry,
                    text = stringResource(R.string.network_retry),
                    appearance = ButtonAppearance.Subtle,
                )
            }

            state.detail == null -> SaltLoadingContent(modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun RepoSaltReadme(
    state: ModuleRepoDetailUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val detail = state.detail
    Column(modifier = modifier) {
        if (detail?.fromCache == true && !state.notInIndex) {
            Text(
                text = stringResource(R.string.module_repo_using_cache),
                fontSize = 12.sp,
                color = SaltTheme.colors.subText,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            )
        }
        val showPlaceholder = state.notInIndex || detail == null ||
            (detail.readmeHtml == null)
        if (!showPlaceholder && detail != null) {
            // readmeHtml is registry HTML; bound height via weight(1f) for MarkdownContent scroll.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 20.dp),
            ) {
                MarkdownContent(
                    content = detail.readmeHtml.orEmpty(),
                    isMarkdown = false,
                    restrictedBaseUrl = detail.readmeBaseUrl,
                )
            }
        } else {
            Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                when {
                    state.notInIndex || detail == null -> RepoSaltDetailPlaceholder(
                        state = state,
                        onRetry = onRetry,
                        modifier = Modifier.fillMaxSize(),
                    )

                    detail.readmeFailed -> Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.module_repo_readme_failed),
                            color = SaltTheme.colors.subText,
                            fontSize = 15.sp,
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = onRetry,
                            text = stringResource(R.string.network_retry),
                            appearance = ButtonAppearance.Subtle,
                        )
                    }

                    else -> SaltEmptyHint(
                        text = stringResource(R.string.module_repo_no_readme),
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}

@Composable
private fun RepoSaltReleases(
    state: ModuleRepoDetailUiState,
    onRetry: () -> Unit,
    bottomPadding: Dp,
    confirmTitle: String,
    confirmDialog: ConfirmDialogHandle,
    scope: CoroutineScope,
    onInstallModule: (android.net.Uri) -> Unit,
    context: Context,
    setPendingDownload: ((() -> Unit)) -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    val detail = state.detail
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 4.dp, bottom = bottomPadding),
    ) {
        if (detail == null) {
            item(key = "__detail_status") {
                Box(modifier = Modifier.fillMaxWidth().height(300.dp)) {
                    RepoSaltDetailPlaceholder(state = state, onRetry = onRetry, modifier = Modifier.fillMaxSize())
                }
            }
            return@LazyColumn
        }
        if (detail.fromCache) {
            item(key = "__notice_cached", contentType = "notice") {
                Text(
                    text = stringResource(R.string.module_repo_using_cache),
                    fontSize = 12.sp,
                    color = SaltTheme.colors.subText,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                )
            }
        }
        items(
            items = detail.releases,
            key = { "release_${it.tag}" },
            contentType = { "release" },
        ) { rel ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
            ) {
                Column {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    ) {
                        Text(
                            text = rel.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SaltTheme.colors.text,
                        )
                        Text(
                            text = if (rel.name == rel.tag) rel.version else "${rel.tag} / ${rel.version}",
                            fontSize = 12.sp,
                            color = SaltTheme.colors.subText,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                        if (rel.publishedAt.isNotBlank()) {
                            Text(
                                text = rel.publishedAt,
                                fontSize = 12.sp,
                                color = SaltTheme.colors.subText,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                    }
                    val changelog = rememberNativeDocument(rel.changelogHtml)
                    if (changelog != null) {
                        ItemDivider()
                        NativeDocumentContent(
                            document = changelog,
                            baseUrl = detail.readmeBaseUrl,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                        )
                    }
                    ItemDivider()
                    RepoSaltReleaseZip(
                        release = rel,
                        canInstall = state.canInstall,
                        isScript = state.isScript,
                        confirmTitle = confirmTitle,
                        confirmDialog = confirmDialog,
                        scope = scope,
                        context = context,
                        setPendingDownload = setPendingDownload,
                        onInstallModule = onInstallModule,
                    )
                    ItemDivider()
                    RepoSaltLinkItem(
                        label = stringResource(R.string.module_repo_release_page),
                        value = rel.tagCommit.take(12),
                        url = rel.releaseUrl,
                        onOpenUrl = onOpenUrl,
                    )
                    rel.attestationUrl?.let { url ->
                        ItemDivider()
                        RepoSaltLinkItem(
                            label = stringResource(R.string.module_repo_attestation),
                            value = null,
                            url = url,
                            onOpenUrl = onOpenUrl,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RepoSaltReleaseZip(
    release: RepoRelease,
    canInstall: Boolean,
    isScript: Boolean,
    confirmTitle: String,
    confirmDialog: ConfirmDialogHandle,
    scope: CoroutineScope,
    context: Context,
    setPendingDownload: ((() -> Unit)) -> Unit,
    onInstallModule: (android.net.Uri) -> Unit,
) {
    val handle = rememberReleaseDownload(release)
    val onClickDownload = {
        val startText = context.getString(R.string.module_start_downloading, release.zipName)
        setPendingDownload { scope.startReleaseDownload(context, release, handle) }
        confirmDialog.showConfirm(title = confirmTitle, content = startText)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(text = release.zipName, fontSize = 14.sp, color = SaltTheme.colors.text)
        Text(
            text = formatFileSize(release.zipSize),
            fontSize = 12.sp,
            color = SaltTheme.colors.subText,
            modifier = Modifier.padding(top = 2.dp),
        )
        Text(
            text = "SHA-256: ${shortHash(release.sha256)}",
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            color = SaltTheme.colors.subText,
        )
        if (release.immutable) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 2.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Verified,
                    contentDescription = null,
                    tint = SaltTheme.colors.subText,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.module_repo_immutable_release),
                    fontSize = 12.sp,
                    color = SaltTheme.colors.subText,
                )
            }
        }
        if (canInstall) {
            Spacer(Modifier.height(10.dp))
            val downloadedUri = handle.downloadedUri
            if (downloadedUri != null) {
                Button(
                    onClick = {
                        scope.launch {
                            if (isDownloadAvailable(downloadedUri)) {
                                onInstallModule(downloadedUri)
                            } else {
                                handle.setDownloaded(null)
                            }
                        }
                    },
                    text = stringResource(if (isScript) R.string.script_run else R.string.install),
                    appearance = ButtonAppearance.Filled,
                )
            } else {
                Button(
                    onClick = onClickDownload,
                    enabled = !handle.isDownloading,
                    text = stringResource(R.string.download),
                    appearance = ButtonAppearance.Subtle,
                )
            }
            if (downloadedUri == null && handle.isDownloading) {
                Spacer(Modifier.height(8.dp))
                SaltProgressBar(
                    progress = handle.progress / 100f,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun RepoSaltLinkItem(
    label: String,
    value: String?,
    url: String?,
    onOpenUrl: (String) -> Unit,
) {
    when {
        !url.isNullOrEmpty() -> Item(
            onClick = { onOpenUrl(url) },
            text = label,
            sub = value,
            arrowType = ItemArrowType.Link,
        )

        value != null -> ItemValue(text = label, sub = value)
        else -> Item(onClick = {}, text = label, arrowType = ItemArrowType.None)
    }
}

@Composable
private fun RepoSaltInfo(
    state: ModuleRepoDetailUiState,
    bottomPadding: Dp,
    onOpenUrl: (String) -> Unit,
) {
    val detail = state.detail
    val authors = detail?.module?.authorList?.map { AuthorArg(it.name, it.link) } ?: state.module.authorsList
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 4.dp, bottom = bottomPadding),
    ) {
        item(key = "notices") {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                if (state.notInIndex) {
                    Text(
                        text = stringResource(R.string.module_repo_not_in_index),
                        fontSize = 14.sp,
                        color = SaltTheme.colors.error,
                    )
                }
                if (state.isScript) {
                    Text(
                        text = lastRunText(LocalContext.current, state.lastRun),
                        fontSize = 14.sp,
                        color = SaltTheme.colors.subText,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                if (detail?.healthStale == true) {
                    Text(
                        text = stringResource(R.string.module_repo_health_stale),
                        fontSize = 14.sp,
                        color = SaltTheme.colors.subText,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                if (detail?.fromCache == true) {
                    Text(
                        text = stringResource(R.string.module_repo_using_cache),
                        fontSize = 14.sp,
                        color = SaltTheme.colors.subText,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        }
        if (authors.isNotEmpty()) {
            item(key = "authors") {
                Column {
                    ItemOuterTitle(text = stringResource(R.string.module_author))
                    RoundedColumn {
                        authors.forEachIndexed { index, author ->
                            RepoSaltLinkItem(
                                label = author.name,
                                value = null,
                                url = author.link,
                                onOpenUrl = onOpenUrl,
                            )
                            if (index < authors.lastIndex) ItemDivider()
                        }
                    }
                }
            }
        }
        if (detail != null) {
            item(key = "source") {
                Column {
                    ItemOuterTitle(text = stringResource(R.string.module_repos_source_code))
                    RoundedColumn {
                        RepoSaltLinkItem(
                            label = detail.sourceFullName,
                            value = stringResource(R.string.module_repo_source_commit, detail.sourceCommit.take(12)),
                            url = detail.sourceUrl,
                            onOpenUrl = onOpenUrl,
                        )
                    }
                }
            }
            item(key = "info") {
                val versionText = "${detail.module.latestVersion} (${detail.module.latestVersionCode})"
                val rows = buildList<@Composable () -> Unit> {
                    add {
                        RepoSaltLinkItem(stringResource(R.string.module_version), versionText, null, onOpenUrl)
                    }
                    detail.module.tags.takeIf { it.isNotEmpty() }?.let { tags ->
                        add {
                            RepoSaltLinkItem(
                                stringResource(R.string.module_repo_tags),
                                tags.joinToString(", "),
                                null,
                                onOpenUrl,
                            )
                        }
                    }
                    detail.module.stars?.let { stars ->
                        add {
                            RepoSaltLinkItem(
                                stringResource(R.string.module_repo_stars),
                                listOfNotNull(
                                    NumberFormat.getIntegerInstance().format(stars),
                                    detail.module.starsRepository,
                                ).joinToString(" / "),
                                starsUrl(detail.module.starsRepository),
                                onOpenUrl,
                            )
                        }
                    }
                    detail.license?.let { license ->
                        add {
                            RepoSaltLinkItem(stringResource(R.string.module_repo_license), license, null, onOpenUrl)
                        }
                    }
                    detail.homepage?.let { url ->
                        add {
                            RepoSaltLinkItem(stringResource(R.string.module_repo_homepage), url, url, onOpenUrl)
                        }
                    }
                    detail.support?.let { url ->
                        add {
                            RepoSaltLinkItem(stringResource(R.string.module_repo_support), url, url, onOpenUrl)
                        }
                    }
                    add {
                        RepoSaltLinkItem(
                            stringResource(R.string.module_repo_integrity),
                            stringResource(R.string.module_repo_integrity_desc),
                            null,
                            onOpenUrl,
                        )
                    }
                }
                Column {
                    ItemOuterTitle(text = stringResource(R.string.tab_info))
                    RoundedColumn {
                        rows.forEachIndexed { index, row ->
                            row()
                            if (index < rows.lastIndex) ItemDivider()
                        }
                    }
                }
            }
        }
        item(key = "bottom_space") {
            Spacer(Modifier.height(12.dp))
        }
    }
}
