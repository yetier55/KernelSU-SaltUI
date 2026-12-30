@file:OptIn(com.moriafly.salt.ui.UnstableSaltUiApi::class)

package me.weishu.kernelsu.ui.screen.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.moriafly.salt.ui.Item
import com.moriafly.salt.ui.ItemArrowType
import com.moriafly.salt.ui.ItemButton
import com.moriafly.salt.ui.ItemDivider
import com.moriafly.salt.ui.ItemInfo
import com.moriafly.salt.ui.ItemInfoType
import com.moriafly.salt.ui.RoundedColumn
import com.moriafly.salt.ui.SaltTheme
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.dialog.rememberConfirmDialog
import me.weishu.kernelsu.ui.component.rebootlistpopup.RebootMenu
import me.weishu.kernelsu.ui.component.rebootlistpopup.RebootMenuButton
import me.weishu.kernelsu.ui.component.rebootlistpopup.rememberRebootMenuAnchor
import me.weishu.kernelsu.ui.component.salt.SaltLargeTitleScreen
import me.weishu.kernelsu.ui.component.salt.SaltScrollColumn
import me.weishu.kernelsu.ui.component.salt.saltContentPadding
import me.weishu.kernelsu.ui.component.statustag.StatusTag

@Composable
fun HomePagerSalt(
    state: HomeUiState,
    actions: HomeActions,
    bottomInnerPadding: Dp,
) {
    val rebootAnchor = rememberRebootMenuAnchor()
    var rebootMenuExpanded by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    SaltLargeTitleScreen(
        actionButton = null,
        title = stringResource(R.string.app_name),
        toolButtons = {
            RebootMenuButton(
                anchor = rebootAnchor,
                onOpen = { rebootMenuExpanded = true },
            )
        },
        modifier = Modifier
            .fillMaxSize()
            .background(SaltTheme.colors.background),
        contentPadding = saltContentPadding(bottomExtra = bottomInnerPadding),
        scrollOffsetFromTop = { scrollState.value },
        overlay = {
            RebootMenu(
                anchor = rebootAnchor,
                expanded = rebootMenuExpanded,
                onDismissRequest = { rebootMenuExpanded = false },
            )
        },
    ) { contentPadding ->
        SaltScrollColumn(contentPadding = contentPadding, scrollState = scrollState) {
            if (state.checkUpdateEnabled) {
                HomeUpdateCard(state = state, actions = actions)
            }
            if (state.showManagerPrBuildWarning) {
                HomeWarningItem(
                    message = stringResource(R.string.home_pr_build_warning),
                    level = ItemInfoType.Warning,
                )
            } else if (state.showKernelPrBuildWarning) {
                HomeWarningItem(
                    message = stringResource(R.string.home_pr_kernel_warning),
                    level = ItemInfoType.Warning,
                )
            }
            if (state.showGkiWarning) {
                HomeWarningItem(
                    message = stringResource(R.string.home_gki_warning),
                    level = ItemInfoType.Warning,
                )
            }
            if (state.requiresNewKernel) {
                HomeWarningItem(
                    message = stringResource(
                        id = if (state.canInstallKernelUpdate) {
                            R.string.require_kernel_version
                        } else {
                            R.string.require_kernel_version_gki
                        }
                    ),
                    level = ItemInfoType.Error,
                    onClick = if (state.canInstallKernelUpdate) actions.onInstallClick else null,
                )
            }
            if (state.requiresNewManager) {
                HomeWarningItem(
                    message = stringResource(R.string.require_manager_version),
                    level = ItemInfoType.Error,
                )
            }
            if (state.showLkmUpdate) {
                HomeWarningItem(
                    message = stringResource(R.string.home_lkm_update_available),
                    level = ItemInfoType.Warning,
                    onClick = actions.onInstallClick,
                )
            }
            if (state.showRootWarning) {
                HomeWarningItem(
                    message = stringResource(R.string.grant_root_failed),
                    level = ItemInfoType.Error,
                )
            }
            HomeStatusCard(state = state, actions = actions)
            HomeInfoCard(systemInfo = state.systemInfo)
            HomeSupportLinks(onOpenUrl = actions.onOpenUrl)
        }
    }
}

@Composable
private fun HomeUpdateCard(
    state: HomeUiState,
    actions: HomeActions,
) {
    val newVersion = state.latestVersionInfo
    val title = stringResource(id = R.string.module_changelog)
    val updateText = stringResource(id = R.string.module_update)
    val updateDialog = rememberConfirmDialog(onConfirm = { actions.onOpenUrl(newVersion.downloadUrl) })

    AnimatedVisibility(
        visible = state.hasUpdate,
        enter = fadeIn() + expandVertically(),
        exit = shrinkVertically() + fadeOut(),
    ) {
        HomeWarningItem(
            message = stringResource(id = R.string.new_version_available, newVersion.versionCode),
            level = ItemInfoType.Warning,
            onClick = {
                if (newVersion.changelog.isEmpty()) {
                    actions.onOpenUrl(newVersion.downloadUrl)
                } else {
                    updateDialog.showConfirm(
                        title = title,
                        content = newVersion.changelog,
                        markdown = true,
                        confirm = updateText,
                    )
                }
            },
        )
    }
}

@Composable
private fun HomeWarningItem(
    message: String,
    level: ItemInfoType,
    onClick: (() -> Unit)? = null,
) {
    ItemInfo(
        text = message,
        infoType = level,
        modifier = Modifier
            .padding(horizontal = SaltTheme.dimens.padding, vertical = 4.dp)
            .clip(SaltTheme.shapes.medium)
            .clickable(enabled = onClick != null) { onClick?.invoke() },
    )
}

@Composable
private fun HomeStatusCard(
    state: HomeUiState,
    actions: HomeActions,
) {
    val ksuActive = state.ksuVersion != null
    val notInstalled = !ksuActive && state.kernelVersion.isGKI()

    val statusIcon = when {
        ksuActive -> Icons.Rounded.CheckCircle
        notInstalled -> Icons.Rounded.Warning
        else -> Icons.Rounded.Block
    }
    val statusColor = when {
        ksuActive -> SaltTheme.colors.success
        notInstalled -> SaltTheme.colors.warning
        else -> SaltTheme.colors.error
    }
    val statusTitle = when {
        ksuActive -> stringResource(R.string.home_working)
        notInstalled -> stringResource(R.string.home_not_installed)
        else -> stringResource(R.string.home_unsupported)
    }
    val statusSummary = when {
        ksuActive -> stringResource(R.string.home_working_version, "${state.ksuVersion}-${state.kernelUAPIVersion}")
        notInstalled -> stringResource(R.string.home_click_to_install)
        else -> stringResource(R.string.home_unsupported_reason)
    }
    val workingMode = if (ksuActive) {
        when (state.lkmMode) {
            null -> ""
            true -> "LKM"
            else -> "GKI"
        }
    } else {
        ""
    }
    val hasSubTags = (ksuActive && (state.isSafeMode || state.isLateLoadMode)) || state.showCustomLkmBadge

    RoundedColumn {
        Item(
            onClick = {
                if (!state.isLateLoadMode) {
                    actions.onInstallClick()
                }
            },
            text = statusTitle,
            sub = statusSummary,
            iconPainter = rememberVectorPainter(statusIcon),
            iconColor = statusColor,
            tag = if (workingMode.isNotEmpty()) workingMode else null,
            arrowType = if (state.isLateLoadMode) ItemArrowType.None else ItemArrowType.Arrow,
            subContent = if (hasSubTags) {
                {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (ksuActive && state.isSafeMode) {
                            StatusTag(
                                label = stringResource(id = R.string.safe_mode),
                                backgroundColor = SaltTheme.colors.warning.copy(alpha = 0.2f),
                                contentColor = SaltTheme.colors.warning,
                            )
                        }
                        if (ksuActive && state.isLateLoadMode) {
                            StatusTag(
                                label = stringResource(id = R.string.jailbreak_mode),
                                backgroundColor = SaltTheme.colors.warning.copy(alpha = 0.2f),
                                contentColor = SaltTheme.colors.warning,
                            )
                        }
                        if (state.showCustomLkmBadge) {
                            StatusTag(
                                label = stringResource(R.string.home_lkm_custom),
                                backgroundColor = SaltTheme.colors.highlight.copy(alpha = 0.2f),
                                contentColor = SaltTheme.colors.highlight,
                            )
                        }
                    }
                }
            } else {
                null
            },
        )
        if (notInstalled && state.isSELinuxPermissive) {
            ItemDivider()
            ItemButton(
                onClick = actions.onJailbreakClick,
                text = stringResource(R.string.home_jailbreak),
                primary = true,
            )
        }
    }
}

@Composable
private fun HomeInfoCard(
    systemInfo: SystemInfo,
) {
    val selinuxDisplay = when (systemInfo.selinuxStatus) {
        "Enforcing" -> stringResource(R.string.selinux_status_enforcing)
        "Permissive" -> stringResource(R.string.selinux_status_permissive)
        "Disabled" -> stringResource(R.string.selinux_status_disabled)
        else -> stringResource(R.string.selinux_status_unknown)
    }
    val seccompDisplay = when (systemInfo.seccompStatus) {
        -1 -> stringResource(R.string.seccomp_status_not_supported)
        0 -> stringResource(R.string.seccomp_status_disabled)
        1 -> stringResource(R.string.seccomp_status_strict)
        2 -> stringResource(R.string.seccomp_status_filter)
        else -> stringResource(R.string.seccomp_status_unknown)
    }

    RoundedColumn {
        HomeInfoItem(
            icon = Icons.Filled.Tag,
            label = stringResource(R.string.home_manager_version),
            content = systemInfo.managerVersion,
        )
        ItemDivider()
        HomeInfoItem(
            icon = Icons.Filled.DeveloperBoard,
            label = stringResource(R.string.home_kernel),
            content = systemInfo.kernelVersion,
        )
        ItemDivider()
        HomeInfoItem(
            icon = Icons.Filled.Smartphone,
            label = stringResource(R.string.home_device_model),
            content = systemInfo.deviceModel,
        )
        ItemDivider()
        HomeInfoItem(
            icon = Icons.Filled.Fingerprint,
            label = stringResource(R.string.home_fingerprint),
            content = systemInfo.fingerprint,
        )
    }
    RoundedColumn {
        HomeInfoItem(
            icon = Icons.Filled.Security,
            label = stringResource(R.string.home_selinux_status),
            content = selinuxDisplay,
        )
        ItemDivider()
        HomeInfoItem(
            icon = Icons.Filled.FilterList,
            label = stringResource(R.string.home_seccomp_status),
            content = seccompDisplay,
        )
    }
}

@Composable
private fun HomeInfoItem(
    icon: ImageVector,
    label: String,
    content: String,
) {
    Item(
        onClick = {},
        text = label,
        sub = content,
        iconPainter = rememberVectorPainter(icon),
        iconColor = SaltTheme.colors.text,
        arrowType = ItemArrowType.None,
    )
}

@Composable
private fun HomeSupportLinks(
    onOpenUrl: (String) -> Unit,
) {
    val learnMoreUrl = stringResource(R.string.home_learn_kernelsu_url)

    RoundedColumn {
        Item(
            onClick = { onOpenUrl("https://patreon.com/weishu") },
            text = stringResource(R.string.home_support_title),
            sub = stringResource(R.string.home_support_content),
            iconPainter = rememberVectorPainter(Icons.Filled.VolunteerActivism),
            iconColor = SaltTheme.colors.highlight,
            arrowType = ItemArrowType.Link,
        )
        ItemDivider()
        Item(
            onClick = { onOpenUrl(learnMoreUrl) },
            text = stringResource(R.string.home_learn_kernelsu),
            sub = stringResource(R.string.home_click_to_learn_kernelsu),
            iconPainter = rememberVectorPainter(Icons.AutoMirrored.Filled.MenuBook),
            iconColor = SaltTheme.colors.highlight,
            arrowType = ItemArrowType.Link,
        )
    }
}
