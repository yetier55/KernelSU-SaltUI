@file:OptIn(com.moriafly.salt.ui.UnstableSaltUiApi::class)

package me.weishu.kernelsu.ui.component.salt

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.moriafly.salt.ui.Icon
import com.moriafly.salt.ui.SaltTheme
import com.moriafly.salt.ui.Text
import com.moriafly.salt.ui.screen.TitleBarButton
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.SearchStatus
import me.weishu.kernelsu.ui.component.rememberControlledTextFieldState

private val SearchFieldHeight = 48.dp
private val SearchBarAreaHeight = 60.dp

/**
 * Full-screen search overlay inspired by ItosEO/KernelSU's SearchPager.
 *
 * Search lives in its own layer with its own [LazyListState] instead of replacing items in the
 * main list. Opening it never moves the main list and closing it returns to the exact scroll
 * position the user was reading. The search query is cleared only after the exit animation ends.
 *
 * @param searchStatus Current search state; the overlay is expanded while [SearchStatus.shouldExpand].
 * @param onSearchStatusChange Callback for query and expand/collapse changes.
 * @param contentPadding Page content padding (safe top inset plus bottom bar clearance).
 * @param modifier Modifier applied to the overlay container.
 * @param defaultContent Shown when the query is empty (e.g. recently installed apps).
 * @param resultContent Shown while the query is non-empty. Receives the search list state and
 * a content padding that clears the search bar, bottom bar and IME.
 */
@Composable
fun SaltSearchOverlay(
    searchStatus: SearchStatus,
    onSearchStatusChange: (SearchStatus) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    defaultContent: @Composable (LazyListState, PaddingValues) -> Unit = { _, _ -> },
    resultContent: @Composable (LazyListState, PaddingValues) -> Unit,
) {
    val expanded = searchStatus.shouldExpand()
    val transition = updateTransition(targetState = expanded, label = "saltSearchOverlay")
    val progress by transition.animateFloat(
        transitionSpec = { tween(durationMillis = 280, easing = FastOutSlowInEasing) },
        label = "saltSearchProgress",
    ) { if (it) 1f else 0f }

    val keyboard = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    val searchListState = rememberLazyListState()
    val exitFinished = !expanded && progress <= 0f

    val latestStatus by rememberUpdatedState(searchStatus)
    val latestOnStatusChange by rememberUpdatedState(onSearchStatusChange)

    LaunchedEffect(expanded) {
        if (expanded) {
            withFrameNanos { }
            focusRequester.requestFocus()
        } else {
            keyboard?.hide()
            searchListState.requestScrollToItem(0)
        }
    }

    LaunchedEffect(exitFinished) {
        if (exitFinished) {
            val status = latestStatus
            if (status.searchText.isNotEmpty() || status.resultStatus != SearchStatus.ResultStatus.DEFAULT) {
                latestOnStatusChange(
                    status.copy(
                        searchText = "",
                        current = SearchStatus.Status.COLLAPSED,
                        resultStatus = SearchStatus.ResultStatus.DEFAULT,
                    )
                )
            }
        }
    }

    if (exitFinished) return

    val dismiss: () -> Unit = {
        keyboard?.hide()
        onSearchStatusChange(searchStatus.copy(current = SearchStatus.Status.COLLAPSED))
    }
    val onQueryChange: (String) -> Unit = { text ->
        searchListState.requestScrollToItem(0)
        onSearchStatusChange(searchStatus.copy(searchText = text))
    }

    NavigationBackHandler(
        state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
        isBackEnabled = expanded,
        onBackCompleted = dismiss,
    )

    val density = LocalDensity.current
    val topInset = contentPadding.calculateTopPadding()
    val bottomInset = contentPadding.calculateBottomPadding() +
        WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    val slideDistancePx = with(density) { 24.dp.toPx() }
    val fadeBg = SaltTheme.colors.background
    val searchContentPadding = PaddingValues(top = topInset + SearchBarAreaHeight + 4.dp, bottom = bottomInset)

    Box(
        modifier = modifier
            .fillMaxSize()
            .zIndex(10f)
            // Consume taps while fading so touches never reach the underlying main list.
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { if (expanded) keyboard?.hide() },
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = progress }
                .background(fadeBg),
        ) {
            if (searchStatus.searchText.isEmpty()) {
                defaultContent(searchListState, searchContentPadding)
            } else {
                resultContent(searchListState, searchContentPadding)
            }

            // Solid band behind the input row plus a soft bottom gradient for scrolling items.
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .height(topInset + SearchBarAreaHeight - 6.dp)
                    .background(fadeBg),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(top = topInset + SearchBarAreaHeight - 6.dp)
                    .height(22.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(fadeBg, fadeBg.copy(alpha = 0.85f), Color.Transparent),
                        )
                    ),
            )

            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(top = topInset, start = 16.dp, end = 16.dp)
                    .height(SearchBarAreaHeight)
                    .graphicsLayer {
                        translationY = -slideDistancePx * (1f - progress)
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val field = rememberControlledTextFieldState(
                    value = searchStatus.searchText,
                    onValueChange = onQueryChange,
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(SearchFieldHeight)
                        .clip(SaltTheme.shapes.medium)
                        .background(SaltTheme.colors.subBackground)
                        .border(Dp.Hairline, SaltTheme.colors.stroke, SaltTheme.shapes.medium)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = SaltTheme.colors.subText,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        BasicTextField(
                            state = field,
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester),
                            lineLimits = TextFieldLineLimits.SingleLine,
                            textStyle = TextStyle(
                                color = SaltTheme.colors.text,
                                fontSize = 16.sp,
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            cursorBrush = SolidColor(SaltTheme.colors.highlight),
                            decorator = { innerTextField ->
                                Box {
                                    if (field.text.isEmpty()) {
                                        Text(
                                            text = stringResource(android.R.string.search_go),
                                            color = SaltTheme.colors.subText,
                                            fontSize = 15.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                        )
                    }
                    if (field.text.isNotEmpty()) {
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.close),
                            tint = SaltTheme.colors.subText,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { onQueryChange("") },
                        )
                    }
                }

                Box(
                    modifier = Modifier.graphicsLayer {
                        val s = lerp(0.85f, 1f, progress)
                        scaleX = s
                        scaleY = s
                    },
                ) {
                    TitleBarButton(onClick = dismiss, enabled = expanded) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(android.R.string.cancel),
                            tint = SaltTheme.colors.text,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
    }
}
