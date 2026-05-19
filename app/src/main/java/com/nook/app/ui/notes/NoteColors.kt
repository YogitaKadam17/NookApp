package com.nook.app.ui.notes

import androidx.compose.ui.graphics.Color
import com.nook.app.ui.theme.Amber
import com.nook.app.ui.theme.AmberBg
import com.nook.app.ui.theme.Gold
import com.nook.app.ui.theme.GoldBg
import com.nook.app.ui.theme.Mauve
import com.nook.app.ui.theme.MauveBg
import com.nook.app.ui.theme.Pink
import com.nook.app.ui.theme.PinkBg
import com.nook.app.ui.theme.Terra
import com.nook.app.ui.theme.TerraBg

data class NoteColorStyle(
    val background: Color,
    val title: Color,
    val body: Color,
    val date: Color
)

object NoteColors {
    val rotation: List<NoteColorStyle> = listOf(
        NoteColorStyle(
            background = PinkBg,
            title = Pink,
            body = Pink.copy(alpha = 0.88f),
            date = Pink.copy(alpha = 0.62f)
        ),
        NoteColorStyle(
            background = AmberBg,
            title = Amber,
            body = Amber.copy(alpha = 0.88f),
            date = Amber.copy(alpha = 0.62f)
        ),
        NoteColorStyle(
            background = MauveBg,
            title = Mauve,
            body = Mauve.copy(alpha = 0.88f),
            date = Mauve.copy(alpha = 0.62f)
        ),
        NoteColorStyle(
            background = TerraBg,
            title = Terra,
            body = Terra.copy(alpha = 0.88f),
            date = Terra.copy(alpha = 0.62f)
        ),
        NoteColorStyle(
            background = GoldBg,
            title = Gold,
            body = Gold.copy(alpha = 0.88f),
            date = Gold.copy(alpha = 0.62f)
        )
    )

    fun styleFor(index: Int): NoteColorStyle = rotation[index.mod(rotation.size)]

    fun nextColorIndex(existingColorIndices: List<Int>): Int {
        if (existingColorIndices.isEmpty()) return 0
        val last = existingColorIndices.first()
        return (last + 1) % rotation.size
    }
}
