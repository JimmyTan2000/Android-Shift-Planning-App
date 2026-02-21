package com.example.shiftplanningapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp


/**
 * AppLogo, a component made up of a stack of 2 icons
 * @author: jiacheng
 */
@Composable
fun appLogo() {
    Box(
        modifier = Modifier.size(100.dp).background(Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.AccessTime,
            contentDescription = "Logo",
            tint = Color(0xFF2E7D32),
            modifier = Modifier.size(80.dp)
        )
        Icon(
            imageVector = Icons.Default.Settings,
            contentDescription = null,
            tint = Color(0xFF2E7D32),
            modifier = Modifier.size(100.dp)
        )
    }
}