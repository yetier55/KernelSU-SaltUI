@file:OptIn(com.moriafly.salt.ui.UnstableSaltUiApi::class)

package me.weishu.kernelsu.ui.screen.templateeditor

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Save
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.dropUnlessResumed
import com.moriafly.salt.ui.Icon
import com.moriafly.salt.ui.RoundedColumn
import com.moriafly.salt.ui.SaltTheme
import com.moriafly.salt.ui.Text
import com.moriafly.salt.ui.screen.BasicScreen
import com.moriafly.salt.ui.screen.TitleBarButton
import me.weishu.kernelsu.R
import me.weishu.kernelsu.toOrdinalList
import me.weishu.kernelsu.toRootProfileFlags
import me.weishu.kernelsu.ui.component.profile.RootProfileConfig
import me.weishu.kernelsu.ui.component.salt.SaltScrollColumn
import me.weishu.kernelsu.ui.component.salt.SaltTextField
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import me.weishu.kernelsu.ui.util.deleteAppProfileTemplate
import me.weishu.kernelsu.ui.viewmodel.TemplateViewModel

@Composable
fun TemplateEditorScreen(template: TemplateViewModel.TemplateInfo, readOnly: Boolean) {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val isCreation = template.id.isBlank()

    var currentTemplate by rememberSaveable { mutableStateOf(template) }
    var idErrorHint by remember { mutableStateOf("") }

    val saveTemplateFailed = stringResource(id = R.string.app_profile_template_save_failed)
    val idConflictError = stringResource(id = R.string.app_profile_template_id_exist)
    val idInvalidError = stringResource(id = R.string.app_profile_template_id_invalid)

    fun showToast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    fun finishEditing() {
        if (!readOnly) {
            navigator.setResult("template_edit", true)
        } else {
            navigator.pop()
        }
    }

    fun updateTemplate(updatedTemplate: TemplateViewModel.TemplateInfo) {
        currentTemplate = updatedTemplate
    }

    val uiState = TemplateEditorUiState(
        template = currentTemplate,
        initialTemplate = template,
        readOnly = readOnly,
        isCreation = isCreation,
        idErrorHint = idErrorHint,
    )

    fun saveCurrentTemplate() {
        val idStatus = if (isCreation) {
            idCheck(currentTemplate.id)
        } else if (currentTemplate.id.isNotEmpty() && isValidTemplateId(currentTemplate.id)) {
            0
        } else {
            2
        }
        when (idStatus) {
            1 -> {
                showToast(idConflictError)
                return
            }

            2 -> {
                showToast(idInvalidError)
                return
            }
        }

        if (saveTemplate(currentTemplate, isCreation)) {
            navigator.setResult("template_edit", true)
        } else {
            showToast(saveTemplateFailed)
        }
    }

    val actions = TemplateEditorActions(
        onBack = dropUnlessResumed { finishEditing() },
        onDelete = {
            if (deleteAppProfileTemplate(currentTemplate.id)) {
                navigator.setResult("template_edit", true)
            }
        },
        onSave = ::saveCurrentTemplate,
        onNameChange = { value ->
            updateTemplate(currentTemplate.copy(name = value))
        },
        onIdChange = { value ->
            idErrorHint = if (isTemplateExist(value)) {
                idConflictError
            } else if (!isValidTemplateId(value)) {
                idInvalidError
            } else {
                ""
            }
            currentTemplate = currentTemplate.copy(id = value)
        },
        onAuthorChange = { value ->
            updateTemplate(currentTemplate.copy(author = value))
        },
        onDescriptionChange = { value ->
            updateTemplate(currentTemplate.copy(description = value))
        },
        onProfileChange = { profile ->
            updateTemplate(
                currentTemplate.copy(
                    uid = profile.uid,
                    gid = profile.gid,
                    groups = profile.groups,
                    capabilities = profile.capabilities,
                    context = profile.context,
                    namespace = profile.namespace,
                    rules = profile.rules.split("\\n"),
                    flags = profile.flags.toRootProfileFlags().toOrdinalList(),
                )
            )
        },
    )

    BasicScreen(
        onBack = actions.onBack,
        title = when {
            uiState.isCreation -> stringResource(R.string.app_profile_template_create)
            uiState.readOnly -> stringResource(R.string.app_profile_template_view)
            else -> stringResource(R.string.app_profile_template_edit)
        },
        subtitle = uiState.titleSummary.takeIf { it.isNotBlank() },
        toolButtons = {
            if (!uiState.readOnly) {
                if (!uiState.isCreation) {
                    TitleBarButton(onClick = actions.onDelete) {
                        Icon(
                            imageVector = Icons.Filled.DeleteForever,
                            contentDescription = stringResource(R.string.app_profile_template_delete),
                        )
                    }
                }
                TitleBarButton(onClick = actions.onSave) {
                    Icon(
                        imageVector = Icons.Filled.Save,
                        contentDescription = stringResource(R.string.app_profile_template_save),
                    )
                }
            }
        },
        modifier = Modifier.fillMaxSize().background(SaltTheme.colors.background),
    ) { contentPadding ->
        TemplateEditorSaltBody(
            state = uiState,
            actions = actions,
            contentPadding = contentPadding,
        )
    }
}

@Composable
private fun TemplateEditorSaltBody(
    state: TemplateEditorUiState,
    actions: TemplateEditorActions,
    contentPadding: PaddingValues,
) {
    SaltScrollColumn(contentPadding = contentPadding) {
        RoundedColumn {
            TemplateField(
                label = stringResource(R.string.app_profile_template_name),
                value = state.template.name,
                enabled = !state.readOnly,
                onValueChange = actions.onNameChange,
            )
            TemplateField(
                label = stringResource(R.string.app_profile_template_id),
                value = state.template.id,
                enabled = !state.readOnly && state.isCreation,
                errorHint = state.idErrorHint,
                onValueChange = actions.onIdChange,
            )
            TemplateField(
                label = stringResource(R.string.module_author),
                value = state.template.author,
                enabled = !state.readOnly,
                onValueChange = actions.onAuthorChange,
            )
            TemplateField(
                label = stringResource(R.string.app_profile_template_description),
                value = state.template.description,
                enabled = !state.readOnly,
                minHeight = 88.dp,
                onValueChange = actions.onDescriptionChange,
            )
        }

        RootProfileConfig(
            enabled = !state.readOnly,
            profile = toNativeProfile(state.template),
            onProfileChange = actions.onProfileChange,
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun TemplateField(
    label: String,
    value: String,
    enabled: Boolean,
    errorHint: String = "",
    minHeight: androidx.compose.ui.unit.Dp = 0.dp,
    onValueChange: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = SaltTheme.colors.subText,
        )
        SaltTextField(
            value = value,
            onValueChange = onValueChange,
            hint = label,
            enabled = enabled,
            isError = errorHint.isNotEmpty(),
            modifier = Modifier
                .padding(top = 6.dp)
                .then(if (minHeight > 0.dp) Modifier.heightIn(min = minHeight) else Modifier),
        )
        if (errorHint.isNotEmpty()) {
            Text(
                text = errorHint,
                color = SaltTheme.colors.error,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}
