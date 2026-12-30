@file:OptIn(com.moriafly.salt.ui.UnstableSaltUiApi::class)

package me.weishu.kernelsu.ui.screen.install

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.moriafly.salt.ui.Button
import com.moriafly.salt.ui.Item
import com.moriafly.salt.ui.ItemArrowType
import com.moriafly.salt.ui.ItemButton
import com.moriafly.salt.ui.ItemCheck
import com.moriafly.salt.ui.ItemDivider
import com.moriafly.salt.ui.ItemDropdown
import com.moriafly.salt.ui.ItemSwitcher
import com.moriafly.salt.ui.RoundedColumn
import com.moriafly.salt.ui.SaltTheme
import com.moriafly.salt.ui.popup.PopupMenuItem
import com.moriafly.salt.ui.screen.BasicScreen
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.dialog.rememberConfirmDialog
import me.weishu.kernelsu.ui.util.LkmSelection

@Composable
internal fun InstallScreenSalt(
    uiState: InstallUiState,
    actions: InstallScreenActions,
) {
    BasicScreen(
        onBack = actions.onBack,
        title = stringResource(R.string.install),
        modifier = Modifier
            .fillMaxSize()
            .background(SaltTheme.colors.background),
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = innerPadding,
        ) {
            item {
                InstallMethodCard(uiState, actions)
            }
            if (uiState.canSelectPartition) {
                item {
                    InstallPartitionCard(uiState, actions)
                }
            }
            if (uiState.canForceBackup) {
                item {
                    RoundedColumn {
                        ItemSwitcher(
                            state = uiState.forceBackup,
                            onChange = actions.onSelectForceBackup,
                            text = stringResource(R.string.install_force_backup),
                            sub = stringResource(R.string.install_force_backup_summary),
                        )
                    }
                }
            }
            item {
                RoundedColumn {
                    val selectedLkm = uiState.lkmSelection as? LkmSelection.LkmUri
                    Item(
                        onClick = actions.onUploadLkm,
                        text = stringResource(R.string.install_upload_lkm_file),
                        sub = selectedLkm?.let {
                            stringResource(
                                R.string.selected_lkm,
                                it.uri.lastPathSegment ?: "(file)"
                            )
                        },
                        iconPainter = rememberVectorPainter(Icons.AutoMirrored.Filled.DriveFileMove),
                        arrowType = ItemArrowType.Arrow,
                    )
                    if (selectedLkm != null) {
                        ItemDivider()
                        ItemButton(
                            onClick = actions.onClearLkm,
                            text = "Clear LKM",
                            primary = false,
                            iconPainter = rememberVectorPainter(Icons.Filled.Close),
                        )
                    }
                }
            }
            item {
                RoundedColumn {
                    Item(
                        onClick = actions.onAdvancedOptionsClicked,
                        text = stringResource(R.string.advanced_options),
                        arrowType = ItemArrowType.None,
                        iconPainter = rememberVectorPainter(
                            if (uiState.advancedOptionsShown) Icons.Filled.ExpandLess
                            else Icons.Filled.ExpandMore
                        ),
                    )
                    if (uiState.advancedOptionsShown) {
                        ItemDivider()
                        ItemCheck(
                            state = uiState.allowShell,
                            onChange = actions.onSelectAllowShell,
                            text = stringResource(R.string.allow_shell),
                            sub = stringResource(R.string.allow_shell_summary),
                        )
                        ItemDivider()
                        ItemCheck(
                            state = uiState.enableAdb,
                            onChange = actions.onSelectEnableAdb,
                            text = stringResource(R.string.enable_adb),
                            sub = stringResource(R.string.enable_adb_summary),
                        )
                    }
                }
            }
            item {
                Button(
                    onClick = actions.onNext,
                    text = stringResource(R.string.install_next),
                    enabled = uiState.installMethod != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun InstallMethodCard(
    uiState: InstallUiState,
    actions: InstallScreenActions,
) {
    val confirmDialog = rememberConfirmDialog(
        onConfirm = {
            actions.onSelectMethod(InstallMethod.DirectInstallToInactiveSlot)
        },
        onDismiss = null,
    )
    val dialogTitle = stringResource(android.R.string.dialog_alert_title)
    val dialogContent = stringResource(R.string.install_inactive_slot_warning)

    val onClick: (InstallMethod) -> Unit = { option ->
        when (option) {
            is InstallMethod.SelectFile -> actions.onSelectBootImage()
            is InstallMethod.DownloadFile -> actions.onDownloadFile()
            is InstallMethod.DirectInstall -> actions.onSelectMethod(option)
            is InstallMethod.DirectInstallToInactiveSlot -> {
                confirmDialog.showConfirm(title = dialogTitle, content = dialogContent)
            }
        }
    }

    RoundedColumn {
        uiState.installMethodOptions.forEachIndexed { index, option ->
            if (index > 0) ItemDivider()
            ItemCheck(
                state = option.javaClass == uiState.installMethod?.javaClass,
                onChange = { onClick(option) },
                text = stringResource(option.label),
                sub = option.summary,
            )
        }
    }
}

@Composable
private fun InstallPartitionCard(
    uiState: InstallUiState,
    actions: InstallScreenActions,
) {
    val isDownload = uiState.installMethod is InstallMethod.DownloadFile
    val partitionItems = if (isDownload) {
        uiState.remoteDisplayPartitions
    } else {
        uiState.displayPartitions
    }
    if (partitionItems.isEmpty()) return

    val partitionIndex = if (isDownload) {
        uiState.remotePartitionSelectionIndex
    } else {
        uiState.partitionSelectionIndex
    }.coerceIn(0, partitionItems.lastIndex)

    RoundedColumn {
        ItemDropdown(
            text = if (isDownload) {
                stringResource(R.string.install_select_partition)
            } else {
                "${stringResource(R.string.install_select_partition)} (${uiState.slotSuffix})"
            },
            value = partitionItems.getOrElse(partitionIndex) { "" },
            enabled = uiState.canSelectPartition,
            iconPainter = rememberVectorPainter(Icons.Filled.Edit),
        ) {
            val popupState = state
            partitionItems.forEachIndexed { index, label ->
                PopupMenuItem(
                    onClick = {
                        actions.onSelectPartition(index)
                        popupState.dismiss()
                    },
                    selected = index == partitionIndex,
                    text = label,
                )
            }
        }
    }
}
