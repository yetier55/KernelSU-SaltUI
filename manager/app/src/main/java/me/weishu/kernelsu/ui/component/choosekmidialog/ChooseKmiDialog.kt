package me.weishu.kernelsu.ui.component.choosekmidialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moriafly.salt.ui.Button
import com.moriafly.salt.ui.ButtonAppearance
import com.moriafly.salt.ui.ItemCheck
import com.moriafly.salt.ui.RoundedColumn
import com.moriafly.salt.ui.SaltTheme
import com.moriafly.salt.ui.Text
import com.moriafly.salt.ui.dialog.BasicDialog
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.util.getCurrentKmi
import me.weishu.kernelsu.ui.util.getSupportedKmis

@Composable
fun ChooseKmiDialog(
    show: Boolean,
    onDismissRequest: () -> Unit,
    onSelected: (String?) -> Unit
) {
    if (!show) return

    val supportedKMIs by produceState(initialValue = emptyList()) {
        value = getSupportedKmis()
    }

    val currentKmi by produceState(initialValue = "") {
        value = getCurrentKmi()
    }

    val selectedKmi = remember(currentKmi) { mutableStateOf(currentKmi) }
    val dismissAndReset = {
        onDismissRequest()
        selectedKmi.value = currentKmi
    }

    BasicDialog(onDismissRequest = dismissAndReset) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.select_kmi),
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = SaltTheme.colors.text,
                modifier = Modifier.padding(bottom = 10.dp),
            )
            Column(
                modifier = Modifier
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                RoundedColumn(paddingValues = PaddingValues(vertical = 2.dp)) {
                    supportedKMIs.forEach { kmi ->
                        ItemCheck(
                            state = selectedKmi.value == kmi,
                            onChange = { selectedKmi.value = kmi },
                            text = kmi,
                            sub = if (kmi == currentKmi) stringResource(R.string.current_device_kmi) else null,
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                Button(
                    onClick = dismissAndReset,
                    text = stringResource(android.R.string.cancel),
                    appearance = ButtonAppearance.Plain,
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        onSelected(selectedKmi.value)
                        onDismissRequest()
                    },
                    text = stringResource(R.string.confirm),
                    enabled = supportedKMIs.contains(selectedKmi.value),
                    appearance = ButtonAppearance.Filled,
                )
            }
        }
    }
}
