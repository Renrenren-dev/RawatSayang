package com.rawatsayang.app.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val RawatShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

val RawatCardShape = RoundedCornerShape(20.dp)
val RawatHeaderShape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
val RawatPillShape = CircleShape

//Estetika hehe
val WaveBottomShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(0f, 0f)
    lineTo(w, 0f)
    lineTo(w, h * 0.90f)
    cubicTo(w * 0.85f, h * 0.80f, w * 0.62f, h * 0.78f, w * 0.45f, h * 0.88f)
    cubicTo(w * 0.30f, h * 0.97f, w * 0.10f, h * 1.00f, 0f, h * 0.96f)
    close()
}
