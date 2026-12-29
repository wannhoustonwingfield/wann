package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.WibClock
import com.example.data.ActiveTimer
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MonoFont
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianBorderStrong
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated

/**
 * Applies a true 100% grayscale saturation matrix across all child pixels on API 24+.
 */
fun Modifier.grayscaleMode(enabled: Boolean): Modifier =
    if (!enabled) this
    else this.drawWithContent {
        val colorMatrix = ColorMatrix().apply { setToSaturation(0f) }
        val paint = Paint().apply {
            colorFilter = ColorFilter.colorMatrix(colorMatrix)
        }
        drawIntoCanvas { canvas ->
            canvas.saveLayer(androidx.compose.ui.geometry.Rect(Offset.Zero, size), paint)
            drawContent()
            canvas.restore()
        }
    }

@Composable
fun ObsidianCard(
    modifier: Modifier = Modifier,
    containerColor: Color = ObsidianSurface,
    borderColor: Color = ObsidianBorder,
    contentPadding: androidx.compose.foundation.layout.PaddingValues =
        androidx.compose.foundation.layout.PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = InkMuted,
) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium.copy(
            letterSpacing = 1.2.sp,
            fontSize = 11.sp,
        ),
        color = color,
        modifier = modifier,
    )
}

@Composable
fun StatusBadge(
    text: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = ObsidianSurfaceElevated,
    borderColor: Color = ObsidianBorderStrong,
    textColor: Color = InkSecondary,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun MinimalCheckRow(
    title: String,
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    testTag: String? = null,
) {
    val rowMod = modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .background(if (checked) ObsidianSurfaceElevated else Color.Transparent)
        .border(
            1.dp,
            if (checked) ObsidianBorderStrong else ObsidianBorder,
            RoundedCornerShape(10.dp),
        )
        .let { if (testTag != null) it.testTag(testTag) else it }
        .clickable(onClick = onToggle)
        .padding(horizontal = 14.dp, vertical = 12.dp)

    Row(
        modifier = rowMod,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (checked) InkPrimary else Color.Transparent)
                .border(
                    width = 1.5.dp,
                    color = if (checked) InkPrimary else ObsidianBorderStrong,
                    shape = RoundedCornerShape(6.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Selesai",
                    tint = MaterialTheme.colorScheme.background,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Medium,
                ),
                color = if (checked) InkPrimary else InkSecondary,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                )
            }
        }
    }
}

@Composable
fun ActiveTimerStrip(
    timer: ActiveTimer,
    realNowMs: Long,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val remainingMs = (timer.endAtMs - realNowMs).coerceAtLeast(0L)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = ObsidianSurfaceElevated,
        border = BorderStroke(1.dp, ObsidianBorderStrong),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Timer,
                contentDescription = "Timer aktif",
                tint = InkPrimary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = timer.kind.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                )
                Text(
                    text = WibClock.formatMmSs(remainingMs),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = MonoFont,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = InkPrimary,
                )
            }
            IconButton(
                onClick = onStop,
                modifier = Modifier.testTag("stop_active_timer_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Hentikan timer",
                    tint = InkSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
