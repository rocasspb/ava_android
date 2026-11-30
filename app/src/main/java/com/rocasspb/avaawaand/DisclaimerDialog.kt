package com.rocasspb.avaawaand

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource

@Composable
fun DisclaimerDialog(
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { },
        title = {
            Text(text = stringResource(R.string.disclaimer_title))
        },
        text = {
            Text(
                text = stringResource(R.string.disclaimer_body)
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.testTag("DisclaimerConfirmButton")
            ) {
                Text(stringResource(R.string.disclaimer_confirm))
            }
        },
        modifier = Modifier.testTag("DisclaimerDialog")
    )
}
