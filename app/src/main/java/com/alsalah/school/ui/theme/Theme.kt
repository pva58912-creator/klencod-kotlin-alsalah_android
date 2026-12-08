package com.alsalah.school.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Blue = Color(0xFF185A85)
private val Gold = Color(0xFFC7A451)
private val Light = lightColorScheme(primary = Blue, secondary = Gold, background = Color(0xFFF5F7FA), surface = Color.White)
private val Dark = darkColorScheme(primary = Color(0xFF8CC7F0), secondary = Color(0xFFE4C875))

@Composable
fun AlsalahTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, content = content)
}
