package com.example.bloopyblocks.ui.world

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bloopyblocks.ui.theme.BloopBodyFont
import com.example.bloopyblocks.ui.theme.BloopDark
import com.example.bloopyblocks.ui.theme.BloopIconGray
import com.example.bloopyblocks.ui.theme.BloopLinen
import com.example.bloopyblocks.ui.theme.BloopTeal

// the looks the Draw screen uses: a white card, the teal main button, and a white one with a teal edge
internal enum class WorldLook { WHITE, TEAL, OUTLINE }

// the height of the small buttons on the World screen
internal val WorldButtonHeight = 48.dp

// the darker teal under a main button, same as on the Draw screen
private val WorldTealEdge = Color(0xFF2A9D8F)

// A raised button like the Draw screen's: the colored edge sits under the card, a press drops it onto the edge,
// teal when picked, gray and flat when it can't be tapped. Size comes from the caller.
@Composable
internal fun WorldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    look: WorldLook = WorldLook.WHITE,
    enabled: Boolean = true,
    picked: Boolean = false,
    fontFamily: FontFamily = BloopBodyFont,
    fontSize: TextUnit = 15.sp,
    textColor: Color = BloopDark,
    // the back arrow sits low in its font, so it is lifted to look centered
    baselineShift: BaselineShift = BaselineShift.None
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    var fill = Color.White
    var edge = BloopLinen
    var radius = 12.dp
    var rest = 3.dp
    if (look == WorldLook.OUTLINE) {
        edge = BloopTeal
        radius = 16.dp
    }
    if (look == WorldLook.TEAL) {
        fill = BloopTeal
        edge = WorldTealEdge
        radius = 16.dp
        rest = 4.dp
    }
    var lift = rest
    var scale = 1f
    if (picked) {
        fill = BloopTeal
        edge = BloopDark
    }
    if (!enabled) {
        fill = BloopIconGray
        lift = 0.dp
    }
    // a press drops it onto its edge and shrinks it a touch
    if (pressed) {
        lift = 0.dp
        scale = 0.97f
    }
    Box(
        modifier = modifier
            .scale(scale)
            .offset(0.dp, rest - lift)
            .drawBehind {
                val corner = CornerRadius(radius.toPx(), radius.toPx())
                drawRoundRect(edge, Offset(0f, lift.toPx()), size, corner)
                drawRoundRect(fill, Offset(0f, 0f), size, corner)
            }
            .clickable(interactionSource = source, indication = null, enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor.copy(alpha = if (enabled) 1f else 0.5f),
            fontFamily = fontFamily,
            fontSize = fontSize,
            style = TextStyle(baselineShift = baselineShift),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}

// Bloop's speech bubble, white on the same raised edge as the buttons and the Draw screen's bubble
@Composable
internal fun WorldBubble(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = BloopDark,
        fontFamily = BloopBodyFont,
        fontSize = 16.sp,
        lineHeight = 20.sp,
        modifier = modifier
            .drawBehind {
                val corner = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                drawRoundRect(BloopLinen, Offset(0f, 3.dp.toPx()), size, corner)
                drawRoundRect(Color.White, Offset(0f, 0f), size, corner)
            }
            .padding(horizontal = 14.dp, vertical = 10.dp)
    )
}
