package com.example.nexora.core.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.nexora.core.ui.theme.Dimens

@Composable
fun shimmerBrush(showShimmer: Boolean = true, targetValue: Float = 1000f): Brush {
    return if (showShimmer) {
        val shimmerColors = listOf(
            Color.LightGray.copy(alpha = 0.6f),
            Color.LightGray.copy(alpha = 0.2f),
            Color.LightGray.copy(alpha = 0.6f),
        )

        val transition = rememberInfiniteTransition(label = "shimmer")
        val translateAnimation = transition.animateFloat(
            initialValue = 0f,
            targetValue = targetValue,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "shimmer_float"
        )

        Brush.linearGradient(
            colors = shimmerColors,
            start = Offset.Zero,
            end = Offset(x = translateAnimation.value, y = translateAnimation.value)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(Color.Transparent, Color.Transparent),
            start = Offset.Zero,
            end = Offset.Zero
        )
    }
}

@Composable
fun SkeletonCard(modifier: Modifier = Modifier) {
    val brush = shimmerBrush()
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.radiusM),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(Dimens.spacingM)) {
            Spacer(modifier = Modifier.fillMaxWidth(0.6f).height(20.dp).background(brush, RoundedCornerShape(4.dp)))
            Spacer(modifier = Modifier.height(Dimens.spacingS))
            Spacer(modifier = Modifier.fillMaxWidth(0.9f).height(14.dp).background(brush, RoundedCornerShape(4.dp)))
            Spacer(modifier = Modifier.height(Dimens.spacingXs))
            Spacer(modifier = Modifier.fillMaxWidth(0.4f).height(14.dp).background(brush, RoundedCornerShape(4.dp)))
        }
    }
}

@Composable
fun SkeletonList(count: Int = 4, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(Dimens.spacingM),
        verticalArrangement = Arrangement.spacedBy(Dimens.spacingM)
    ) {
        repeat(count) {
            SkeletonCard()
        }
    }
}

@Composable
fun SkeletonProfile(modifier: Modifier = Modifier) {
    val brush = shimmerBrush()
    Column(
        modifier = modifier.fillMaxWidth().padding(Dimens.spacingM),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.size(90.dp).background(brush, RoundedCornerShape(45.dp)))
        Spacer(modifier = Modifier.height(Dimens.spacingM))
        Spacer(modifier = Modifier.width(180.dp).height(24.dp).background(brush, RoundedCornerShape(4.dp)))
        Spacer(modifier = Modifier.height(Dimens.spacingS))
        Spacer(modifier = Modifier.width(120.dp).height(16.dp).background(brush, RoundedCornerShape(4.dp)))
    }
}
