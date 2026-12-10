package com.purnapatro.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.purnapatro.app.ui.theme.PatroColors

enum class BottomNavTab(val labelNp: String) {
    CALENDAR("पात्रो"),
    CONVERTER("मिति परिवर्तन"),
    SAIT("साइत"),
    JYOTISH("ज्योतिष"),
    BAJAR("बजार"),
    SAMACHAR("समाचार")
}

private val PRIMARY_BOTTOM_TABS = listOf(
    BottomNavTab.CALENDAR,
    BottomNavTab.CONVERTER,
    BottomNavTab.SAIT
)

@Composable
fun BottomPillBar(
    activeTab: BottomNavTab,
    onSelectTab: (BottomNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PRIMARY_BOTTOM_TABS.forEach { tab ->
            val selected = tab == activeTab
            val bgColor = if (selected) PatroColors.SacredGold else PatroColors.CardBronze
            val contentColor = if (selected) PatroColors.AgedBronzeBottom else PatroColors.WarmCream
            val borderColor = if (selected) PatroColors.SacredGold else PatroColors.GoldBorder

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .clip(CircleShape)
                    .background(bgColor)
                    .border(1.dp, borderColor, CircleShape)
                    .clickable { onSelectTab(tab) }
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PillTabIcon(tab = tab, tint = contentColor)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = tab.labelNp,
                    color = contentColor,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PillTabIcon(tab: BottomNavTab, tint: Color) {
    Canvas(modifier = Modifier.size(16.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round)
        when (tab) {
            BottomNavTab.CALENDAR -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.1f, h * 0.2f),
                    size = Size(w * 0.8f, h * 0.7f),
                    cornerRadius = CornerRadius(2.5.dp.toPx()),
                    style = stroke
                )
                drawLine(tint, Offset(w * 0.1f, h * 0.42f), Offset(w * 0.9f, h * 0.42f), stroke.width)
                drawLine(tint, Offset(w * 0.32f, h * 0.08f), Offset(w * 0.32f, h * 0.26f), stroke.width)
                drawLine(tint, Offset(w * 0.68f, h * 0.08f), Offset(w * 0.68f, h * 0.26f), stroke.width)
            }
            BottomNavTab.CONVERTER -> {
                drawLine(tint, Offset(w * 0.15f, h * 0.34f), Offset(w * 0.85f, h * 0.34f), stroke.width)
                drawLine(tint, Offset(w * 0.65f, h * 0.16f), Offset(w * 0.85f, h * 0.34f), stroke.width)
                drawLine(tint, Offset(w * 0.85f, h * 0.66f), Offset(w * 0.15f, h * 0.66f), stroke.width)
                drawLine(tint, Offset(w * 0.35f, h * 0.84f), Offset(w * 0.15f, h * 0.66f), stroke.width)
            }
            BottomNavTab.SAIT -> {
                val path = Path().apply {
                    moveTo(w * 0.5f, h * 0.08f)
                    lineTo(w * 0.62f, h * 0.38f)
                    lineTo(w * 0.92f, h * 0.5f)
                    lineTo(w * 0.62f, h * 0.62f)
                    lineTo(w * 0.5f, h * 0.92f)
                    lineTo(w * 0.38f, h * 0.62f)
                    lineTo(w * 0.08f, h * 0.5f)
                    lineTo(w * 0.38f, h * 0.38f)
                    close()
                }
                drawPath(path = path, color = tint, style = stroke)
            }
            else -> Unit
        }
    }
}
