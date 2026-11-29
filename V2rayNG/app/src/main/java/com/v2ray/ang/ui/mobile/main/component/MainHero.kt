package com.v2ray.ang.ui.mobile.main.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.v2ray.ang.R

// Put your name or brand here to show "made by ..." under the button (empty = hidden).
private const val CREATOR_NAME = ""

@Composable
fun ConnectHero(
    displayText: String,
    isRunning: Boolean,
    onToggle: () -> Unit,
    onTest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val idleRing = MaterialTheme.colorScheme.outline
    val orbIdleTop = MaterialTheme.colorScheme.surfaceContainerHighest
    val orbIdleBottom = MaterialTheme.colorScheme.surfaceContainerHigh

    val transition = rememberInfiniteTransition(label = "hero")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "pulse"
    )
    val sweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing), RepeatMode.Restart),
        label = "sweep"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(modifier = Modifier.size(230.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val c = center
                val base = size.minDimension / 2f
                val ringR = base * 0.62f
                if (isRunning) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(primary.copy(alpha = 0.28f), Color.Transparent),
                            center = c,
                            radius = base
                        ),
                        radius = base,
                        center = c
                    )
                    for (i in 0..1) {
                        val p = (pulse + i * 0.5f) % 1f
                        drawCircle(
                            color = primary.copy(alpha = (1f - p) * 0.35f),
                            radius = base * (0.62f + 0.38f * p),
                            center = c,
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }
                }
                drawCircle(
                    color = if (isRunning) primary.copy(alpha = 0.25f) else idleRing.copy(alpha = 0.5f),
                    radius = ringR,
                    center = c,
                    style = Stroke(width = 2.dp.toPx())
                )
                if (isRunning) {
                    drawArc(
                        color = primary,
                        startAngle = sweep,
                        sweepAngle = 110f,
                        useCenter = false,
                        topLeft = Offset(c.x - ringR, c.y - ringR),
                        size = Size(ringR * 2f, ringR * 2f),
                        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(124.dp)
                    .clip(CircleShape)
                    .background(
                        if (isRunning) Brush.linearGradient(listOf(primary, secondary))
                        else Brush.linearGradient(listOf(orbIdleTop, orbIdleBottom))
                    )
                    .clickable(onClick = onToggle),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(if (isRunning) R.drawable.ic_stop_24dp else R.drawable.ic_play_24dp),
                    contentDescription = if (isRunning) "stop" else "start",
                    tint = if (isRunning) Color(0xFF04222E) else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(44.dp)
                )
            }
        }

        Text(
            text = if (isRunning) "متصل شدید" else "برای اتصال لمس کنید",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = if (isRunning) primary else MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = displayText,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .padding(top = 4.dp)
        )
        TextButton(onClick = onTest) {
            Text("تست اتصال", color = primary)
        }
        if (CREATOR_NAME.isNotBlank()) {
            Text(
                text = "ساخته شده توسط $CREATOR_NAME",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
