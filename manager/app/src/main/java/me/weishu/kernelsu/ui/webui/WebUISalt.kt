package me.weishu.kernelsu.ui.webui

import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.moriafly.salt.ui.UnstableSaltUiApi
import com.moriafly.salt.ui.dialog.InputDialog
import com.moriafly.salt.ui.dialog.YesDialog
import com.moriafly.salt.ui.dialog.YesNoDialog
import me.weishu.kernelsu.R

@OptIn(UnstableSaltUiApi::class)
@Composable
fun HandleWebUIEvent(
    webUIState: WebUIState,
    fileLauncher: ActivityResultLauncher<Intent>
) {
    val dialogTitle = webUIState.moduleName.ifEmpty { stringResource(R.string.app_name) }

    when (val event = webUIState.uiEvent) {
        is WebUIEvent.ShowAlert -> {
            val showDialog = remember(event) { mutableStateOf(true) }
            if (showDialog.value) {
                YesDialog(
                    onDismissRequest = {
                        webUIState.onAlertResult()
                        showDialog.value = false
                    },
                    title = dialogTitle,
                    content = event.message,
                    confirmText = stringResource(R.string.confirm)
                )
            }
        }

        is WebUIEvent.ShowConfirm -> {
            val showDialog = remember(event) { mutableStateOf(true) }
            if (showDialog.value) {
                YesNoDialog(
                    onDismissRequest = {
                        webUIState.onConfirmResult(false)
                        showDialog.value = false
                    },
                    onConfirm = {
                        webUIState.onConfirmResult(true)
                        showDialog.value = false
                    },
                    title = dialogTitle,
                    content = event.message,
                    cancelText = stringResource(android.R.string.cancel),
                    confirmText = stringResource(R.string.confirm)
                )
            }
        }

        is WebUIEvent.ShowPrompt -> {
            val showDialog = remember(event) { mutableStateOf(true) }
            val text = remember(event) { mutableStateOf(event.defaultValue) }
            if (showDialog.value) {
                InputDialog(
                    onDismissRequest = {
                        webUIState.onPromptResult(null)
                        showDialog.value = false
                    },
                    onConfirm = {
                        webUIState.onPromptResult(text.value)
                        showDialog.value = false
                    },
                    onChange = { text.value = it },
                    title = event.message,
                    text = text.value,
                    cancelText = stringResource(android.R.string.cancel),
                    confirmText = stringResource(R.string.confirm)
                )
            }
        }

        is WebUIEvent.ShowFileChooser -> {
            LaunchedEffect(event) {
                try {
                    fileLauncher.launch(event.intent)
                } catch (_: Exception) {
                    webUIState.onFileChooserResult(null)
                }
            }
        }

        else -> {}
    }
}
