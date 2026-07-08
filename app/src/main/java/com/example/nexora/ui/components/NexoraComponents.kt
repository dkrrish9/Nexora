package com.example.nexora.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.nexora.ui.theme.GradientEnd
import com.example.nexora.ui.theme.GradientMid
import com.example.nexora.ui.theme.GradientStart
import com.example.nexora.ui.theme.NexoraGlass
import com.example.nexora.ui.theme.NexoraGlassBorder
import com.example.nexora.ui.theme.NexoraHint
import com.example.nexora.ui.theme.NexoraOnPrimary
import com.example.nexora.ui.theme.NexoraOnSurface
import com.example.nexora.ui.theme.NexoraPrimary
import com.example.nexora.ui.theme.NexoraPrimaryVariant
import com.example.nexora.ui.theme.NexoraSecondary

/** Full-screen gradient background */
@Composable
fun NexoraBackground(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(GradientMid, GradientStart, GradientEnd),
                    center = Offset(0.3f, 0.2f),
                    radius = 1800f
                )
            )
    ) {
        content()
    }
}

/** Glass-morphism card surface */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .background(
                color = NexoraGlass,
                shape = RoundedCornerShape(24.dp)
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(NexoraGlassBorder, Color.Transparent, NexoraGlassBorder)
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(24.dp)
    ) {
        content()
    }
}

/** Styled text field matching Nexora design */
@Composable
fun NexoraTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    isError: Boolean = false,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = NexoraHint) },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        isError = isError,
        singleLine = singleLine,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = NexoraOnSurface,
            unfocusedTextColor = NexoraOnSurface,
            focusedBorderColor = NexoraPrimary,
            unfocusedBorderColor = NexoraGlassBorder,
            cursorColor = NexoraPrimary,
            focusedContainerColor = NexoraGlass,
            unfocusedContainerColor = NexoraGlass
        ),
        modifier = modifier.fillMaxWidth()
    )
}

/** Gradient primary button */
@Composable
fun NexoraButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .background(
                brush = if (enabled) Brush.horizontalGradient(
                    colors = listOf(NexoraPrimary, NexoraPrimaryVariant)
                ) else Brush.horizontalGradient(
                    colors = listOf(Color.Gray, Color.DarkGray)
                ),
                shape = RoundedCornerShape(14.dp)
            )
    ) {
        Text(text = text, color = NexoraOnPrimary)
    }
}

@Preview
@Composable
fun NexoraTextFieldPreview() {
    Box(modifier = Modifier.padding(16.dp)) {
        NexoraTextField(value = "Sample Text", onValueChange = {}, label = "Label")
    }
}

@Preview
@Composable
fun NexoraButtonPreview() {
    Box(modifier = Modifier.padding(16.dp)) {
        NexoraButton(text = "Nexora Button", onClick = { })
    }
}

@Preview
@Composable
fun GlassCardPreview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassCard {
            Text("This is inside a GlassCard", color = NexoraOnSurface)
        }
    }
}
