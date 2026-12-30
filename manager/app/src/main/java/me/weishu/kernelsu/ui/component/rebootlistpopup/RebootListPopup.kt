package me.weishu.kernelsu.ui.component.rebootlistpopup

import android.content.Context
import android.os.PowerManager
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.moriafly.salt.ui.Icon
import com.moriafly.salt.ui.SaltTheme
import com.moriafly.salt.ui.Text
import com.moriafly.salt.ui.popup.PopupActionMenu
import com.moriafly.salt.ui.popup.PopupMenuAnchor
import com.moriafly.salt.ui.popup.popupMenuAnchor
import com.moriafly.salt.ui.popup.rememberPopupMenuAnchor
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.KsuIsValid
import me.weishu.kernelsu.ui.component.dialog.rememberConfirmDialog
import me.weishu.kernelsu.ui.util.reboot

data class RebootListOption(
    @param:StringRes val labelRes: Int,
    val reason: String,
)

@Composable
fun getRebootListOption(): List<RebootListOption> {
    val pm = LocalContext.current.getSystemService(Context.POWER_SERVICE) as PowerManager?

    @Suppress("DEPRECATION")
    val isRebootingUserspaceSupported = pm?.isRebootingUserspaceSupported == true

    return buildList {
        add(RebootListOption(R.string.reboot, ""))
        if (isRebootingUserspaceSupported) {
            add(RebootListOption(R.string.reboot_userspace, "userspace"))
        }
        add(RebootListOption(R.string.reboot_soft, "soft_reboot"))
        add(RebootListOption(R.string.reboot_recovery, "recovery"))
        add(RebootListOption(R.string.reboot_bootloader, "bootloader"))
        add(RebootListOption(R.string.reboot_download, "download"))
        add(RebootListOption(R.string.reboot_edl, "edl"))
    }
}

/** Reboots on selection, but confirms first in jailbreak mode where a plain reboot drops root. */
@Composable
fun rememberRebootAction(): (String) -> Unit {
    val title = stringResource(R.string.reboot)
    val message = stringResource(R.string.jailbreak_reboot_warning)
    val confirmDialog = rememberConfirmDialog(onConfirm = { reboot() })

    return remember(title, message, confirmDialog) {
        { reason ->
            if (Natives.isLateLoadMode && reason.isEmpty()) {
                confirmDialog.showConfirm(title = title, content = message)
            } else {
                reboot(reason)
            }
        }
    }
}

/**
 * Anchor shared by [RebootMenuButton] and [RebootMenu].
 *
 * The button and the menu must be composed in different places: a menu composed inside the title
 * bar row adds a zero sized layout node to that row and shifts the buttons while it is open.
 */
@Composable
fun rememberRebootMenuAnchor(): PopupMenuAnchor = rememberPopupMenuAnchor()

/** Title bar trigger of the reboot menu. Compose it inside the title bar tool buttons. */
@Composable
fun RebootMenuButton(
    anchor: PopupMenuAnchor,
    onOpen: () -> Unit,
) {
    KsuIsValid {
        Box(
            modifier = Modifier
                .size(40.dp)
                .popupMenuAnchor(anchor)
                .clickable { anchor.open(onOpen) },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.PowerSettingsNew,
                contentDescription = stringResource(id = R.string.reboot),
                tint = SaltTheme.colors.text,
            )
        }
    }
}

/** Reboot menu panel. Compose it outside of the title bar, e.g. in the screen overlay. */
@Composable
fun RebootMenu(
    anchor: PopupMenuAnchor,
    expanded: Boolean,
    onDismissRequest: () -> Unit,
) {
    KsuIsValid {
        val options = getRebootListOption()
        val onReboot = rememberRebootAction()

        PopupActionMenu(
            expanded = expanded,
            onDismissRequest = onDismissRequest,
            anchor = anchor,
            items = {
                options.forEach { option ->
                    item(
                        text = { Text(stringResource(option.labelRes)) },
                        onClick = {
                            onDismissRequest()
                            onReboot(option.reason)
                        },
                    )
                }
            },
        )
    }
}
