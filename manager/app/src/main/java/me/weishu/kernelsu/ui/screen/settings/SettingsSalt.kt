@file:OptIn(com.moriafly.salt.ui.UnstableSaltUiApi::class)

package me.weishu.kernelsu.ui.screen.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.Rule
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Adb
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeveloperMode
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LayersClear
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.SystemUpdateAlt
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import com.moriafly.salt.ui.Item
import com.moriafly.salt.ui.ItemArrowType
import com.moriafly.salt.ui.ItemDropdown
import com.moriafly.salt.ui.ItemSlider
import com.moriafly.salt.ui.ItemSwitcher
import com.moriafly.salt.ui.SaltTheme
import com.moriafly.salt.ui.popup.PopupMenuItem
import com.moriafly.salt.ui.screen.ScreenCard
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.KsuIsValid
import me.weishu.kernelsu.ui.component.dialog.rememberConfirmDialog
import me.weishu.kernelsu.ui.component.salt.SaltLargeTitleScreen
import me.weishu.kernelsu.ui.component.salt.saltContentPadding
import me.weishu.kernelsu.ui.component.salt.scrollOffsetFromTop
import me.weishu.kernelsu.ui.component.uninstalldialog.UninstallDialog
import kotlin.math.roundToInt

data class SettingsAppearanceActions(
    val onSetEnableBlur: (Boolean) -> Unit,
    val onSetEnableFloatingBottomBar: (Boolean) -> Unit,
    val onSetEnableNavigationBadge: (Boolean) -> Unit,
    val onSetEnableSwipeDismiss: (Boolean) -> Unit,
    val onSetPageScale: (Float) -> Unit,
    val onSetModuleDescriptionMaxLines: (Int) -> Unit,
)

@Composable
fun SettingPagerSalt(
    uiState: SettingsUiState,
    actions: SettingsScreenActions,
    bottomInnerPadding: Dp,
    appearanceActions: SettingsAppearanceActions,
) {
    var showUninstallDialog by rememberSaveable { mutableStateOf(false) }
    var showSendLog by rememberSaveable { mutableStateOf(false) }
    var pendingSuCompatMode by remember { mutableIntStateOf(-1) }
    val suCompatConfirmDialog = rememberConfirmDialog(
        onConfirm = {
            val mode = pendingSuCompatMode
            pendingSuCompatMode = -1
            if (mode >= 0) actions.onSetSuCompatMode(mode)
        },
        onDismiss = { pendingSuCompatMode = -1 },
    )
    val suCompatTitle = stringResource(R.string.settings_sucompat)
    val listState = rememberLazyListState()

    SaltLargeTitleScreen(
        actionButton = null,
        title = stringResource(R.string.settings),
        modifier = Modifier
            .fillMaxSize()
            .background(SaltTheme.colors.background),
        contentPadding = saltContentPadding(bottomExtra = bottomInnerPadding),
        scrollOffsetFromTop = { listState.scrollOffsetFromTop() },
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = innerPadding,
        ) {
            item {
                ScreenCard {
                    ItemSwitcher(
                        state = uiState.checkUpdate,
                        onChange = actions.onSetCheckUpdate,
                        text = stringResource(R.string.settings_check_update),
                        sub = stringResource(R.string.settings_check_update_summary),
                        iconPainter = rememberVectorPainter(Icons.Filled.SystemUpdate),
                    )
                    KsuIsValid {
                        ItemSwitcher(
                            state = uiState.checkModuleUpdate,
                            onChange = actions.onSetCheckModuleUpdate,
                            text = stringResource(R.string.settings_module_check_update),
                            sub = stringResource(R.string.settings_check_update_summary),
                            iconPainter = rememberVectorPainter(Icons.Filled.SystemUpdateAlt),
                        )
                    }
                }
            }

            item {
                ScreenCard(header = stringResource(R.string.settings_theme_group_interface)) {
                    Item(
                        onClick = actions.onOpenTheme,
                        text = stringResource(R.string.settings_theme),
                        sub = stringResource(R.string.settings_theme_summary),
                        iconPainter = rememberVectorPainter(Icons.Filled.Palette),
                    )
                    ItemSwitcher(
                        state = uiState.enableBlur,
                        onChange = appearanceActions.onSetEnableBlur,
                        text = stringResource(R.string.settings_enable_blur),
                        sub = stringResource(R.string.settings_enable_blur_summary),
                        iconPainter = rememberVectorPainter(Icons.Rounded.AspectRatio),
                    )
                    ItemSwitcher(
                        state = uiState.enableFloatingBottomBar,
                        onChange = appearanceActions.onSetEnableFloatingBottomBar,
                        text = stringResource(R.string.settings_floating_bottom_bar),
                        iconPainter = rememberVectorPainter(Icons.Rounded.ViewCarousel),
                    )
                    ItemSwitcher(
                        state = uiState.enableNavigationBadge,
                        onChange = appearanceActions.onSetEnableNavigationBadge,
                        text = stringResource(R.string.settings_navigation_badge),
                        sub = stringResource(R.string.settings_navigation_badge_summary),
                        iconPainter = rememberVectorPainter(Icons.Rounded.Pin),
                    )
                    ItemSwitcher(
                        state = uiState.enableSwipeDismiss,
                        onChange = appearanceActions.onSetEnableSwipeDismiss,
                        text = stringResource(R.string.settings_enable_swipe_dismiss),
                        sub = stringResource(R.string.settings_enable_swipe_dismiss_summary),
                        iconPainter = rememberVectorPainter(Icons.Rounded.Swipe),
                    )
                    var pageScale by remember(uiState.pageScale) { mutableFloatStateOf(uiState.pageScale) }
                    ItemSlider(
                        value = pageScale,
                        onValueChange = { pageScale = it },
                        text = stringResource(R.string.settings_page_scale),
                        sub = "${(pageScale * 100).roundToInt()}%",
                        valueRange = 0.8f..1.1f,
                        iconPainter = rememberVectorPainter(Icons.Rounded.AspectRatio),
                        onValueChangeFinished = { appearanceActions.onSetPageScale(pageScale) },
                    )
                    var maxLines by remember(uiState.moduleDescriptionMaxLines) {
                        mutableFloatStateOf(uiState.moduleDescriptionMaxLines.toFloat())
                    }
                    ItemSlider(
                        value = maxLines,
                        onValueChange = { maxLines = it },
                        text = stringResource(R.string.settings_module_description_max_lines),
                        sub = "${maxLines.roundToInt()} " + stringResource(R.string.unit_lines),
                        valueRange = 1f..5f,
                        steps = 3,
                        iconPainter = rememberVectorPainter(Icons.Filled.Description),
                        onValueChangeFinished = {
                            appearanceActions.onSetModuleDescriptionMaxLines(maxLines.roundToInt())
                        },
                    )
                }
            }

            item {
                KsuIsValid {
                    ScreenCard {
                        Item(
                            onClick = actions.onOpenProfileTemplate,
                            text = stringResource(R.string.settings_profile_template),
                            sub = stringResource(R.string.settings_profile_template_summary),
                            iconPainter = rememberVectorPainter(Icons.Filled.Description),
                        )
                    }
                }
            }

            item {
                KsuIsValid {
                    val suCompatModeItems = listOf(
                        stringResource(R.string.settings_mode_enable_by_default),
                        stringResource(R.string.settings_mode_disable_until_reboot),
                        stringResource(R.string.settings_mode_disable_always),
                    )
                    val suSummary = when (uiState.suCompatStatus) {
                        "unsupported" -> stringResource(R.string.feature_status_unsupported_summary)
                        "managed" -> stringResource(R.string.feature_status_managed_summary)
                        "forced" -> stringResource(R.string.feature_status_forced_summary)
                        else -> stringResource(R.string.settings_sucompat_summary)
                    }
                    val umountSummary = when (uiState.kernelUmountStatus) {
                        "unsupported" -> stringResource(R.string.feature_status_unsupported_summary)
                        "managed" -> stringResource(R.string.feature_status_managed_summary)
                        "forced" -> stringResource(R.string.feature_status_forced_summary)
                        else -> stringResource(R.string.settings_kernel_umount_summary)
                    }
                    val selinuxHideSummary = when (uiState.selinuxHideStatus) {
                        "unsupported" -> stringResource(R.string.feature_status_unsupported_summary)
                        "managed" -> stringResource(R.string.feature_status_managed_summary)
                        "forced" -> stringResource(R.string.feature_status_forced_summary)
                        else -> stringResource(R.string.settings_selinux_hide_summary)
                    }
                    val sulogSummary = when (uiState.sulogStatus) {
                        "unsupported" -> stringResource(R.string.feature_status_unsupported_summary)
                        "managed" -> stringResource(R.string.feature_status_managed_summary)
                        "forced" -> stringResource(R.string.feature_status_forced_summary)
                        else -> stringResource(R.string.settings_sulog_summary)
                    }
                    val adbRootSummary = when (uiState.adbRootStatus) {
                        "unsupported" -> stringResource(R.string.feature_status_unsupported_summary)
                        "managed" -> stringResource(R.string.feature_status_managed_summary)
                        "forced" -> stringResource(R.string.feature_status_forced_summary)
                        else -> stringResource(R.string.settings_adb_root_summary)
                    }
                    val shellSuAdbOnlySummary = when (uiState.shellSuAdbOnlyStatus) {
                        "unsupported" -> stringResource(R.string.feature_status_unsupported_summary)
                        "managed" -> stringResource(R.string.feature_status_managed_summary)
                        "forced" -> stringResource(R.string.feature_status_forced_summary)
                        else -> stringResource(R.string.settings_shell_su_adb_only_summary)
                    }

                    ScreenCard {
                        ItemDropdown(
                            text = suCompatTitle,
                            value = suCompatModeItems.getOrElse(uiState.suCompatMode) { suCompatModeItems.first() },
                            sub = suSummary,
                            enabled = uiState.suCompatStatus == "supported",
                            iconPainter = rememberVectorPainter(Icons.Filled.AdminPanelSettings),
                        ) {
                            suCompatModeItems.forEachIndexed { index, label ->
                                PopupMenuItem(
                                    onClick = {
                                        state.dismiss()
                                        if (index != uiState.suCompatMode) {
                                            pendingSuCompatMode = index
                                            suCompatConfirmDialog.showConfirm(
                                                title = suCompatTitle,
                                                content = label,
                                            )
                                        }
                                    },
                                    selected = index == uiState.suCompatMode,
                                    text = label,
                                )
                            }
                        }
                        ItemSwitcher(
                            state = uiState.isKernelUmountEnabled,
                            onChange = actions.onSetKernelUmountEnabled,
                            text = stringResource(R.string.settings_kernel_umount),
                            sub = umountSummary,
                            enabled = uiState.kernelUmountStatus == "supported",
                            iconPainter = rememberVectorPainter(Icons.Filled.LayersClear),
                        )
                        ItemSwitcher(
                            state = uiState.isSelinuxHideEnabled,
                            onChange = actions.onSetSelinuxHideEnabled,
                            text = stringResource(R.string.settings_selinux_hide),
                            sub = selinuxHideSummary,
                            enabled = uiState.selinuxHideStatus == "supported",
                            iconPainter = rememberVectorPainter(Icons.Filled.Security),
                        )
                        ItemSwitcher(
                            state = uiState.isSulogEnabled,
                            onChange = actions.onSetSulogEnabled,
                            text = stringResource(R.string.settings_sulog),
                            sub = sulogSummary,
                            enabled = uiState.sulogStatus == "supported",
                            iconPainter = rememberVectorPainter(Icons.AutoMirrored.Filled.Article),
                        )
                        ItemSwitcher(
                            state = uiState.isAdbRootEnabled,
                            onChange = actions.onSetAdbRootEnabled,
                            text = stringResource(R.string.settings_adb_root),
                            sub = adbRootSummary,
                            enabled = uiState.adbRootStatus == "supported",
                            iconPainter = rememberVectorPainter(Icons.Filled.Adb),
                        )
                        ItemSwitcher(
                            state = uiState.isShellSuAdbOnlyEnabled,
                            onChange = actions.onSetShellSuAdbOnlyEnabled,
                            text = stringResource(R.string.settings_shell_su_adb_only),
                            sub = shellSuAdbOnlySummary,
                            enabled = uiState.shellSuAdbOnlyStatus == "supported",
                            iconPainter = rememberVectorPainter(Icons.Filled.VerifiedUser),
                        )
                        ItemSwitcher(
                            state = uiState.isLateLoadMode || uiState.useSoftReboot,
                            onChange = actions.onSetUseSoftReboot,
                            text = stringResource(R.string.settings_soft_reboot),
                            sub = stringResource(R.string.settings_soft_reboot_summary),
                            enabled = !uiState.isLateLoadMode,
                            iconPainter = rememberVectorPainter(Icons.Filled.RestartAlt),
                        )
                    }
                }
            }

            item {
                KsuIsValid {
                    ScreenCard {
                        ItemSwitcher(
                            state = uiState.isDefaultUmountModules,
                            onChange = actions.onSetDefaultUmountModules,
                            text = stringResource(R.string.settings_umount_modules_default),
                            sub = stringResource(R.string.settings_umount_modules_default_summary),
                            iconPainter = rememberVectorPainter(Icons.AutoMirrored.Filled.Rule),
                        )
                        ItemSwitcher(
                            state = uiState.enableWebDebugging,
                            onChange = actions.onSetEnableWebDebugging,
                            text = stringResource(R.string.enable_web_debugging),
                            sub = stringResource(R.string.enable_web_debugging_summary),
                            iconPainter = rememberVectorPainter(Icons.Filled.DeveloperMode),
                        )
                        ItemSwitcher(
                            state = uiState.autoJailbreak,
                            onChange = actions.onSetAutoJailbreak,
                            text = stringResource(R.string.settings_auto_jailbreak),
                            sub = stringResource(R.string.settings_auto_jailbreak_summary),
                            enabled = uiState.isLateLoadMode,
                            iconPainter = rememberVectorPainter(Icons.Filled.FlashOn),
                        )
                    }
                }
            }

            if (uiState.isLkmMode) {
                item {
                    ScreenCard {
                        Item(
                            onClick = { showUninstallDialog = true },
                            enabled = !uiState.isLateLoadMode,
                            text = stringResource(R.string.settings_uninstall),
                            textColor = SaltTheme.colors.error,
                            iconPainter = rememberVectorPainter(Icons.Filled.Delete),
                            arrowType = ItemArrowType.None,
                        )
                    }
                }
            }

            item {
                ScreenCard {
                    Item(
                        onClick = { showSendLog = true },
                        text = stringResource(R.string.send_log),
                        iconPainter = rememberVectorPainter(Icons.Filled.BugReport),
                    )
                    Item(
                        onClick = actions.onOpenAbout,
                        text = stringResource(R.string.about),
                        iconPainter = rememberVectorPainter(Icons.Filled.Info),
                    )
                }
            }
        }

        UninstallDialog(
            show = showUninstallDialog,
            onDismissRequest = { showUninstallDialog = false },
        )
        SettingsSendLogSheet(
            visible = showSendLog,
            onDismissRequest = { showSendLog = false },
        )
    }
}
