package me.weishu.kernelsu.ui.component.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.moriafly.salt.ui.Button
import com.moriafly.salt.ui.ButtonAppearance
import com.moriafly.salt.ui.ButtonIntent
import com.moriafly.salt.ui.SaltTheme
import com.moriafly.salt.ui.Text
import com.moriafly.salt.ui.dialog.BasicDialog
import me.weishu.kernelsu.data.registry.RegistryUrls
import me.weishu.kernelsu.ui.component.markdown.MarkdownContent

@Composable
fun LoadingDialogSalt(
    showDialog: MutableState<Boolean>,
) {
    if (showDialog.value) {
        BasicDialog(
            onDismissRequest = {},
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
            ),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(min = 80.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                CircularProgressIndicator(
                    color = SaltTheme.colors.highlight,
                    modifier = Modifier.size(36.dp),
                )
            }
        }
    }
}

@Composable
fun ConfirmDialogSalt(
    visuals: ConfirmDialogVisuals,
    confirm: () -> Unit,
    dismiss: () -> Unit,
    showDialog: MutableState<Boolean>,
) {
    if (!showDialog.value) return
    val onDismiss = {
        dismiss()
        showDialog.value = false
    }
    BasicDialog(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = visuals.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = SaltTheme.colors.text,
            )
            val content = visuals.content
            if (!content.isNullOrEmpty()) {
                Spacer(Modifier.height(12.dp))
                Box(modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp)) {
                    when {
                        visuals.isRestricted || visuals.isHtml -> MarkdownContent(
                            content = content,
                            isMarkdown = !visuals.isHtml,
                            restrictedBaseUrl = RegistryUrls.DEFAULT_BASE_URL,
                        )
                        visuals.isMarkdown -> MarkdownContent(content = content, isMarkdown = true)
                        else -> Column(
                            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                        ) {
                            Text(
                                text = content,
                                color = SaltTheme.colors.subText,
                                fontSize = 15.sp,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                Button(
                    onClick = onDismiss,
                    text = visuals.dismiss ?: stringResource(android.R.string.cancel),
                    appearance = ButtonAppearance.Plain,
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        confirm()
                        showDialog.value = false
                    },
                    text = visuals.confirm ?: stringResource(android.R.string.ok),
                    appearance = ButtonAppearance.Filled,
                    intent = ButtonIntent.Normal,
                )
            }
        }
    }
}
