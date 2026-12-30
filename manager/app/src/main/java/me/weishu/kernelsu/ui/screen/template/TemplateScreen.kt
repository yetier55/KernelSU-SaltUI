@file:OptIn(com.moriafly.salt.ui.UnstableSaltUiApi::class)

package me.weishu.kernelsu.ui.screen.template

import android.content.ClipData
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import com.moriafly.salt.ui.Button
import com.moriafly.salt.ui.ButtonAppearance
import com.moriafly.salt.ui.Icon
import com.moriafly.salt.ui.ItemButton
import com.moriafly.salt.ui.RoundedColumn
import com.moriafly.salt.ui.SaltTheme
import com.moriafly.salt.ui.Text
import com.moriafly.salt.ui.popup.PopupActionMenu
import com.moriafly.salt.ui.popup.popupMenuAnchor
import com.moriafly.salt.ui.popup.rememberPopupMenuAnchor
import com.moriafly.salt.ui.screen.BasicScreen
import com.moriafly.salt.ui.screen.TitleBarButton
import kotlinx.coroutines.launch
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.model.TemplateInfo
import me.weishu.kernelsu.ui.component.salt.SaltTag
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import me.weishu.kernelsu.ui.navigation3.Route
import me.weishu.kernelsu.ui.util.isNetworkAvailable
import me.weishu.kernelsu.ui.viewmodel.TemplateViewModel

@Composable
fun AppProfileTemplateScreen() {
    val navigator = LocalNavigator.current
    val viewModel = viewModel<TemplateViewModel>()
    val screenState by viewModel.uiState.collectAsStateWithLifecycle()
    val clipboard = LocalClipboard.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val requestKey = "template_edit"

    LaunchedEffect(Unit) {
        if (screenState.templateList.isEmpty()) {
            viewModel.fetchTemplates()
        }
    }

    LaunchedEffect(Unit) {
        navigator.observeResult<Boolean>(requestKey).collect { success ->
            if (success) {
                navigator.clearResult(requestKey)
                viewModel.fetchTemplates()
            }
        }
    }

    val importEmptyText = stringResource(R.string.app_profile_template_import_empty)
    val importSuccessText = stringResource(R.string.app_profile_template_import_success)
    val exportEmptyText = stringResource(R.string.app_profile_template_export_empty)

    fun showMessage(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    val uiState = screenState.copy(offline = !isNetworkAvailable(context))
    val actions = TemplateActions(
        onBack = dropUnlessResumed { navigator.pop() },
        onRefresh = { forceSync ->
            scope.launch {
                viewModel.fetchTemplates(forceSync)
            }
        },
        onImport = {
            scope.launch {
                clipboard.getClipEntry()?.clipData?.getItemAt(0)?.text?.toString()?.let { templateText ->
                    if (templateText.isEmpty()) {
                        showMessage(importEmptyText)
                        return@let
                    }
                    viewModel.importTemplates(
                        templateText,
                        onSuccess = {
                            showMessage(importSuccessText)
                            viewModel.fetchTemplates(false)
                        },
                        onFailure = { showMessage(it) },
                    )
                }
            }
        },
        onExport = {
            scope.launch {
                viewModel.exportTemplates(
                    onTemplateEmpty = {
                        showMessage(exportEmptyText)
                    },
                    callback = { templateText ->
                        clipboard.setClipEntry(
                            ClipEntry(ClipData.newPlainText("template", templateText))
                        )
                    },
                )
            }
        },
        onCreateTemplate = {
            navigator.navigateForResult(
                Route.TemplateEditor(TemplateViewModel.TemplateInfo(), false),
                requestKey,
            )
        },
        onOpenTemplate = { template ->
            navigator.navigateForResult(
                Route.TemplateEditor(template, !template.local),
                requestKey,
            )
        },
    )

    BasicScreen(
        onBack = actions.onBack,
        title = stringResource(R.string.settings_profile_template),
        toolButtons = {
            TitleBarButton(onClick = { actions.onRefresh(true) }) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = stringResource(R.string.refresh_refresh),
                )
            }
            val anchor = rememberPopupMenuAnchor()
            var expanded by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .popupMenuAnchor(anchor)
                    .clickable { anchor.open { expanded = true } },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = stringResource(R.string.app_profile_import_export),
                    tint = SaltTheme.colors.text,
                )
            }
            PopupActionMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                anchor = anchor,
                items = {
                    item(
                        text = { Text(stringResource(R.string.app_profile_import_from_clipboard)) },
                        onClick = {
                            expanded = false
                            actions.onImport()
                        },
                    )
                    item(
                        text = { Text(stringResource(R.string.app_profile_export_to_clipboard)) },
                        onClick = {
                            expanded = false
                            actions.onExport()
                        },
                    )
                },
            )
            TitleBarButton(onClick = actions.onCreateTemplate) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.app_profile_template_create),
                )
            }
        },
        modifier = Modifier.fillMaxSize().background(SaltTheme.colors.background),
    ) { contentPadding ->
        if (uiState.templateList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 32.dp),
                ) {
                    if (uiState.offline) {
                        Text(
                            text = stringResource(R.string.network_offline),
                            color = SaltTheme.colors.subText,
                            fontSize = 15.sp,
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { actions.onRefresh(false) },
                            text = stringResource(R.string.network_retry),
                        )
                    } else {
                        androidx.compose.material3.CircularProgressIndicator(
                            color = SaltTheme.colors.highlight,
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = actions.onCreateTemplate,
                        text = stringResource(R.string.app_profile_template_create),
                        appearance = ButtonAppearance.Subtle,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = contentPadding,
            ) {
                items(uiState.templateList, key = { it.id }) { template ->
                    TemplateSaltItem(
                        template = template,
                        onClick = { actions.onOpenTemplate(template) },
                    )
                }
                item {
                    RoundedColumn {
                        ItemButton(
                            onClick = actions.onCreateTemplate,
                            text = stringResource(R.string.app_profile_template_create),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TemplateSaltItem(
    template: TemplateInfo,
    onClick: () -> Unit,
) {
    RoundedColumn {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = template.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.size(8.dp))
                SaltTag(
                    text = if (template.local) "LOCAL" else "REMOTE",
                    color = if (template.local) SaltTheme.colors.highlight else SaltTheme.colors.subText,
                )
            }
            Text(
                text = "${template.id}${if (template.author.isEmpty()) "" else " by @${template.author}"}",
                fontSize = 12.sp,
                color = SaltTheme.colors.subText,
                modifier = Modifier.padding(top = 2.dp),
            )
            if (template.description.isNotEmpty()) {
                Text(
                    text = template.description,
                    fontSize = 14.sp,
                    color = SaltTheme.colors.subText,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
            FlowRow(
                modifier = Modifier.padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SaltTag(text = "UID: ${template.uid}")
                SaltTag(text = "GID: ${template.gid}")
                if (template.context.isNotEmpty()) {
                    SaltTag(text = template.context)
                }
            }
        }
    }
}
