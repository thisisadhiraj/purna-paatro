package com.purnapatro.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.purnapatro.app.data.holidays.InternationalDay
import com.purnapatro.app.data.holidays.NepaliHoliday
import com.purnapatro.app.data.holidays.NepaliHolidays
import com.purnapatro.app.domain.panchanga.*
import com.purnapatro.app.ui.components.BottomNavTab
import com.purnapatro.app.ui.theme.PatroColors

private val HOLIDAY_CRIMSON = Color(0xFFFF5252)
private const val LEGAL_URL = "https://sites.google.com/view/purnapatro/home"

@Composable
fun CalendarScreen(onNavigateTab: (BottomNavTab) -> Unit = {}) {
    val context = LocalContext.current
    val todayBs = remember { PanchangaEngine.getTodayBs() }
    var currentYear by remember { mutableIntStateOf(todayBs.year) }
    var currentMonth by remember { mutableIntStateOf(todayBs.month) }
    var selectedBs by remember { mutableStateOf(todayBs) }
    var showJumpDialog by remember { mutableStateOf(false) }

    val monthDays = remember(currentYear, currentMonth) {
        PanchangaEngine.getBsMonthDays(currentYear, currentMonth)
    }
    val firstDayWeekday = remember(currentYear, currentMonth) {
        PanchangaEngine.weekdayFromJd(PanchangaEngine.bsToJd(BsDate(currentYear, currentMonth, 1)))
    }
    val monthHeaderAdSpan = remember(currentYear, currentMonth, monthDays) {
        val startAd = PanchangaEngine.bsToAd(BsDate(currentYear, currentMonth, 1))
        val endAd = PanchangaEngine.bsToAd(BsDate(currentYear, currentMonth, monthDays))
        val m1 = PanchangaEngine.AD_MONTHS_SHORT[startAd.month - 1]
        val m2 = PanchangaEngine.AD_MONTHS_SHORT[endAd.month - 1]
        if (startAd.year == endAd.year) {
            if (m1 == m2) "$m1 ${startAd.year}" else "$m1/$m2 ${startAd.year}"
        } else {
            "$m1 ${startAd.year}/$m2 ${endAd.year}"
        }
    }

    val selectedDetails = remember(selectedBs) {
        PanchangaEngine.getPanchangaForBs(selectedBs)
    }
    val selectedHoliday = remember(selectedDetails) {
        NepaliHolidays.getHoliday(selectedDetails.bs, selectedDetails.ad)
    }
    val selectedInternationalDay = remember(selectedDetails) {
        NepaliHolidays.getInternationalDay(selectedDetails.ad)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
    ) {
        // TOP HALF (~42% height): Monthly Calendar Grid
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.42f)
                .clip(RoundedCornerShape(20.dp))
                .background(PatroColors.CardBronze)
                .border(1.dp, PatroColors.GoldBorder, RoundedCornerShape(20.dp))
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SmallNavArrow(
                    symbol = "‹",
                    enabled = !(currentYear == PanchangaEngine.BS_MIN_YEAR && currentMonth == 1),
                    onClick = {
                        if (currentMonth == 1) {
                            if (currentYear > PanchangaEngine.BS_MIN_YEAR) {
                                currentYear -= 1
                                currentMonth = 12
                            }
                        } else {
                            currentMonth -= 1
                        }
                    }
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showJumpDialog = true }
                        .padding(vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${PanchangaEngine.toDevanagari(currentYear)} ${PanchangaEngine.BS_MONTHS_NP[currentMonth - 1]} ▾",
                        color = PatroColors.WarmCream,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = monthHeaderAdSpan,
                        color = PatroColors.SacredGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(PatroColors.SacredGold)
                        .clickable {
                            currentYear = todayBs.year
                            currentMonth = todayBs.month
                            selectedBs = todayBs
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "आज",
                        color = PatroColors.AgedBronzeBottom,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                SmallNavArrow(
                    symbol = "›",
                    enabled = !(currentYear == PanchangaEngine.BS_MAX_YEAR && currentMonth == 12),
                    onClick = {
                        if (currentMonth == 12) {
                            if (currentYear < PanchangaEngine.BS_MAX_YEAR) {
                                currentYear += 1
                                currentMonth = 1
                            }
                        } else {
                            currentMonth += 1
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                PanchangaEngine.WEEKDAYS_NP_SHORT.forEachIndexed { idx, label ->
                    Text(
                        text = label,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (idx == 6) HOLIDAY_CRIMSON else PatroColors.SacredGold
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            val totalCells = firstDayWeekday + monthDays
            val rows = (totalCells + 6) / 7
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                for (r in 0 until rows) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        for (c in 0 until 7) {
                            val cellIndex = r * 7 + c
                            val dayNum = cellIndex - firstDayWeekday + 1
                            if (dayNum in 1..monthDays) {
                                val bs = BsDate(currentYear, currentMonth, dayNum)
                                val cellPanchanga = remember(bs) { PanchangaEngine.getPanchangaForBs(bs) }
                                val cellHoliday = remember(cellPanchanga) {
                                    NepaliHolidays.getHoliday(bs, cellPanchanga.ad)
                                }
                                val cellIntlDay = remember(cellPanchanga) {
                                    NepaliHolidays.getInternationalDay(cellPanchanga.ad)
                                }
                                val isSelected = bs == selectedBs
                                val isToday = bs == todayBs
                                val isSaturday = c == 6
                                val isRedHoliday = isSaturday || (cellHoliday?.isPublicHoliday == true)

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            when {
                                                isSelected -> PatroColors.SacredGold
                                                isToday -> Color(0x4DE5B869)
                                                cellHoliday?.isPublicHoliday == true -> Color(0x22D32F2F)
                                                else -> Color(0x33241705)
                                            }
                                        )
                                        .border(
                                            width = if (isToday && !isSelected) 1.dp else 0.5.dp,
                                            color = when {
                                                isToday || isSelected -> PatroColors.SacredGold
                                                cellHoliday?.isPublicHoliday == true -> Color(0x66FF5252)
                                                else -> Color(0x26E5B869)
                                            },
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { selectedBs = bs }
                                        .padding(2.dp)
                                ) {
                                    if (cellHoliday != null || cellIntlDay != null || cellPanchanga.isMajorParva) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(2.dp)
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        isSelected -> PatroColors.CrimsonTop
                                                        cellHoliday != null -> HOLIDAY_CRIMSON
                                                        cellIntlDay != null -> Color(0xFF64B5F6)
                                                        else -> PatroColors.SacredGold
                                                    }
                                                )
                                        )
                                    }

                                    Text(
                                        text = PanchangaEngine.toDevanagari(dayNum),
                                        color = when {
                                            isSelected -> PatroColors.AgedBronzeBottom
                                            isRedHoliday -> HOLIDAY_CRIMSON
                                            else -> PatroColors.WarmCream
                                        },
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.align(Alignment.Center)
                                    )

                                    Text(
                                        text = cellPanchanga.ad.day.toString(),
                                        color = if (isSelected) Color(0xB3241705) else Color(0xB3E5B869),
                                        fontSize = 8.sp,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(end = 2.dp)
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Smaller Floating Quick-Access Pills (ज्योतिष, बजार, समाचार) directly below Calendar & above Today's Day
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(
                BottomNavTab.JYOTISH,
                BottomNavTab.BAJAR,
                BottomNavTab.SAMACHAR
            ).forEach { targetTab ->
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(28.dp)
                        .clip(CircleShape)
                        .background(PatroColors.CardBronze)
                        .border(0.8.dp, PatroColors.GoldBorder, CircleShape)
                        .clickable { onNavigateTab(targetTab) }
                        .padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QuickServiceIcon(tab = targetTab, tint = PatroColors.SacredGold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = targetTab.labelNp,
                        color = PatroColors.WarmCream,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // BOTTOM HALF (~58% height): Scrollable Selected Day Holiday Banner, Panchanga & Choghadiya
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.58f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (selectedHoliday != null) {
                HolidayBannerCard(holiday = selectedHoliday)
            }
            if (selectedInternationalDay != null) {
                InternationalDayBannerCard(intlDay = selectedInternationalDay)
            }
            DayHeaderCard(details = selectedDetails)
            CompletePanchangaCard(details = selectedDetails)
            ChoghadiyaCard(details = selectedDetails, isToday = selectedBs == todayBs)

            // Home Screen Bottom Footer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                HorizontalDivider(color = PatroColors.GoldBorder, thickness = 0.5.dp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Made with ❤️ by InfoGiant",
                    color = PatroColors.WarmCream,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Privacy Policy",
                        color = PatroColors.SacredGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(LEGAL_URL)))
                            }
                        }
                    )
                    Text("•", color = Color(0x88E5B869), fontSize = 12.sp)
                    Text(
                        text = "Terms of Use",
                        color = PatroColors.SacredGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(LEGAL_URL)))
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(74.dp)) // Clearance for floating bottom bar
        }
    }

    if (showJumpDialog) {
        YearMonthJumpDialog(
            initialYear = currentYear,
            initialMonth = currentMonth,
            onDismiss = { showJumpDialog = false },
            onSelect = { y, m ->
                currentYear = y
                currentMonth = m
                val maxD = PanchangaEngine.getBsMonthDays(y, m)
                selectedBs = BsDate(y, m, selectedBs.day.coerceAtMost(maxD))
                showJumpDialog = false
            }
        )
    }
}

@Composable
private fun HolidayBannerCard(holiday: NepaliHoliday) {
    val accent = if (holiday.isPublicHoliday) Color(0xFFD32F2F) else PatroColors.TempleMiddle
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(accent.copy(alpha = 0.28f))
            .border(1.2.dp, HOLIDAY_CRIMSON.copy(alpha = 0.75f), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (holiday.isPublicHoliday) "सार्वजनिक बिदा / पर्व (Holiday)" else "पर्व / दिवस (Observance)",
                color = HOLIDAY_CRIMSON,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = holiday.nameNp,
                color = PatroColors.WarmCream,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = holiday.nameEn,
                color = Color(0xDDE5B869),
                fontSize = 11.sp
            )
        }
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(accent)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = if (holiday.isPublicHoliday) "बिदा" else "विशेष",
                color = PatroColors.WarmCream,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun InternationalDayBannerCard(intlDay: InternationalDay) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x331565C0))
            .border(1.dp, Color(0xFF64B5F6).copy(alpha = 0.65f), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "अन्तर्राष्ट्रिय दिवस (International Day)",
                color = Color(0xFF90CAF9),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = intlDay.nameNp,
                color = PatroColors.WarmCream,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = intlDay.nameEn,
                color = Color(0xDDE5B869),
                fontSize = 11.sp
            )
        }
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color(0xFF1976D2))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = "दिवस",
                color = PatroColors.WarmCream,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SmallNavArrow(symbol: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(Color(0x4D241705))
            .border(1.dp, PatroColors.GoldBorder, CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            color = if (enabled) PatroColors.SacredGold else Color(0x55E5B869),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun DayHeaderCard(details: PanchangaDetails) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(PatroColors.CardBronze)
            .border(1.dp, PatroColors.GoldBorder, RoundedCornerShape(18.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "गते ${PanchangaEngine.toDevanagari(details.bs.day)} ${PanchangaEngine.BS_MONTHS_NP[details.bs.month - 1]} ${PanchangaEngine.toDevanagari(details.bs.year)} • ${details.weekdayNp}",
                    color = PatroColors.WarmCream,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "तारीख: ${PanchangaEngine.AD_MONTHS_SHORT[details.ad.month - 1]} ${details.ad.day}, ${details.ad.year} (${details.weekdayEn}) • ने.सं. ${PanchangaEngine.toDevanagari(details.nepalSambat)}",
                    color = PatroColors.SacredGold,
                    fontSize = 12.sp
                )
            }
            if (details.parvaLabelNp != null) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(PatroColors.VermilionAccent)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = details.parvaLabelNp,
                        color = PatroColors.WarmCream,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${details.pakshaNp} • ${details.tithiNp} (${details.tithiGhadiPala} • ${details.tithiEndTime} सम्म)",
            color = PatroColors.WarmCream,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun CompletePanchangaCard(details: PanchangaDetails) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(PatroColors.CardBronze)
            .border(1.dp, PatroColors.GoldBorder, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "विस्तृत पञ्चाङ्ग तालिका (Traditional Nepali Patro)",
            color = PatroColors.SacredGold,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        HorizontalDivider(color = PatroColors.GoldBorder, thickness = 0.6.dp)
        PanchangaRow("गते / बार", "${PanchangaEngine.toDevanagari(details.bs.day)} ${PanchangaEngine.BS_MONTHS_NP[details.bs.month - 1]} (${details.weekdayNp})")
        PanchangaRow("तारीख (AD)", "${PanchangaEngine.AD_MONTHS_SHORT[details.ad.month - 1]} ${details.ad.day}, ${details.ad.year}")
        PanchangaRow("पक्ष र तिथि", "${details.pakshaNp} • ${details.tithiNp}")
        PanchangaRow("तिथि अवधि", "${details.tithiGhadiPala} (${details.tithiEndTime} बजेसम्म)")
        PanchangaRow("नक्षत्र", "${details.nakshatraNp} — ${details.nakshatraGhadiPala} (${details.nakshatraEndTime} सम्म)")
        PanchangaRow("योग", "${details.yogaNp} — ${details.yogaGhadiPala} (${details.yogaEndTime} सम्म)")
        PanchangaRow("करण १ / करण २", "${details.karana1Np} (${details.karana1GhadiPala}) / ${details.karana2Np} (${details.karana2GhadiPala})")
        PanchangaRow("आनन्दादि योग", details.anandadiYogaNp)
        PanchangaRow("चन्द्र राशि", details.chandraRashiDetailNp)
        PanchangaRow("सूर्य राशि / लग्न", "${details.suryaRashiNp} संक्रान्ति • ${details.lagnaNp} लग्न")
        PanchangaRow("दिनमान (Day Length)", details.dinamaanNp)
        PanchangaRow("सूर्योदय / सूर्यास्त", "${details.sunrise}  /  ${details.sunset}")
        PanchangaRow("राहु काल (Rahu Kaal)", details.rahuKaal, valueColor = HOLIDAY_CRIMSON)
        PanchangaRow("व्रतपर्व एवं भद्रा", details.vratParvaSummaryNp)
    }
}

@Composable
private fun PanchangaRow(
    label: String,
    value: String,
    valueColor: Color = PatroColors.WarmCream
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            color = Color(0xCCE5B869),
            fontSize = 12.sp,
            modifier = Modifier.weight(0.40f)
        )
        Text(
            text = value,
            color = valueColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.60f)
        )
    }
}

@Composable
private fun ChoghadiyaCard(details: PanchangaDetails, isToday: Boolean) {
    var showDay by remember { mutableStateOf(true) }
    val slots = if (showDay) details.dayChoghadiya else details.nightChoghadiya

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(PatroColors.CardBronze)
            .border(1.dp, PatroColors.GoldBorder, RoundedCornerShape(18.dp))
            .padding(14.dp)
    ) {
        if (isToday && details.currentChoghadiya != null) {
            val active = details.currentChoghadiya
            val badgeColor = when (active.quality) {
                ChoghadiyaQuality.GOOD -> PatroColors.ChoghadiyaGood
                ChoghadiyaQuality.NEUTRAL -> PatroColors.ChoghadiyaChar
                ChoghadiyaQuality.BAD -> PatroColors.ChoghadiyaBad
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(badgeColor.copy(alpha = 0.16f))
                    .border(1.dp, badgeColor.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "अहिले: ${active.nameNp} (${active.nameEn}) • ${active.qualityLabelNp}",
                    color = badgeColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${active.startTime}–${active.endTime}",
                    color = PatroColors.WarmCream,
                    fontSize = 11.sp
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "चौघडिया मुहूर्त (Choghadiya)",
                color = PatroColors.SacredGold,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0x66241705))
                    .border(1.dp, PatroColors.GoldBorder, CircleShape)
                    .padding(2.dp)
            ) {
                listOf(true to "दिन (Day)", false to "रात (Night)").forEach { (isDayBtn, title) ->
                    val activeBtn = showDay == isDayBtn
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (activeBtn) PatroColors.SacredGold else Color.Transparent)
                            .clickable { showDay = isDayBtn }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = title,
                            color = if (activeBtn) PatroColors.AgedBronzeBottom else PatroColors.WarmCream,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (rowIdx in 0 until 4) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (colIdx in 0 until 2) {
                        val slot = slots[rowIdx * 2 + colIdx]
                        val qColor = when (slot.quality) {
                            ChoghadiyaQuality.GOOD -> PatroColors.ChoghadiyaGood
                            ChoghadiyaQuality.NEUTRAL -> PatroColors.ChoghadiyaChar
                            ChoghadiyaQuality.BAD -> PatroColors.ChoghadiyaBad
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (slot.isCurrent) qColor.copy(alpha = 0.22f)
                                    else Color(0x4D241705)
                                )
                                .border(
                                    width = if (slot.isCurrent) 1.5.dp else 0.75.dp,
                                    color = if (slot.isCurrent) qColor else PatroColors.GoldBorder,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${slot.nameNp} (${slot.nameEn})",
                                    color = PatroColors.WarmCream,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = slot.qualityLabelNp,
                                    color = qColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${slot.startTime} – ${slot.endTime}",
                                color = Color(0xCCE5B869),
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun YearMonthJumpDialog(
    initialYear: Int,
    initialMonth: Int,
    onDismiss: () -> Unit,
    onSelect: (Int, Int) -> Unit
) {
    var pickedYear by remember { mutableIntStateOf(initialYear) }
    var pickedMonth by remember { mutableIntStateOf(initialMonth) }
    val years = remember { (PanchangaEngine.BS_MIN_YEAR..PanchangaEngine.BS_MAX_YEAR).toList() }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(PatroColors.CardBronzeSolid)
                .border(1.5.dp, PatroColors.SacredGold, RoundedCornerShape(22.dp))
                .padding(16.dp)
        ) {
            Text(
                text = "१००० वर्ष द्रुत छनोट (BS 2000–3000)",
                color = PatroColors.SacredGold,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))

            Text("वर्ष (Year BS):", color = PatroColors.WarmCream, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(6.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(years) { y ->
                    val sel = y == pickedYear
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) PatroColors.SacredGold else Color(0x66241705))
                            .border(0.75.dp, PatroColors.GoldBorder, RoundedCornerShape(8.dp))
                            .clickable { pickedYear = y }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = PanchangaEngine.toDevanagari(y),
                            color = if (sel) PatroColors.AgedBronzeBottom else PatroColors.WarmCream,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text("महिना (Month):", color = PatroColors.WarmCream, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(6.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items((1..12).toList()) { m ->
                    val sel = m == pickedMonth
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) PatroColors.SacredGold else Color(0x66241705))
                            .border(0.75.dp, PatroColors.GoldBorder, RoundedCornerShape(8.dp))
                            .clickable { pickedMonth = m }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = PanchangaEngine.BS_MONTHS_NP[m - 1],
                            color = if (sel) PatroColors.AgedBronzeBottom else PatroColors.WarmCream,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) {
                    Text("रद्द", color = PatroColors.WarmCream)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { onSelect(pickedYear, pickedMonth) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PatroColors.SacredGold,
                        contentColor = PatroColors.AgedBronzeBottom
                    )
                ) {
                    Text("जानुहोस्", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun QuickServiceIcon(tab: BottomNavTab, tint: Color) {
    Canvas(modifier = Modifier.size(12.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        when (tab) {
            BottomNavTab.JYOTISH -> {
                drawRect(
                    color = tint,
                    topLeft = Offset(w * 0.08f, h * 0.08f),
                    size = Size(w * 0.84f, h * 0.84f),
                    style = stroke
                )
                val diamond = Path().apply {
                    moveTo(w * 0.5f, h * 0.08f)
                    lineTo(w * 0.92f, h * 0.5f)
                    lineTo(w * 0.5f, h * 0.92f)
                    lineTo(w * 0.08f, h * 0.5f)
                    close()
                }
                drawPath(path = diamond, color = tint, style = stroke)
            }
            BottomNavTab.BAJAR -> {
                val trend = Path().apply {
                    moveTo(w * 0.1f, h * 0.72f)
                    lineTo(w * 0.38f, h * 0.45f)
                    lineTo(w * 0.58f, h * 0.6f)
                    lineTo(w * 0.9f, h * 0.24f)
                }
                drawPath(path = trend, color = tint, style = stroke)
                drawLine(tint, Offset(w * 0.68f, h * 0.24f), Offset(w * 0.9f, h * 0.24f), stroke.width)
                drawLine(tint, Offset(w * 0.9f, h * 0.24f), Offset(w * 0.9f, h * 0.46f), stroke.width)
            }
            BottomNavTab.SAMACHAR -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.1f, h * 0.14f),
                    size = Size(w * 0.8f, h * 0.72f),
                    cornerRadius = CornerRadius(2.dp.toPx()),
                    style = stroke
                )
                drawLine(tint, Offset(w * 0.26f, h * 0.4f), Offset(w * 0.74f, h * 0.4f), stroke.width)
                drawLine(tint, Offset(w * 0.26f, h * 0.62f), Offset(w * 0.6f, h * 0.62f), stroke.width)
            }
            else -> Unit
        }
    }
}
