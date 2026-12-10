package com.purnapatro.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.purnapatro.app.domain.panchanga.*
import com.purnapatro.app.ui.theme.PatroColors

@Composable
fun DateConverterScreen() {
    val todayBs = remember { PanchangaEngine.getTodayBs() }
    val todayAd = remember { PanchangaEngine.getTodayAd() }

    var bsToAdMode by remember { mutableStateOf(true) }
    var yearInput by remember { mutableStateOf(todayBs.year.toString()) }
    var monthInput by remember { mutableIntStateOf(todayBs.month) }
    var dayInput by remember { mutableStateOf(todayBs.day.toString()) }

    var resultDetails by remember { mutableStateOf(PanchangaEngine.getPanchangaForBs(todayBs)) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    fun performConvert() {
        errorMsg = null
        val y = yearInput.toIntOrNull()
        val d = dayInput.toIntOrNull()
        if (y == null || d == null) {
            errorMsg = "कृपया सही वर्ष र दिन प्रविष्ट गर्नुहोस्।"
            return
        }
        if (bsToAdMode) {
            if (y !in PanchangaEngine.BS_MIN_YEAR..PanchangaEngine.BS_MAX_YEAR) {
                errorMsg = "BS वर्ष 2000 देखि 3000 भित्र हुनुपर्छ।"
                return
            }
            val maxD = PanchangaEngine.getBsMonthDays(y, monthInput)
            if (d !in 1..maxD) {
                errorMsg = "यस महिनामा दिन 1 देखि $maxD सम्म मात्र हुन्छ।"
                return
            }
            resultDetails = PanchangaEngine.getPanchangaForBs(BsDate(y, monthInput, d))
        } else {
            if (y !in 1943..2944) {
                errorMsg = "AD वर्ष 1943 देखि 2944 भित्र हुनुपर्छ।"
                return
            }
            val maxD = PanchangaEngine.daysInAdMonth(y, monthInput)
            if (d !in 1..maxD) {
                errorMsg = "यस AD महिनामा दिन 1 देखि $maxD सम्म मात्र हुन्छ।"
                return
            }
            val bs = PanchangaEngine.adToBs(AdDate(y, monthInput, d))
            resultDetails = PanchangaEngine.getPanchangaForBs(bs)
        }
    }

    val duration = remember(resultDetails) {
        PanchangaEngine.computeDurationBetween(resultDetails.ad, todayAd)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(PatroColors.CardBronze)
                .border(1.dp, PatroColors.GoldBorder, CircleShape)
                .padding(4.dp)
        ) {
            listOf(true to "BS → AD (वि.सं. बाट ई.सं.)", false to "AD → BS (ई.सं. बाट वि.सं.)").forEach { (mode, title) ->
                val active = bsToAdMode == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(if (active) PatroColors.SacredGold else Color.Transparent)
                        .clickable {
                            bsToAdMode = mode
                            errorMsg = null
                            if (mode) {
                                yearInput = todayBs.year.toString()
                                monthInput = todayBs.month
                                dayInput = todayBs.day.toString()
                            } else {
                                yearInput = todayAd.year.toString()
                                monthInput = todayAd.month
                                dayInput = todayAd.day.toString()
                            }
                        }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        color = if (active) PatroColors.AgedBronzeBottom else PatroColors.WarmCream,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(PatroColors.CardBronze)
                .border(1.dp, PatroColors.GoldBorder, RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (bsToAdMode) "वि.सं. मिति छान्नुहोस् (BS 2000–3000)" else "ई.सं. मिति छान्नुहोस् (AD 1943–2944)",
                color = PatroColors.SacredGold,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = yearInput,
                    onValueChange = { yearInput = it.filter(Char::isDigit).take(4) },
                    label = { Text("वर्ष (Year)", fontSize = 11.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = PatroColors.WarmCream,
                        unfocusedTextColor = PatroColors.WarmCream,
                        focusedBorderColor = PatroColors.SacredGold,
                        unfocusedBorderColor = PatroColors.GoldBorder
                    )
                )
                OutlinedTextField(
                    value = dayInput,
                    onValueChange = { dayInput = it.filter(Char::isDigit).take(2) },
                    label = { Text("गते/दिन (Day)", fontSize = 11.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(0.8f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = PatroColors.WarmCream,
                        unfocusedTextColor = PatroColors.WarmCream,
                        focusedBorderColor = PatroColors.SacredGold,
                        unfocusedBorderColor = PatroColors.GoldBorder
                    )
                )
            }

            val monthNames = if (bsToAdMode) PanchangaEngine.BS_MONTHS_NP else PanchangaEngine.AD_MONTHS_SHORT
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (r in 0 until 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (c in 0 until 6) {
                            val idx = r * 6 + c + 1
                            val sel = idx == monthInput
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (sel) PatroColors.SacredGold else Color(0x4D241705))
                                    .border(0.75.dp, PatroColors.GoldBorder, RoundedCornerShape(8.dp))
                                    .clickable { monthInput = idx }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = monthNames[idx - 1],
                                    color = if (sel) PatroColors.AgedBronzeBottom else PatroColors.WarmCream,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            if (errorMsg != null) {
                Text(text = errorMsg!!, color = PatroColors.ChoghadiyaBad, fontSize = 12.sp)
            }

            Button(
                onClick = { performConvert() },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PatroColors.SacredGold,
                    contentColor = PatroColors.AgedBronzeBottom
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Text("Convert (परिवर्तन गर्नुहोस्)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(PatroColors.CardBronze)
                .border(1.dp, PatroColors.GoldBorder, RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "परिणाम (Converted Result)",
                color = PatroColors.SacredGold,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "${PanchangaEngine.toDevanagari(resultDetails.bs.year)} ${PanchangaEngine.BS_MONTHS_NP[resultDetails.bs.month - 1]} ${PanchangaEngine.toDevanagari(resultDetails.bs.day)} (${resultDetails.weekdayNp})",
                color = PatroColors.WarmCream,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "${PanchangaEngine.AD_MONTHS_SHORT[resultDetails.ad.month - 1]} ${resultDetails.ad.day}, ${resultDetails.ad.year} (${resultDetails.weekdayEn})",
                color = PatroColors.SacredGold,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )

            HorizontalDivider(color = PatroColors.GoldBorder, thickness = 0.75.dp)

            ResultMetaRow("तिथि (Tithi)", "${resultDetails.pakshaNp} • ${resultDetails.tithiNp}")
            ResultMetaRow("नक्षत्र (Nakshatra)", "${resultDetails.nakshatraNp} (${resultDetails.nakshatraEn})")
            ResultMetaRow(
                if (duration.isFuture) "आजबाट बाँकी समय" else "आजसम्मको उमेर / अवधि",
                "${duration.years} वर्ष, ${duration.months} महिना, ${duration.days} दिन (${duration.totalDays} दिन)"
            )
        }
    }
}

@Composable
private fun ResultMetaRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = Color(0xCCE5B869), fontSize = 12.sp)
        Text(text = value, color = PatroColors.WarmCream, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
