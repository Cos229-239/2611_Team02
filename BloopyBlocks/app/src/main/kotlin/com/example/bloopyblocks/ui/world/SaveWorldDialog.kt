package com.example.bloopyblocks.ui.world

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.bloopyblocks.R
import com.example.bloopyblocks.ui.theme.BloopBodyFont
import com.example.bloopyblocks.ui.theme.BloopCreamDeep
import com.example.bloopyblocks.ui.theme.BloopDark
import com.example.bloopyblocks.ui.theme.BloopTitleFont
import com.example.bloopyblocks.world.WorldNameCheck
import com.example.bloopyblocks.world.checkWorldName

// The Save your world popup. onSave gets the trimmed name, so whoever calls this can hand it to the save code.
@Composable
fun SaveWorldDialog(onSave: (String) -> Unit, onCancel: () -> Unit) {
    Dialog(onDismissRequest = onCancel) {
        SaveWorldCard(onSave = onSave, onCancel = onCancel)
    }
}

// The popup's content on its own, so it can be previewed without opening a window
@Composable
fun SaveWorldCard(onSave: (String) -> Unit, onCancel: () -> Unit, modifier: Modifier = Modifier) {
    var name by remember { mutableStateOf("") }
    // checked on every keystroke, Save stays off until the name is fine
    val check = checkWorldName(name)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(24.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.world_save_title),
            color = BloopDark,
            fontFamily = BloopTitleFont,
            fontSize = 22.sp
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            singleLine = true,
            label = { Text(stringResource(R.string.world_name_label)) },
            modifier = Modifier.fillMaxWidth()
        )

        // Bloop reacts to the name as it is typed
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.bloop),
                contentDescription = null,
                modifier = Modifier.size(40.dp)
            )
            Text(
                text = when (check) {
                    WorldNameCheck.OK -> stringResource(R.string.world_name_good)
                    WorldNameCheck.EMPTY -> stringResource(R.string.world_name_empty)
                    WorldNameCheck.TOO_LONG -> stringResource(R.string.world_name_long)
                    WorldNameCheck.LOOKS_PRIVATE -> stringResource(R.string.world_name_private)
                },
                color = BloopDark,
                fontFamily = BloopBodyFont,
                fontSize = 15.sp,
                modifier = Modifier
                    .weight(1f)
                    .background(BloopCreamDeep, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }

        WorldButton(
            text = stringResource(R.string.world_save),
            onClick = { onSave(name.trim()) },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            look = WorldLook.TEAL,
            enabled = check == WorldNameCheck.OK,
            fontFamily = BloopTitleFont,
            fontSize = 18.sp
        )

        WorldButton(
            text = stringResource(R.string.common_cancel),
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            look = WorldLook.OUTLINE,
            fontFamily = BloopTitleFont,
            fontSize = 16.sp
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SaveWorldCardPreview() {
    SaveWorldCard(onSave = {}, onCancel = {}, modifier = Modifier.padding(16.dp))
}
