package com.example.bloopyblocks.ui.world

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.bloopyblocks.R
import com.example.bloopyblocks.ui.theme.BloopBodyFont
import com.example.bloopyblocks.ui.theme.BloopCreamDeep
import com.example.bloopyblocks.ui.theme.BloopDark
import com.example.bloopyblocks.ui.theme.BloopTeal
import com.example.bloopyblocks.ui.theme.BloopTitleFont
import com.example.bloopyblocks.world.WorldNameCheck
import com.example.bloopyblocks.world.checkWorldName
import com.example.bloopyblocks.world.worldNameLine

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
            text = "Save your world",
            color = BloopDark,
            fontFamily = BloopTitleFont,
            fontSize = 22.sp
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            singleLine = true,
            label = { Text("World name") },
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
                text = worldNameLine(check),
                color = BloopDark,
                fontFamily = BloopBodyFont,
                fontSize = 15.sp,
                modifier = Modifier
                    .weight(1f)
                    .background(BloopCreamDeep, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }

        Button(
            onClick = { onSave(name.trim()) },
            enabled = check == WorldNameCheck.OK,
            colors = ButtonDefaults.buttonColors(containerColor = BloopTeal),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Save World") }

        OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) { Text("Cancel") }
    }
}

@Preview(showBackground = true)
@Composable
private fun SaveWorldCardPreview() {
    SaveWorldCard(onSave = {}, onCancel = {}, modifier = Modifier.padding(16.dp))
}
