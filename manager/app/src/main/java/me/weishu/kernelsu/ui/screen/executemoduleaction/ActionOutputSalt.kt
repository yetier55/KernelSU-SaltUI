@file:OptIn(com.moriafly.salt.ui.UnstableSaltUiApi::class)

package me.weishu.kernelsu.ui.screen.executemoduleaction

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moriafly.salt.ui.Button
import com.moriafly.salt.ui.ButtonAppearance
import com.moriafly.salt.ui.Icon
import com.moriafly.salt.ui.SaltTheme
import com.moriafly.salt.ui.Text
import com.moriafly.salt.ui.screen.BasicScreen
import com.moriafly.salt.ui.screen.TitleBarButton
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.KeyEventBlocker
import me.weishu.kernelsu.ui.util.ShellHighlightColors
import me.weishu.kernelsu.ui.util.rememberShellHighlight

/**
 * Shared Salt output screen for module actions and one-shot script runs.
 */
@Composable
fun ActionOutputSalt(
    state: ExecuteModuleActionUiState,
    actions: ExecuteModuleActionScreenActions,
) {
    val context = LocalContext.current
    val logBackground = SaltTheme.colors.subBackground
    val highlightColors = remember(logBackground) { ShellHighlightColors.forBackground(logBackground) }
    val lines = remember(state.text) { state.text.split('\n') }
    val listState = rememberLazyListState()

    LaunchedEffect(state.text) {
        if (lines.isNotEmpty()) {
            listState.scrollToItem(lines.lastIndex)
        }
    }

    BackHandler(enabled = !state.isComplete) { }

    BasicScreen(
        onBack = actions.onBack,
        title = state.title ?: stringResource(R.string.action),
        toolButtons = {
            TitleBarButton(onClick = actions.onSaveLog) {
                Icon(
                    imageVector = Icons.Filled.Save,
                    contentDescription = stringResource(R.string.save_log),
                    tint = SaltTheme.colors.text,
                    modifier = Modifier.size(22.dp),
                )
            }
        },
        modifier = Modifier
            .fillMaxSize()
            .background(SaltTheme.colors.background),
    ) { contentPadding ->
        KeyEventBlocker {
            it.key == Key.VolumeDown || it.key == Key.VolumeUp
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(SaltTheme.shapes.medium)
                    .background(logBackground)
                    .padding(12.dp),
            ) {
                SelectionContainer {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(count = lines.size, key = { it }) { index ->
                            val line = lines[index]
                            val highlighted = rememberShellHighlight(line, highlightColors)
                            Text(
                                text = highlighted,
                                color = SaltTheme.colors.text,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                            )
                        }
                        if (!state.isComplete) {
                            item(key = "running_indicator") {
                                Box(modifier = Modifier.padding(top = 8.dp)) {
                                    CircularProgressIndicator(
                                        color = SaltTheme.colors.highlight,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            state.resultNotice?.let { notice ->
                ActionResultNoticeSalt(notice)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = actions.onSaveLog,
                    text = stringResource(R.string.save_log),
                    appearance = ButtonAppearance.Subtle,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("KernelSU action log", state.text))
                        Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                    },
                    text = "Copy",
                    appearance = ButtonAppearance.Plain,
                    modifier = Modifier.weight(1f),
                )
                if (state.isComplete) {
                    Button(
                        onClick = actions.onClose,
                        text = stringResource(R.string.close),
                        appearance = ButtonAppearance.Filled,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionResultNoticeSalt(notice: ActionResultNotice) {
    val color: Color = when (notice.kind) {
        ActionResultKind.SUCCESS -> SaltTheme.colors.success
        ActionResultKind.NOT_APPLICABLE -> SaltTheme.colors.warning
        ActionResultKind.FAILURE -> SaltTheme.colors.error
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(SaltTheme.shapes.medium)
            .background(color.copy(alpha = 0.12f))
            .padding(16.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = notice.text,
            color = color,
            fontSize = 14.sp,
        )
    }
}
