@file:OptIn(com.moriafly.salt.ui.UnstableSaltUiApi::class)

package me.weishu.kernelsu.ui.component.salt

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.moriafly.salt.ui.SaltTheme
import com.moriafly.salt.ui.Text
import com.moriafly.salt.ui.screen.BasicScreen
import com.moriafly.salt.ui.screen.BasicScreenDefaults

/**
 * Height of the Salt [BasicScreen] title bar. Mirrors the internal value of the library.
 */
private val SaltTitleBarHeight = 56.dp

private const val LargeTitleFontSize = 26f
private const val SmallTitleFontSize = 17f

/**
 * Pixel distance scrolled from the very top of a [LazyListState]. Anything past the first item
 * is reported as far away from the top so the large title only expands near the top.
 */
fun LazyListState.scrollOffsetFromTop(): Int =
    if (firstVisibleItemIndex == 0) firstVisibleItemScrollOffset else Int.MAX_VALUE

/**
 * [BasicScreen] wrapper that draws a collapsible large title.
 *
 * A single [Text] interpolates its position and scale continuously between the large title slot
 * below the title bar and the title bar centre. [scrollOffsetFromTop] supplies the real distance
 * from the top of the content in pixels, so the title never expands mid-list.
 *
 * The title bar backdrop is extended by [largeTitleHeight] so the blur also covers the large
 * title area, and the content padding already accounts for that extra height.
 *
 * @param title Page title.
 * @param modifier Modifier applied to the screen.
 * @param actionButton Optional leading action of the title bar.
 * @param toolButtons Optional trailing actions of the title bar. Keep popup menus out of this
 * lambda and place them in [overlay]: a menu composed here adds a zero sized layout node to the
 * title bar row and shifts the buttons sideways while it is open.
 * @param contentPadding Outer padding, usually [saltContentPadding].
 * @param overlay Content drawn above the screen, e.g. anchored popup menus.
 * @param largeTitleHeight Extra height reserved for the large title.
 * @param scrollOffsetFromTop Distance from the top of the content in pixels.
 * @param content Screen body, receiving the inner padding.
 */
@Composable
fun SaltLargeTitleScreen(
    title: String,
    modifier: Modifier = Modifier,
    actionButton: (@Composable () -> Unit)? = null,
    toolButtons: (@Composable () -> Unit)? = null,
    contentPadding: PaddingValues = BasicScreenDefaults.ContentPadding,
    overlay: @Composable BoxScope.(PaddingValues) -> Unit = {},
    largeTitleHeight: Dp = 48.dp,
    scrollOffsetFromTop: () -> Int = { 0 },
    content: @Composable BoxScope.(PaddingValues) -> Unit,
) {
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val maxCollapsePx = with(density) { largeTitleHeight.toPx() }
    val centerTravelPx = with(density) {
        (SaltTitleBarHeight / 2 + largeTitleHeight / 2).toPx()
    }

    BasicScreen(
        actionButton = actionButton,
        title = null,
        toolButtons = toolButtons,
        modifier = modifier,
        contentPadding = contentPadding,
        style = SaltTheme.basicScreenStyle.copy(titleBarBackdropExtraHeight = largeTitleHeight),
        overlay = { innerPadding ->
            val topInset = contentPadding.calculateTopPadding()
            val startPadding = contentPadding.calculateStartPadding(layoutDirection) +
                16.dp + if (actionButton != null) 40.dp else 0.dp

            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(
                        start = startPadding,
                        top = topInset + SaltTitleBarHeight,
                    )
                    .height(largeTitleHeight)
                    .graphicsLayer {
                        val offset = scrollOffsetFromTop()
                        val fraction = if (maxCollapsePx <= 0f) {
                            1f
                        } else {
                            (offset.toFloat() / maxCollapsePx).coerceIn(0f, 1f)
                        }
                        val scale = lerp(
                            1f,
                            SmallTitleFontSize / LargeTitleFontSize,
                            fraction,
                        )
                        scaleX = scale
                        scaleY = scale
                        transformOrigin = TransformOrigin(0f, 0.5f)
                        translationY = -centerTravelPx * fraction
                    },
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = title,
                    fontSize = LargeTitleFontSize.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            overlay(innerPadding)
        },
    ) { innerPadding ->
        content(innerPadding)
    }
}
