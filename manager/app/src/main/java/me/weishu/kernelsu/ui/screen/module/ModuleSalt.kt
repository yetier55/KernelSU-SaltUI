package me.weishu.kernelsu.ui.screen.module

import android.annotation.SuppressLint
import android.app.Activity.RESULT_OK
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.FixedScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moriafly.salt.ui.Button
import com.moriafly.salt.ui.ButtonAppearance
import com.moriafly.salt.ui.ButtonIntent
import com.moriafly.salt.ui.Card
import com.moriafly.salt.ui.Icon
import com.moriafly.salt.ui.ItemDivider
import com.moriafly.salt.ui.ItemDropdown
import com.moriafly.salt.ui.RoundedColumn
import com.moriafly.salt.ui.SaltTheme
import com.moriafly.salt.ui.Switcher
import com.moriafly.salt.ui.Text
import com.moriafly.salt.ui.UnstableSaltUiApi
import com.moriafly.salt.ui.dialog.BasicDialog
import com.moriafly.salt.ui.popup.PopupActionMenu
import com.moriafly.salt.ui.popup.PopupMenuItem
import com.moriafly.salt.ui.popup.popupMenuAnchor
import com.moriafly.salt.ui.popup.rememberPopupMenuAnchor
import com.moriafly.salt.ui.screen.TitleBarButton
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import me.weishu.kernelsu.R
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.outlined.Search
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.platform.LocalDensity
import me.weishu.kernelsu.ui.component.SearchStatus
import me.weishu.kernelsu.data.model.Module
import me.weishu.kernelsu.data.model.ModuleUpdateInfo
import me.weishu.kernelsu.data.repository.isSoftRebootPreferred
import me.weishu.kernelsu.ui.component.ObserveAsEvents
import me.weishu.kernelsu.ui.component.ScrollToTopOnChange
import me.weishu.kernelsu.ui.component.dialog.rememberConfirmDialog
import me.weishu.kernelsu.ui.component.dialog.rememberLoadingDialog
import me.weishu.kernelsu.ui.component.salt.SaltEmptyHint
import me.weishu.kernelsu.ui.component.salt.SaltLargeTitleScreen
import me.weishu.kernelsu.ui.component.salt.SaltSearchOverlay
import me.weishu.kernelsu.ui.component.salt.SaltTag
import me.weishu.kernelsu.ui.component.salt.saltContentPadding
import me.weishu.kernelsu.ui.component.salt.scrollOffsetFromTop
import me.weishu.kernelsu.ui.theme.LocalModuleDescriptionMaxLines
import me.weishu.kernelsu.ui.util.getFileName
import me.weishu.kernelsu.ui.util.reboot

@OptIn(UnstableSaltUiApi::class)
@SuppressLint("StringFormatInvalid")
@Composable
fun ModulePagerSalt(
    uiState: ModuleUiState,
    confirmDialogState: ModuleConfirmDialogState?,
    moduleEvent: Flow<ModuleEffect>,
    actions: ModuleActions,
    bottomInnerPadding: Dp,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val listState = rememberLazyListState()
    val refreshTick = remember { mutableIntStateOf(0) }

    val shortcutState = rememberModuleShortcutState(context)
    var showShortcutDialog by remember { mutableStateOf(false) }

    val confirmDialog = rememberConfirmDialog(
        onConfirm = {
            when (val request = confirmDialogState?.request) {
                is ModuleConfirmRequest.Uninstall -> actions.onUninstallModule(request.module)
                is ModuleConfirmRequest.Update -> actions.onConfirmUpdate(request)
                null -> Unit
            }
        },
        onDismiss = actions.onDismissConfirmRequest,
    )

    LaunchedEffect(confirmDialogState) {
        confirmDialogState?.let {
            confirmDialog.showConfirm(
                title = it.title,
                content = it.content,
                markdown = it.markdown,
                html = it.html,
                confirm = it.confirm,
                dismiss = it.dismiss,
                restricted = it.restricted,
            )
        }
    }

    val installPromptWithName = stringResource(R.string.module_install_prompt_with_name, "%s")
    val moduleInstallTitle = stringResource(R.string.module)
    var pendingZipUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    val zipConfirmDialog = rememberConfirmDialog(
        onConfirm = {
            actions.onOpenFlash(pendingZipUris)
        },
    )

    val selectZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { activityResult ->
        if (activityResult.resultCode != RESULT_OK) {
            return@rememberLauncherForActivityResult
        }
        val data = activityResult.data ?: return@rememberLauncherForActivityResult
        val uris = mutableListOf<Uri>()
        val clipData = data.clipData
        if (clipData != null) {
            for (i in 0 until clipData.itemCount) {
                clipData.getItemAt(i)?.uri?.let { uris.add(it) }
            }
        } else {
            data.data?.let { uris.add(it) }
        }
        if (uris.size == 1) {
            actions.onOpenFlash(listOf(uris.first()))
        } else if (uris.size > 1) {
            pendingZipUris = uris
            val moduleNames = uris.mapIndexed { index, uri ->
                "\n${index + 1}. ${uri.getFileName(context) ?: uri.lastPathSegment.orEmpty()}"
            }.joinToString("")
            zipConfirmDialog.showConfirm(
                title = moduleInstallTitle,
                content = installPromptWithName.format(moduleNames),
            )
        }
    }

    val pickShortcutIconLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        shortcutState.updateIconUri(uri?.toString())
    }

    fun onModuleAddShortcut(module: Module, type: ShortcutType) {
        shortcutState.bindModule(module)
        shortcutState.selectType(type)
        showShortcutDialog = true
    }

    var bannerMessage by remember { mutableStateOf<String?>(null) }
    var bannerSoftReboot by remember { mutableStateOf(false) }
    val bannerJob = remember { mutableStateOf<Job?>(null) }
    ObserveAsEvents(moduleEvent) { event ->
        when (event) {
            is ModuleEffect.Toast -> {
                Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
            }

            is ModuleEffect.SnackBar -> {
                bannerJob.value?.cancel()
                bannerMessage = event.message
                bannerSoftReboot = isSoftRebootPreferred()
                bannerJob.value = scope.launch {
                    delay(6000L)
                    bannerMessage = null
                }
            }
        }
    }

    var sortMenuExpanded by remember { mutableStateOf(false) }
    val sortMenuAnchor = rememberPopupMenuAnchor()
    val searchStatus = uiState.searchStatus

    val fabExpanded by remember {
        var lastIndex = 0
        var lastOffset = 0
        var scrollDelta = 0f
        var expanded = true
        val thresholdPx = 100f
        derivedStateOf {
            val currentIndex = listState.firstVisibleItemIndex
            val currentOffset = listState.firstVisibleItemScrollOffset
            val delta = if (currentIndex == lastIndex) {
                (currentOffset - lastOffset).toFloat()
            } else if (currentIndex > lastIndex) {
                100f
            } else {
                -100f
            }
            scrollDelta = (scrollDelta + delta).coerceIn(-thresholdPx, thresholdPx)
            lastIndex = currentIndex
            lastOffset = currentOffset
            if (currentIndex == 0) {
                expanded = true
                scrollDelta = 0f
            } else if (expanded && scrollDelta >= thresholdPx) {
                expanded = false
                scrollDelta = 0f
            } else if (!expanded && scrollDelta <= -thresholdPx) {
                expanded = true
                scrollDelta = 0f
            }
            expanded
        }
    }

    val screenPadding = saltContentPadding(bottomExtra = bottomInnerPadding)

    Box(modifier = Modifier.fillMaxSize().background(SaltTheme.colors.background)) {
        SaltLargeTitleScreen(
            actionButton = null,
            title = stringResource(R.string.module),
            toolButtons = {
                TitleBarButton(onClick = actions.onOpenRepo) {
                    Icon(
                        imageVector = Icons.Outlined.Cloud,
                        contentDescription = stringResource(R.string.module_repos),
                        tint = SaltTheme.colors.text,
                        modifier = Modifier.size(22.dp),
                    )
                }
                if (!uiState.magiskInstalled) {
                    TitleBarButton(
                        onClick = {
                            actions.onSearchStatusChange(
                                searchStatus.copy(
                                    searchText = "",
                                    current = SearchStatus.Status.EXPANDED,
                                ),
                            )
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = stringResource(android.R.string.search_go),
                            tint = SaltTheme.colors.text,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    TitleBarButton(
                        onClick = { sortMenuAnchor.open { sortMenuExpanded = true } },
                        modifier = Modifier.popupMenuAnchor(sortMenuAnchor),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = stringResource(R.string.menu_sort),
                            tint = SaltTheme.colors.text,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxSize().background(SaltTheme.colors.background),
            contentPadding = screenPadding,
            scrollOffsetFromTop = { listState.scrollOffsetFromTop() },
            overlay = {
                if (!uiState.magiskInstalled) {
                    PopupActionMenu(
                        expanded = sortMenuExpanded,
                        onDismissRequest = { sortMenuExpanded = false },
                        anchor = sortMenuAnchor,
                    ) {
                        toggleItem(
                            text = { Text(stringResource(R.string.module_sort_action_first)) },
                            checked = uiState.sortActionFirst,
                            onCheckedChange = {
                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                actions.onToggleSortActionFirst()
                            },
                            closeOnClick = false,
                        )
                        toggleItem(
                            text = { Text(stringResource(R.string.module_sort_enabled_first)) },
                            checked = uiState.sortEnabledFirst,
                            onCheckedChange = {
                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                actions.onToggleSortEnabledFirst()
                            },
                            closeOnClick = false,
                        )
                        divider()
                        item(
                            text = { Text(stringResource(R.string.refresh_refresh)) },
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                actions.onRefresh()
                                refreshTick.intValue++
                            },
                        )
                    }
                }
            },
        ) { contentPadding ->
            if (uiState.magiskInstalled) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.module_magisk_conflict),
                        textAlign = TextAlign.Center,
                        color = SaltTheme.colors.text,
                    )
                }
                return@SaltLargeTitleScreen
            }

            val displayModules = uiState.moduleList
            val latestDisplayList = rememberUpdatedState(displayModules)
            val latestRefreshing = rememberUpdatedState(uiState.isRefreshing)
            ScrollToTopOnChange(
                listState,
                uiState.sortEnabledFirst,
                uiState.sortActionFirst,
                refreshTick.intValue,
                isBusy = { latestRefreshing.value },
            ) { latestDisplayList.value }

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = contentPadding.calculateTopPadding(),
                    bottom = contentPadding.calculateBottomPadding() + 88.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(13.dp),
            ) {
                if (!uiState.hasLoaded && uiState.isRefreshing && displayModules.isEmpty()) {
                    item(key = "loading", contentType = "hint") {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(48.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = SaltTheme.colors.highlight)
                        }
                    }
                } else if (displayModules.isEmpty()) {
                    item(key = "empty", contentType = "hint") {
                        SaltEmptyHint(text = stringResource(R.string.module_empty))
                    }
                } else {
                    items(displayModules, key = { it.id }, contentType = { "module" }) { module ->
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            ModuleSaltCard(
                                module = module,
                                updateInfo = uiState.updateInfo[module.id] ?: ModuleUpdateInfo.Empty,
                                actions = actions,
                                onModuleAddShortcut = { m, type -> onModuleAddShortcut(m, type) },
                            )
                        }
                    }
                }
            }
        }

        if (uiState.installButtonVisible && !searchStatus.shouldExpand()) {
            val moduleInstall = stringResource(id = R.string.module_install)
            val launchZipPicker: () -> Unit = {
                val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                    type = "application/zip"
                    putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                }
                selectZipLauncher.launch(intent)
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(
                        end = 16.dp,
                        bottom = (bottomInnerPadding - 8.dp).coerceAtLeast(0.dp) + 16.dp,
                    )
                    .animateContentSize(),
                contentAlignment = Alignment.BottomEnd,
            ) {
                if (fabExpanded) {
                    Button(
                        onClick = launchZipPicker,
                        text = moduleInstall,
                        leadingIcon = {
                            Icon(Icons.Filled.Add, contentDescription = null)
                        },
                        appearance = ButtonAppearance.Filled,
                    )
                } else {
                    Button(
                        onClick = launchZipPicker,
                        leadingIcon = {
                            Icon(Icons.Filled.Add, contentDescription = moduleInstall)
                        },
                        appearance = ButtonAppearance.Filled,
                    )
                }
            }
        }

        bannerMessage?.let { message ->
            val fabVisible = uiState.installButtonVisible && !searchStatus.shouldExpand()
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = bottomInnerPadding + (if (fabVisible) 88.dp else 16.dp),
                    )
                    .fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = message,
                        modifier = Modifier.weight(1f),
                        color = SaltTheme.colors.text,
                        fontSize = 13.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.size(8.dp))
                    Button(
                        onClick = {
                            reboot(if (bannerSoftReboot) "soft_reboot" else "")
                            bannerJob.value?.cancel()
                            bannerMessage = null
                        },
                        text = stringResource(if (bannerSoftReboot) R.string.reboot_soft else R.string.reboot),
                        appearance = ButtonAppearance.Plain,
                    )
                }
            }
        }

        SaltSearchOverlay(
            searchStatus = searchStatus,
            onSearchStatusChange = actions.onSearchStatusChange,
            contentPadding = screenPadding,
            resultContent = { searchListState, searchPadding ->
                LazyColumn(
                    state = searchListState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = searchPadding,
                    verticalArrangement = Arrangement.spacedBy(13.dp),
                ) {
                    if (uiState.searchResults.isEmpty() &&
                        searchStatus.resultStatus == SearchStatus.ResultStatus.EMPTY
                    ) {
                        item(key = "search_empty", contentType = "hint") {
                            SaltEmptyHint(text = "No matching modules")
                        }
                    }
                    items(
                        items = uiState.searchResults,
                        key = { "search_${it.id}" },
                        contentType = { "module" },
                    ) { module ->
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            ModuleSaltCard(
                                module = module,
                                updateInfo = uiState.updateInfo[module.id] ?: ModuleUpdateInfo.Empty,
                                actions = actions,
                                onModuleAddShortcut = { m, type -> onModuleAddShortcut(m, type) },
                            )
                        }
                    }
                }
            },
        )
    }

    ModuleShortcutSaltDialog(
        show = showShortcutDialog,
        onDismissRequest = { showShortcutDialog = false },
        shortcutState = shortcutState,
        onPickShortcutIcon = { pickShortcutIconLauncher.launch("image/*") },
        onDeleteShortcut = {
            shortcutState.deleteShortcut(context)
            showShortcutDialog = false
        },
        onConfirmShortcut = {
            shortcutState.createShortcut(context)
            showShortcutDialog = false
        },
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ModuleActionButton(
    onClick: () -> Unit,
    label: String?,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String = "",
    accentColor: Color? = null,
    onLongClick: (() -> Unit)? = null,
) {
    val backgroundColor = if (accentColor != null) {
        accentColor.copy(alpha = 0.12f)
    } else {
        SaltTheme.colors.text.copy(alpha = 0.07f)
    }
    Row(
        modifier = modifier
            .heightIn(min = 40.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(backgroundColor)
            .combinedClickable(
                enabled = enabled,
                onClickLabel = contentDescription,
                role = Role.Button,
                onLongClick = onLongClick,
                onClick = onClick,
            )
            .padding(horizontal = if (label != null) 12.dp else 11.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        icon()
        if (label != null) {
            Text(
                text = label,
                color = accentColor ?: (if (enabled) SaltTheme.colors.text else SaltTheme.colors.subText),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                modifier = Modifier.padding(start = 6.dp),
            )
        }
    }
}

@OptIn(UnstableSaltUiApi::class)
@Composable
private fun ModuleSaltCard(
    module: Module,
    updateInfo: ModuleUpdateInfo,
    actions: ModuleActions,
    onModuleAddShortcut: (Module, ShortcutType) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val loadingDialog = rememberLoadingDialog()
    val descriptionInteractionSource = remember { MutableInteractionSource() }
    val updateUrl = updateInfo.downloadUrl
    val hasUpdate = updateUrl.isNotEmpty()
    val hasDescription = module.description.isNotBlank()
    val maxLinesLimit = LocalModuleDescriptionMaxLines.current
    var expanded by rememberSaveable(module.id) { mutableStateOf(false) }
    var descriptionCanExpand by rememberSaveable(module.id) { mutableStateOf(true) }
    val canOpenWebUi = module.hasWebUi && !module.remove && module.enabled
    val textDecoration = if (module.remove) TextDecoration.LineThrough else null
    val moduleVersion = stringResource(id = R.string.module_version)
    val moduleAuthor = stringResource(id = R.string.module_author)
    val actionLabel = stringResource(R.string.action)
    val openLabel = stringResource(R.string.open)
    val updateLabel = stringResource(R.string.module_update)
    val uninstallLabel = stringResource(if (module.remove) R.string.undo else R.string.uninstall)

    val actionButtonsEnabled = !module.remove && module.enabled
    val showUpdateLabel = !module.hasActionScript || !module.hasWebUi
    val showUninstallLabel = !module.hasActionScript && !module.hasWebUi || !hasUpdate

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (canOpenWebUi || hasDescription) {
                        Modifier.clickable {
                            if (canOpenWebUi) {
                                actions.onOpenWebUi(module)
                            } else {
                                expanded = !expanded
                            }
                        }
                    } else {
                        Modifier
                    },
                )
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = module.name,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = SaltTheme.colors.text,
                        textDecoration = textDecoration,
                    )
                    Text(
                        text = "$moduleVersion: ${module.version}",
                        fontSize = 12.sp,
                        color = SaltTheme.colors.subText,
                        textDecoration = textDecoration,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    Text(
                        text = "$moduleAuthor: ${module.author}",
                        fontSize = 12.sp,
                        color = SaltTheme.colors.subText,
                        textDecoration = textDecoration,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }

                Spacer(Modifier.size(12.dp))
                Box(
                    modifier = Modifier
                        .alpha(if (module.update) 0.45f else 1f)
                        .toggleable(
                            value = module.enabled,
                            enabled = !module.update,
                            role = Role.Switch,
                            onValueChange = { onCheck ->
                                if (onCheck != module.enabled) actions.onToggleModule(module)
                            },
                        )
                        .padding(4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Switcher(state = module.enabled)
                }
            }

            if (hasDescription) {
                Spacer(modifier = Modifier.height(8.dp))
                ExpandableDescriptionText(
                    text = module.description,
                    expanded = expanded,
                    maxLinesLimit = maxLinesLimit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (canOpenWebUi) {
                                Modifier.clickable(
                                    interactionSource = descriptionInteractionSource,
                                    indication = null,
                                ) {
                                    if (descriptionCanExpand) {
                                        expanded = !expanded
                                    } else {
                                        actions.onOpenWebUi(module)
                                    }
                                }
                            } else {
                                Modifier
                            },
                        ),
                    color = SaltTheme.colors.subText,
                    fontSize = 13.sp,
                    textDecoration = textDecoration,
                    onCanExpandChange = { descriptionCanExpand = it },
                )
            }

            if (module.metamodule || module.preinitWarning() != null) {
                Row(
                    modifier = Modifier.padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (module.metamodule) {
                        SaltTag(text = "META", color = SaltTheme.colors.highlight)
                    }
                    module.preinitWarning()?.let { warningRes ->
                        SaltTag(text = stringResource(warningRes), color = SaltTheme.colors.error)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            ItemDivider(startIndent = 0.dp)
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (actionButtonsEnabled && module.hasActionScript) {
                        ModuleActionButton(
                            onClick = { actions.onExecuteModuleAction(module) },
                            onLongClick = { onModuleAddShortcut(module, ShortcutType.Action) },
                            label = null,
                            contentDescription = actionLabel,
                            icon = {
                                Icon(
                                    imageVector = Icons.Outlined.PlayArrow,
                                    contentDescription = null,
                                    tint = SaltTheme.colors.text,
                                    modifier = Modifier.size(19.dp),
                                )
                            },
                        )
                    }
                    if (actionButtonsEnabled && module.hasWebUi) {
                        ModuleActionButton(
                            onClick = { actions.onOpenWebUi(module) },
                            onLongClick = { onModuleAddShortcut(module, ShortcutType.WebUI) },
                            label = null,
                            contentDescription = openLabel,
                            icon = {
                                Icon(
                                    imageVector = Icons.Outlined.Code,
                                    contentDescription = null,
                                    tint = SaltTheme.colors.text,
                                    modifier = Modifier.size(19.dp),
                                )
                            },
                        )
                    }
                }

                Spacer(Modifier.weight(1f))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (hasUpdate) {
                        ModuleActionButton(
                            onClick = {
                                if (!module.remove) {
                                    scope.launch {
                                        loadingDialog.withLoading {
                                            actions.onRequestUpdateConfirmation(module, updateInfo)
                                        }
                                    }
                                }
                            },
                            enabled = !module.remove,
                            label = if (showUpdateLabel) updateLabel else null,
                            contentDescription = updateLabel,
                            accentColor = SaltTheme.colors.highlight,
                            icon = {
                                Icon(
                                    imageVector = Icons.Outlined.Download,
                                    contentDescription = null,
                                    tint = SaltTheme.colors.highlight,
                                    modifier = Modifier.size(19.dp),
                                )
                            },
                        )
                    }
                    ModuleActionButton(
                        onClick = {
                            if (module.remove) {
                                scope.launch {
                                    loadingDialog.withLoading { actions.onUndoUninstallModule(module) }
                                }
                            } else {
                                actions.onRequestUninstallConfirmation(module)
                            }
                        },
                        label = if (showUninstallLabel) uninstallLabel else null,
                        contentDescription = uninstallLabel,
                        accentColor = if (module.remove) null else SaltTheme.colors.error,
                        icon = {
                            Icon(
                                imageVector = if (module.remove) Icons.Outlined.Refresh else Icons.Outlined.Delete,
                                contentDescription = null,
                                tint = if (module.remove) SaltTheme.colors.text else SaltTheme.colors.error,
                                modifier = Modifier.size(19.dp),
                            )
                        },
                    )
                }
            }
        }
    }
}

@OptIn(UnstableSaltUiApi::class)
@Composable
private fun ModuleShortcutSaltDialog(
    show: Boolean,
    onDismissRequest: () -> Unit,
    shortcutState: ModuleShortcutState,
    onPickShortcutIcon: () -> Unit,
    onDeleteShortcut: () -> Unit,
    onConfirmShortcut: () -> Unit,
) {
    if (!show) return
    val context = LocalContext.current
    val resources = LocalResources.current

    fun copyShortcutUrl() {
        val url = shortcutState.buildShortcutUrl() ?: return
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("KernelSU deep link", url))
        Toast.makeText(context, resources.getString(R.string.module_shortcut_scheme_copied), Toast.LENGTH_SHORT).show()
    }

    BasicDialog(onDismissRequest = onDismissRequest) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(min = 280.dp)
                .heightIn(max = 480.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.module_shortcut_title),
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = SaltTheme.colors.text,
            )

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .padding(vertical = 6.dp)
                    .size(96.dp)
                    .clip(RoundedCornerShape(24.dp)),
            ) {
                val preview = shortcutState.previewIcon
                if (preview != null) {
                    Image(
                        bitmap = preview,
                        modifier = Modifier.size(96.dp),
                        contentDescription = null,
                    )
                } else {
                    Box(modifier = Modifier.size(96.dp).background(Color.White))
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_foreground),
                        contentDescription = null,
                        contentScale = FixedScale(1.5f),
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Button(
                    onClick = onPickShortcutIcon,
                    text = stringResource(R.string.module_shortcut_icon_pick),
                    appearance = ButtonAppearance.Subtle,
                )
                if (shortcutState.iconUri != shortcutState.defaultShortcutIconUri) {
                    Box(
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable { shortcutState.resetIconToDefault() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = null,
                            tint = SaltTheme.colors.text,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.module_shortcut_name_label),
                    fontSize = 12.sp,
                    color = SaltTheme.colors.subText,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(SaltTheme.shapes.medium)
                        .background(SaltTheme.colors.background)
                        .border(Dp.Hairline, SaltTheme.colors.stroke, SaltTheme.shapes.medium)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    BasicTextField(
                        state = shortcutState.nameField,
                        modifier = Modifier.fillMaxWidth(),
                        lineLimits = TextFieldLineLimits.SingleLine,
                        textStyle = TextStyle(
                            color = SaltTheme.colors.text,
                            fontSize = 15.sp,
                        ),
                        keyboardOptions = KeyboardOptions.Default,
                        cursorBrush = SolidColor(SaltTheme.colors.highlight),
                    )
                }
            }

            val selectedTypeText = if (shortcutState.selectedType == ShortcutType.Action) {
                stringResource(R.string.action)
            } else {
                "WebUI"
            }
            RoundedColumn(paddingValues = PaddingValues(vertical = 2.dp)) {
                ItemDropdown(
                    text = "Type",
                    value = selectedTypeText,
                ) {
                    if (shortcutState.supportsActionShortcut || shortcutState.selectedType == ShortcutType.Action) {
                        PopupMenuItem(
                            onClick = {
                                shortcutState.selectType(ShortcutType.Action)
                                state.dismiss()
                            },
                            selected = shortcutState.selectedType == ShortcutType.Action,
                            text = stringResource(R.string.action),
                        )
                    }
                    if (shortcutState.supportsWebUiShortcut || shortcutState.selectedType == ShortcutType.WebUI) {
                        PopupMenuItem(
                            onClick = {
                                shortcutState.selectType(ShortcutType.WebUI)
                                state.dismiss()
                            },
                            selected = shortcutState.selectedType == ShortcutType.WebUI,
                            text = "WebUI",
                        )
                    }
                }
            }

            Button(
                onClick = ::copyShortcutUrl,
                text = stringResource(R.string.module_shortcut_copy_scheme),
                appearance = ButtonAppearance.Subtle,
                modifier = Modifier.fillMaxWidth(),
            )

            if (shortcutState.hasExistingShortcut) {
                Button(
                    onClick = onDeleteShortcut,
                    text = stringResource(R.string.module_shortcut_delete),
                    appearance = ButtonAppearance.Subtle,
                    intent = ButtonIntent.Destructive,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Button(
                    onClick = onDismissRequest,
                    text = stringResource(id = android.R.string.cancel),
                    appearance = ButtonAppearance.Subtle,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = onConfirmShortcut,
                    text = stringResource(
                        if (shortcutState.hasExistingShortcut) R.string.module_update else android.R.string.ok
                    ),
                    enabled = shortcutState.nameField.text.isNotBlank() && shortcutState.selectedType != null,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
