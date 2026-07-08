package com.example.nexora.features.dashboard.presentation.placeholders

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexora.ui.components.NexoraBackground

@Composable
fun PlaceholderScreen(title: String) {
    NexoraBackground {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = title, fontSize = 24.sp, color = androidx.compose.ui.graphics.Color.White)
                Text(text = "Coming Soon", fontSize = 16.sp, color = androidx.compose.ui.graphics.Color.Gray)
            }
        }
    }
}
