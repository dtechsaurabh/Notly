package com.dtechsaurabh.notly.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dtechsaurabh.notly.R
import com.dtechsaurabh.notly.ui.theme.NotlyColors
import com.dtechsaurabh.notly.ui.theme.NotlyGradients

/**
 * The signature Notly header: deep blue gradient, soft wave artwork and a
 * glass highlight. Used by every screen so the branding is consistent.
 */
@Composable
fun NotlyWaveHeader(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .background(NotlyGradients.hero)
    ) {
        WaveArtwork(Modifier.matchParentSize())
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
private fun WaveArtwork(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height

        val lightCrest = Path().apply {
            moveTo(0f, h * 0.58f)
            cubicTo(w * 0.18f, h * 0.34f, w * 0.38f, h * 0.84f, w * 0.60f, h * 0.66f)
            cubicTo(w * 0.76f, h * 0.53f, w * 0.90f, h * 0.78f, w, h * 0.60f)
        }
        val lightWave = Path().apply {
            addPath(lightCrest)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = lightWave,
            brush = Brush.verticalGradient(
                colors = listOf(
                    NotlyColors.lightWave.copy(alpha = 0.45f),
                    NotlyColors.secondaryWave.copy(alpha = 0.05f)
                ),
                startY = h * 0.35f,
                endY = h
            )
        )

        val deepWave = Path().apply {
            moveTo(0f, h * 0.74f)
            cubicTo(w * 0.22f, h * 0.54f, w * 0.44f, h * 0.96f, w * 0.66f, h * 0.80f)
            cubicTo(w * 0.82f, h * 0.68f, w * 0.92f, h * 0.90f, w, h * 0.78f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = deepWave,
            brush = Brush.linearGradient(
                colors = listOf(
                    NotlyColors.deepWaveBase.copy(alpha = 0.72f),
                    NotlyColors.deepWaveMid.copy(alpha = 0.50f),
                    NotlyColors.deepWaveBright.copy(alpha = 0.24f)
                )
            )
        )

        val darkBase = Path().apply {
            moveTo(0f, h * 0.88f)
            cubicTo(w * 0.28f, h * 0.74f, w * 0.55f, h * 0.98f, w * 0.78f, h * 0.90f)
            cubicTo(w * 0.90f, h * 0.86f, w * 0.96f, h * 0.94f, w, h * 0.90f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(path = darkBase, color = NotlyColors.deepWave.copy(alpha = 0.55f))

        drawPath(
            path = lightCrest,
            color = NotlyColors.glassBorder.copy(alpha = 0.35f),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

/**
 * Small vector Notly mark used in headers and the About section.
 */
@Composable
fun AppLogoMark(size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.30f))
            .background(NotlyGradients.hero)
            .border(1.dp, NotlyColors.glassBorder.copy(alpha = 0.45f), RoundedCornerShape(size * 0.30f))
    ) {
        Icon(
            imageVector = NotlyIcons.Note,
            contentDescription = null,
            tint = NotlyColors.onHero,
            modifier = Modifier
                .align(Alignment.Center)
                .size(size * 0.48f)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(size * 0.16f)
                .size(size * 0.15f)
                .clip(CircleShape)
                .background(NotlyGradients.gold)
        )
    }
}

/**
 * Developer branding rendered with the official sky-blue gradient.
 */
@Composable
fun DeveloperCredit(
    modifier: Modifier = Modifier,
    onGlass: Boolean = false,
    style: TextStyle = MaterialTheme.typography.labelSmall
) {
    val gradientStyle = style.copy(
        brush = NotlyGradients.developerCredit,
        fontWeight = FontWeight.SemiBold
    )
    val credit = stringResource(R.string.developer_credit, stringResource(R.string.developer_name))
    if (onGlass) {
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(50))
                .background(NotlyColors.deepShadow.copy(alpha = 0.35f))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(text = credit, style = gradientStyle)
        }
    } else {
        Text(text = credit, style = gradientStyle, modifier = modifier)
    }
}

/**
 * Circular translucent button used on top of the blue hero header.
 */
@Composable
fun HeaderIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = NotlyColors.onHero
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.14f))
            .border(1.dp, NotlyColors.glassBorder.copy(alpha = 0.35f), CircleShape)
            .clickable(
                role = Role.Button,
                onClickLabel = contentDescription,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}
