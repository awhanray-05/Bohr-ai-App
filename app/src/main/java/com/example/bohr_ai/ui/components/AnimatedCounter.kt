package com.example.bohr_ai.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.TextStyle

@Composable
fun AnimatedCounter(
    value: Int,
    style: TextStyle
) {
    val animatedValue by animateFloatAsState(
        targetValue = value.toFloat(),
        animationSpec = tween(durationMillis = 900),
        label = "counter"
    )
    Text(text = animatedValue.toInt().toString(), style = style)
}
