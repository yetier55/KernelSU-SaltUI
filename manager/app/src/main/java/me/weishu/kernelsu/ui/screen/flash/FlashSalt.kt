@file:OptIn(com.moriafly.salt.ui.UnstableSaltUiApi::class)

package me.weishu.kernelsu.ui.screen.flash

import androidx.compose.foundation.background
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.key
import androidx.compose.ui.platform.LocalLayoutDirection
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

@Composable
internal fun FlashScreenSalt(
    state: FlashUiState,
    actions: FlashScreenActions,
) {
    val scrollState = rememberScrollState()
    val layoutDirection = LocalLayoutDirection.current
    val blockVolumeKeys: (KeyEvent) -> Boolean = {
        it.key == Key.VolumeDown || it.key == Key.VolumeUp
    }

    if (state.showJailbreakWarning) {
        JailbreakFlashWarningDialog(
            onConfirm = actions.onConfirmJailbreakWarning,
            onDismiss = actions.onDismissJailbreakWarning,
        )
    }

    val statusTitle = stringResource(
        when (state.flashingStatus) {
            FlashingStatus.FLASHING -> R.string.flashing
            FlashingStatus.SUCCESS -> R.string.flash_success
            FlashingStatus.FAILED -> R.string.flash_failed
        }
    )

    BasicScreen(
        onBack = actions.onBack,
        title = statusTitle,
        modifier = Modifier
            .fillMaxSize()
            .background(SaltTheme.colors.background),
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
        overlay = { _ ->
            if (state.flashingStatus == FlashingStatus.SUCCESS) {
                val isRebootAction = state.showRebootAction
                val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                val captionBottom = WindowInsets.captionBar.asPaddingValues().calculateBottomPadding()
                val rebootLabel = stringResource(if (isRebootAction) state.rebootLabelRes else R.string.close)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(
                            end = 20.dp,
                            bottom = navBottom + captionBottom + 20.dp,
                        )
                        .animateContentSize(),
                    contentAlignment = Alignment.BottomEnd,
                ) {
                    if (state.actionInProgress) {
                        Button(
                            onClick = {},
                            leadingIcon = {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.5.dp,
                                    color = SaltTheme.colors.onHighlight,
                                )
                            },
                            appearance = ButtonAppearance.Filled,
                        )
                    } else {
                        Button(
                            onClick = {
                                if (isRebootAction) actions.onReboot() else actions.onClose()
                            },
                            text = rebootLabel,
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isRebootAction) Icons.Filled.Refresh else Icons.Filled.Close,
                                    contentDescription = null,
                                )
                            },
                            appearance = ButtonAppearance.Filled,
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        KeyEventBlocker(blockVolumeKeys)

        val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val captionBottom = WindowInsets.captionBar.asPaddingValues().calculateBottomPadding()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = innerPadding.calculateStartPadding(layoutDirection),
                    end = innerPadding.calculateEndPadding(layoutDirection),
                )
                .verticalScroll(scrollState),
        ) {
            LaunchedEffect(state.text) {
                scrollState.animateScrollTo(scrollState.maxValue)
            }
            Spacer(Modifier.height(innerPadding.calculateTopPadding()))
            Text(
                modifier = Modifier.padding(8.dp),
                text = state.text,
                color = SaltTheme.colors.text,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
            )
            Spacer(
                Modifier.height(16.dp + 54.dp + navBottom + captionBottom),
            )
        }
    }
}
