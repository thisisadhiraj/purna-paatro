package com.purnapatro.app.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint as AndroidPaint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.purnapatro.app.R
import com.purnapatro.app.data.jyotish.NepalDistrict
import com.purnapatro.app.data.jyotish.NepalDistricts
import com.purnapatro.app.domain.jyotish.JyotishEngine
import com.purnapatro.app.domain.jyotish.KundaliReport
import com.purnapatro.app.domain.panchanga.PanchangaEngine
import com.purnapatro.app.ui.theme.PatroColors
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

private const val KUNDALI_PREFS = "purna_patro_saved_kundalis"
private const val KUNDALI_KEY = "entries"

private data class SavedKundaliEntry(
    val id: String,
    val fullName: String,
    val isBsInput: Boolean,
    val year: Int,
    val month: Int,
    val day: Int,
    val hour12: Int,
    val minute: Int,
    val isPm: Boolean,
    val placeLabel: String,
    val lat: Double,
    val lon: Double,
    val birthBsFormatted: String,
    val birthTimeFormatted: String,
    val lagnaNp: String,
    val chandraRashiNp: String,
    val nakshatraNp: String
)

private fun loadSavedKundalis(context: Context): List<SavedKundaliEntry> {
    return runCatching {
        val raw = context.getSharedPreferences(KUNDALI_PREFS, Context.MODE_PRIVATE)
            .getString(KUNDALI_KEY, null) ?: return emptyList()
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            SavedKundaliEntry(
                id = o.optString("id", "$i"),
                fullName = o.optString("fullName", "सम्मानित जातक"),
                isBsInput = o.optBoolean("isBsInput", true),
                year = o.optInt("year", 2055),
                month = o.optInt("month", 1),
                day = o.optInt("day", 15),
                hour12 = o.optInt("hour12", 7),
                minute = o.optInt("minute", 30),
                isPm = o.optBoolean("isPm", false),
                placeLabel = o.optString("placeLabel", "काठमाडौं (Kathmandu)"),
                lat = o.optDouble("lat", 27.7172),
                lon = o.optDouble("lon", 85.3240),
                birthBsFormatted = o.optString("birthBsFormatted", ""),
                birthTimeFormatted = o.optString("birthTimeFormatted", ""),
                lagnaNp = o.optString("lagnaNp", ""),
                chandraRashiNp = o.optString("chandraRashiNp", ""),
                nakshatraNp = o.optString("nakshatraNp", "")
            )
        }
    }.getOrElse { emptyList() }
}

private fun persistSavedKundalis(context: Context, entries: List<SavedKundaliEntry>) {
    val arr = JSONArray()
    entries.forEach { e ->
        arr.put(
            JSONObject().apply {
                put("id", e.id)
                put("fullName", e.fullName)
                put("isBsInput", e.isBsInput)
                put("year", e.year)
                put("month", e.month)
                put("day", e.day)
                put("hour12", e.hour12)
                put("minute", e.minute)
                put("isPm", e.isPm)
                put("placeLabel", e.placeLabel)
                put("lat", e.lat)
                put("lon", e.lon)
                put("birthBsFormatted", e.birthBsFormatted)
                put("birthTimeFormatted", e.birthTimeFormatted)
                put("lagnaNp", e.lagnaNp)
                put("chandraRashiNp", e.chandraRashiNp)
                put("nakshatraNp", e.nakshatraNp)
            }
        )
    }
    context.getSharedPreferences(KUNDALI_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(KUNDALI_KEY, arr.toString())
        .apply()
}

@Composable
fun JyotishScreen() {
    val context = LocalContext.current

    var fullName by remember { mutableStateOf("") }
    var isBsInput by remember { mutableStateOf(true) }
    var yearStr by remember { mutableStateOf("2055") }
    var monthIdx by remember { mutableIntStateOf(1) }
    var dayStr by remember { mutableStateOf("15") }
    var hour12 by remember { mutableIntStateOf(7) }
    var minuteStr by remember { mutableStateOf("30") }
    var isPm by remember { mutableStateOf(false) }

    var selectedDistrict by remember { mutableStateOf(NepalDistricts.ALL_77.first()) }
    var showDistrictDialog by remember { mutableStateOf(false) }
    var useManualCoords by remember { mutableStateOf(false) }
    var manualLatStr by remember { mutableStateOf("27.7172") }
    var manualLonStr by remember { mutableStateOf("85.3240") }

    var savedKundalis by remember { mutableStateOf(loadSavedKundalis(context)) }
    var report by remember { mutableStateOf<KundaliReport?>(null) }

    if (report == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (savedKundalis.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(PatroColors.CardBronze)
                        .border(1.dp, PatroColors.GoldBorder, RoundedCornerShape(20.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "सुरक्षित गरिएका कुण्डलीहरू (${PanchangaEngine.toDevanagari(savedKundalis.size)})",
                            color = PatroColors.SacredGold,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "खोल्न ट्याप गर्नुहोस्",
                            color = Color(0xBBF8F1E5),
                            fontSize = 11.sp
                        )
                    }
                    savedKundalis.forEach { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x66241705))
                                .border(0.8.dp, PatroColors.GoldBorder, RoundedCornerShape(12.dp))
                                .clickable {
                                    report = JyotishEngine.generateKundaliReport(
                                        fullName = entry.fullName,
                                        isBsInput = entry.isBsInput,
                                        year = entry.year,
                                        month = entry.month,
                                        day = entry.day,
                                        hour12 = entry.hour12,
                                        minute = entry.minute,
                                        isPm = entry.isPm,
                                        placeLabel = entry.placeLabel,
                                        lat = entry.lat,
                                        lon = entry.lon
                                    )
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.fullName,
                                    color = PatroColors.WarmCream,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${entry.birthBsFormatted} • ${entry.birthTimeFormatted}",
                                    color = PatroColors.SacredGold,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = "${entry.lagnaNp} लग्न • ${entry.chandraRashiNp} राशि • ${entry.nakshatraNp}",
                                    color = Color(0xCCF8F1E5),
                                    fontSize = 11.sp
                                )
                            }
                            Text(
                                text = "✕",
                                color = Color(0xFFEF5350),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        val updated = savedKundalis.filterNot { it.id == entry.id }
                                        savedKundalis = updated
                                        persistSavedKundalis(context, updated)
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Birth Input Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(PatroColors.CardBronze)
                    .border(1.dp, PatroColors.GoldBorder, RoundedCornerShape(20.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.lord_ganesh),
                        contentDescription = "Lord Ganesh",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, PatroColors.SacredGold, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "वैदिक ज्योतिष तथा जन्म कुण्डली",
                            color = PatroColors.WarmCream,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "श्री गणेशाय नमः • जन्म विवरण प्रविष्ट गर्नुहोस्",
                            color = PatroColors.SacredGold,
                            fontSize = 12.sp
                        )
                    }
                }

                HorizontalDivider(color = PatroColors.GoldBorder, thickness = 0.6.dp)

                // Full Name
                Text("पूरा नाम (Full Name)", color = PatroColors.SacredGold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    placeholder = { Text("उदा. श्री रामप्रसाद शर्मा", color = Color(0x88F8F1E5), fontSize = 13.sp) },
                    singleLine = true,
                    colors = jyotishFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                // BS / AD Toggle
                Text("जन्म मिति प्रणाली (Calendar)", color = PatroColors.SacredGold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(Color(0x66241705))
                        .border(1.dp, PatroColors.GoldBorder, CircleShape)
                        .padding(3.dp)
                ) {
                    listOf(true to "वि.सं. (BS)", false to "ई.सं. (AD)").forEach { (bsFlag, label) ->
                        val active = isBsInput == bsFlag
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (active) PatroColors.SacredGold else Color.Transparent)
                                .clickable {
                                    if (isBsInput != bsFlag) {
                                        isBsInput = bsFlag
                                        yearStr = if (bsFlag) "2055" else "1998"
                                    }
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (active) PatroColors.AgedBronzeBottom else PatroColors.WarmCream,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Year, Month, Day
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (isBsInput) "वर्ष (BS)" else "Year (AD)", color = PatroColors.SacredGold, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = yearStr,
                            onValueChange = { if (it.length <= 4) yearStr = it.filter(Char::isDigit) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = jyotishFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    var monthDropdown by remember { mutableStateOf(false) }
                    Column(modifier = Modifier.weight(1.25f)) {
                        Text("महिना (Month)", color = PatroColors.SacredGold, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Box {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0x55241705))
                                    .border(1.dp, PatroColors.GoldBorder, RoundedCornerShape(8.dp))
                                    .clickable { monthDropdown = true }
                                    .padding(horizontal = 10.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                val mName = if (isBsInput) {
                                    PanchangaEngine.BS_MONTHS_NP[monthIdx - 1]
                                } else {
                                    PanchangaEngine.AD_MONTHS_SHORT[monthIdx - 1]
                                }
                                Text(text = "$mName ▾", color = PatroColors.WarmCream, fontSize = 13.sp, maxLines = 1)
                            }
                            DropdownMenu(
                                expanded = monthDropdown,
                                onDismissRequest = { monthDropdown = false },
                                modifier = Modifier.background(PatroColors.CardBronzeSolid)
                            ) {
                                (1..12).forEach { m ->
                                    val label = if (isBsInput) {
                                        "${PanchangaEngine.BS_MONTHS_NP[m - 1]} (${PanchangaEngine.BS_MONTHS_EN[m - 1]})"
                                    } else {
                                        PanchangaEngine.AD_MONTHS_SHORT[m - 1]
                                    }
                                    DropdownMenuItem(
                                        text = { Text(label, color = PatroColors.WarmCream, fontSize = 13.sp) },
                                        onClick = {
                                            monthIdx = m
                                            monthDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(0.75f)) {
                        Text("गते / Day", color = PatroColors.SacredGold, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = dayStr,
                            onValueChange = { if (it.length <= 2) dayStr = it.filter(Char::isDigit) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = jyotishFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Time of Birth
                Text("जन्म समय (Time of Birth)", color = PatroColors.SacredGold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    var hourMenu by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0x55241705))
                                .border(1.dp, PatroColors.GoldBorder, RoundedCornerShape(8.dp))
                                .clickable { hourMenu = true }
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text("${hour12.toString().padStart(2, '0')} घण्टा ▾", color = PatroColors.WarmCream, fontSize = 13.sp)
                        }
                        DropdownMenu(
                            expanded = hourMenu,
                            onDismissRequest = { hourMenu = false },
                            modifier = Modifier.background(PatroColors.CardBronzeSolid)
                        ) {
                            (1..12).forEach { h ->
                                DropdownMenuItem(
                                    text = { Text("${h.toString().padStart(2, '0')}", color = PatroColors.WarmCream) },
                                    onClick = {
                                        hour12 = h
                                        hourMenu = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = minuteStr,
                        onValueChange = { if (it.length <= 2) minuteStr = it.filter(Char::isDigit) },
                        label = { Text("मिनेट", color = PatroColors.SacredGold, fontSize = 10.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = jyotishFieldColors(),
                        modifier = Modifier.weight(1f)
                    )

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(CircleShape)
                            .background(Color(0x66241705))
                            .border(1.dp, PatroColors.GoldBorder, CircleShape)
                            .padding(3.dp)
                    ) {
                        listOf(false to "AM", true to "PM").forEach { (pmVal, txt) ->
                            val sel = isPm == pmVal
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(if (sel) PatroColors.SacredGold else Color.Transparent)
                                    .clickable { isPm = pmVal },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = txt,
                                    color = if (sel) PatroColors.AgedBronzeBottom else PatroColors.WarmCream,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Birth Place (77 Districts + Manual Coordinates Toggle)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("जन्म स्थान (७७ जिल्ला)", color = PatroColors.SacredGold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = if (useManualCoords) "जिल्ला छान्नुहोस्" else "म्यानुअल Lat/Lon?",
                        color = PatroColors.SacredGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0x33E5B869))
                            .clickable { useManualCoords = !useManualCoords }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                if (!useManualCoords) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x55241705))
                            .border(1.dp, PatroColors.GoldBorder, RoundedCornerShape(12.dp))
                            .clickable { showDistrictDialog = true }
                            .padding(horizontal = 14.dp, vertical = 13.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${selectedDistrict.nameNp} (${selectedDistrict.nameEn})",
                                    color = PatroColors.WarmCream,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = String.format("%.4f° N, %.4f° E", selectedDistrict.lat, selectedDistrict.lon),
                                    color = PatroColors.SacredGold,
                                    fontSize = 11.sp
                                )
                            }
                            Text("छान्नुहोस् ▾", color = PatroColors.SacredGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = manualLatStr,
                            onValueChange = { manualLatStr = it },
                            label = { Text("Latitude (°N)", color = PatroColors.SacredGold, fontSize = 11.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = jyotishFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = manualLonStr,
                            onValueChange = { manualLonStr = it },
                            label = { Text("Longitude (°E)", color = PatroColors.SacredGold, fontSize = 11.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = jyotishFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        val y = yearStr.toIntOrNull() ?: if (isBsInput) 2055 else 1998
                        val clampedY = if (isBsInput) {
                            y.coerceIn(PanchangaEngine.BS_MIN_YEAR, PanchangaEngine.BS_MAX_YEAR)
                        } else {
                            y.coerceIn(1944, 2943)
                        }
                        val maxDays = if (isBsInput) PanchangaEngine.getBsMonthDays(clampedY, monthIdx) else 31
                        val d = (dayStr.toIntOrNull() ?: 15).coerceIn(1, maxDays)
                        val m = (minuteStr.toIntOrNull() ?: 0).coerceIn(0, 59)
                        val lat = if (useManualCoords) manualLatStr.toDoubleOrNull() ?: 27.7172 else selectedDistrict.lat
                        val lon = if (useManualCoords) manualLonStr.toDoubleOrNull() ?: 85.3240 else selectedDistrict.lon
                        val placeLabel = if (useManualCoords) {
                            String.format("कस्टम स्थान (%.2f°N, %.2f°E)", lat, lon)
                        } else {
                            "${selectedDistrict.nameNp} (${selectedDistrict.nameEn})"
                        }

                        val resolvedName = fullName.trim().ifEmpty { "सम्मानित जातक" }
                        val generated = JyotishEngine.generateKundaliReport(
                            fullName = resolvedName,
                            isBsInput = isBsInput,
                            year = clampedY,
                            month = monthIdx,
                            day = d,
                            hour12 = hour12,
                            minute = m,
                            isPm = isPm,
                            placeLabel = placeLabel,
                            lat = lat,
                            lon = lon
                        )
                        val entry = SavedKundaliEntry(
                            id = "${System.currentTimeMillis()}-${savedKundalis.size}",
                            fullName = resolvedName,
                            isBsInput = isBsInput,
                            year = clampedY,
                            month = monthIdx,
                            day = d,
                            hour12 = hour12,
                            minute = m,
                            isPm = isPm,
                            placeLabel = placeLabel,
                            lat = lat,
                            lon = lon,
                            birthBsFormatted = generated.birthBsFormatted,
                            birthTimeFormatted = generated.birthTimeFormatted,
                            lagnaNp = generated.lagnaNp,
                            chandraRashiNp = generated.chandraRashiNp,
                            nakshatraNp = generated.nakshatraNp
                        )
                        val updated = listOf(entry) + savedKundalis
                        savedKundalis = updated
                        persistSavedKundalis(context, updated)
                        report = generated
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PatroColors.SacredGold,
                        contentColor = PatroColors.AgedBronzeBottom
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = "कुण्डली तथा फलित तयार पार्नुहोस्",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(74.dp))
        }
    } else {
        val k = report!!
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Lord Ganesh Top Header Banner
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(PatroColors.CardBronze)
                    .border(1.2.dp, PatroColors.SacredGold, RoundedCornerShape(20.dp))
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.lord_ganesh),
                    contentDescription = "Lord Ganesh",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(104.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(2.dp, PatroColors.SacredGold, RoundedCornerShape(18.dp))
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "॥ श्री गणेशाय नमः ॥",
                    color = PatroColors.SacredGold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${k.fullName} — जन्म कुण्डली विश्लेषण",
                    color = PatroColors.WarmCream,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "जन्म: ${k.birthBsFormatted} (${k.birthAdFormatted}) • ${k.birthTimeFormatted}",
                    color = Color(0xDDE5B869),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "स्थान: ${k.birthPlaceLabel} (${k.coordinatesLabel})",
                    color = Color(0xBBF8F1E5),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { report = null },
                        shape = CircleShape,
                        border = androidx.compose.foundation.BorderStroke(1.dp, PatroColors.SacredGold),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("सुरक्षित सूची / नयाँ", color = PatroColors.WarmCream, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = { shareKundaliPdf(context, k) },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PatroColors.SacredGold,
                            contentColor = PatroColors.AgedBronzeBottom
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Share / Save PDF", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Key Panchanga Identity Pills
            JyotishSectionCard(title = "१. लग्न, चन्द्र राशि तथा जन्म नक्षत्र") {
                KeyValueRow("लग्न (Ascendant)", "${k.lagnaNp} (${k.lagnaEn})")
                KeyValueRow("चन्द्र राशि (Moon Sign)", "${k.chandraRashiNp} (${k.chandraRashiEn})")
                KeyValueRow("सूर्य राशि (Sun Sign)", k.suryaRashiNp)
                KeyValueRow("जन्म नक्षत्र / पाद", "${k.nakshatraNp} (${k.nakshatraEn}) — पाद ${PanchangaEngine.toDevanagari(k.nakshatraPada)}")
            }

            // North-Indian Diamond Lagna Kundali Chart
            JyotishSectionCard(title = "२. उत्तर-भारतीय लग्न कुण्डली चक्र (Lagna Kundali)") {
                NorthIndianKundaliCanvas(
                    lagnaIdx = k.lagnaIdx,
                    housePlanets = k.housePlanets,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "संकेत: सू=सूर्य, चं=चन्द्र, मं=मंगल, बु=बुध, बृ=बृहस्पति, शु=शुक्र, श=शनि, रा=राहु, के=केतु",
                    color = Color(0xCCE5B869),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Section 3: Lucky Objects, Days & 7-Day Dress Colors
            JyotishSectionCard(title = "३. शुभ वस्तु, बार र ७ दिने वस्त्र तालिका") {
                Text("शुभ वस्तु:", color = PatroColors.SacredGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(k.luckyObjectsNp, color = PatroColors.WarmCream, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text("शुभ बार र अंक:", color = PatroColors.SacredGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(k.luckyNumbersDaysNp, color = PatroColors.WarmCream, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text("साप्ताहिक शुभ वस्त्र रङ (7-Day Dress Color Chart):", color = PatroColors.SacredGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                k.dailyDressColors.forEach { dc ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x44241705))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(Color(dc.swatchHex))
                                .border(1.dp, PatroColors.SacredGold, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = dc.dayNp,
                            color = PatroColors.SacredGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(68.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(dc.colorNp, color = PatroColors.WarmCream, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text(dc.benefitNp, color = Color(0xBBF8F1E5), fontSize = 11.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }

            // Section 4: Preventive & Constructive Guidance (Never scary)
            JyotishSectionCard(title = "४. वर्जित र सकारात्मक सावधानी (Preventive Guidance)") {
                k.preventiveGuidanceNp.forEachIndexed { idx, line ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text("${PanchangaEngine.toDevanagari(idx + 1)}. ", color = PatroColors.SacredGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(line, color = PatroColors.WarmCream, fontSize = 12.sp, lineHeight = 18.sp)
                    }
                }
            }

            // Section 5: Current Dasha & Graha Doshas
            JyotishSectionCard(title = "५. वर्तमान दशा र ग्रह सन्तुलन (Dasha & Dosha)") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x44241705))
                        .border(0.8.dp, PatroColors.GoldBorder, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${k.currentDasha.mahadashaNp} • ${k.currentDasha.antardashaNp}",
                        color = PatroColors.SacredGold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("अवधि: ${k.currentDasha.periodLabelNp}", color = PatroColors.WarmCream, fontSize = 12.sp)
                    Text("प्रभावित क्षेत्र: ${k.currentDasha.affectedPhaseNp}", color = Color(0xDDF8F1E5), fontSize = 12.sp)
                    Text("सकारात्मक उपाय: ${k.currentDasha.actionNp}", color = Color(0xDDF8F1E5), fontSize = 12.sp)
                    Text("मन्त्र: ${k.currentDasha.remedyMantraNp}", color = PatroColors.ChoghadiyaGood, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(6.dp))

                k.grahaDoshas.forEach { dosha ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x44241705))
                            .border(0.8.dp, PatroColors.GoldBorder, RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(dosha.titleNp, color = PatroColors.SacredGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("स्थिति: ${dosha.statusNp}", color = PatroColors.WarmCream, fontSize = 12.sp)
                        Text("समयावधि: ${dosha.durationNp}", color = Color(0xDDF8F1E5), fontSize = 12.sp)
                        Text("प्रभावित पक्ष: ${dosha.affectedPhaseNp}", color = Color(0xDDF8F1E5), fontSize = 12.sp)
                        Text("सल्लाह: ${dosha.guidanceNp}", color = Color(0xDDF8F1E5), fontSize = 12.sp)
                        Text("शान्ति उपाय: ${dosha.mantraRemedyNp}", color = PatroColors.ChoghadiyaGood, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            // Section 6: Gemstone Wearing Ritual
            JyotishSectionCard(title = "६. रत्न धारण तथा प्राण-प्रतिष्ठा विधि") {
                KeyValueRow("उपयुक्त रत्न", k.gemstoneGuide.stoneNp)
                KeyValueRow("तौल (रत्ती/क्यारेट)", k.gemstoneGuide.weightRattiCarat)
                KeyValueRow("धातु (Metal)", k.gemstoneGuide.metalNp)
                KeyValueRow("औंला र वार", k.gemstoneGuide.fingerAndDayNp)
                Spacer(modifier = Modifier.height(4.dp))
                Text("शुद्धीकरण र धारण विधि:", color = PatroColors.SacredGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                k.gemstoneGuide.purificationStepsNp.forEach { step ->
                    Text(step, color = PatroColors.WarmCream, fontSize = 12.sp, lineHeight = 18.sp)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("धारण मन्त्र: ${k.gemstoneGuide.mantraNp}", color = PatroColors.ChoghadiyaGood, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            // Section 7: Career, Ishta Devata, Marriage & Children
            JyotishSectionCard(title = "७. कार्यक्षेत्र, इष्टदेव, विवाह र सन्तान") {
                KeyValueRow("उपयुक्त कार्यक्षेत्र", k.careerNp)
                KeyValueRow("इष्टदेवता", k.ishtaDevataNp)
                KeyValueRow("विवाह एवं दाम्पत्य", k.marriageWindowNp)
                KeyValueRow("सन्तान योग", k.childrenIndicationNp)
            }

            Spacer(modifier = Modifier.height(74.dp))
        }
    }

    if (showDistrictDialog) {
        DistrictPickerDialog(
            selected = selectedDistrict,
            onDismiss = { showDistrictDialog = false },
            onSelect = {
                selectedDistrict = it
                showDistrictDialog = false
            }
        )
    }
}

@Composable
private fun NorthIndianKundaliCanvas(
    lagnaIdx: Int,
    housePlanets: Map<Int, List<String>>,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    // House centers as normalized (x, y) coordinates inside the 1x1 North-Indian Diamond Chart
    val houseCenters = remember {
        mapOf(
            1 to Offset(0.50f, 0.25f),
            2 to Offset(0.25f, 0.11f),
            3 to Offset(0.11f, 0.25f),
            4 to Offset(0.25f, 0.50f),
            5 to Offset(0.11f, 0.75f),
            6 to Offset(0.25f, 0.89f),
            7 to Offset(0.50f, 0.75f),
            8 to Offset(0.75f, 0.89f),
            9 to Offset(0.89f, 0.75f),
            10 to Offset(0.75f, 0.50f),
            11 to Offset(0.89f, 0.25f),
            12 to Offset(0.75f, 0.11f)
        )
    }

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF2B1307))
            .border(1.5.dp, PatroColors.SacredGold, RoundedCornerShape(14.dp))
            .padding(10.dp)
    ) {
        val w = size.width
        val h = size.height
        val lineColor = PatroColors.SacredGold
        val strokeW = 2.dp.toPx()

        // Outer square
        drawLine(lineColor, Offset(0f, 0f), Offset(w, 0f), strokeW)
        drawLine(lineColor, Offset(w, 0f), Offset(w, h), strokeW)
        drawLine(lineColor, Offset(w, h), Offset(0f, h), strokeW)
        drawLine(lineColor, Offset(0f, h), Offset(0f, 0f), strokeW)

        // Two diagonals
        drawLine(lineColor, Offset(0f, 0f), Offset(w, h), strokeW)
        drawLine(lineColor, Offset(w, 0f), Offset(0f, h), strokeW)

        // Inner diamond connecting midpoints of the outer square sides
        drawLine(lineColor, Offset(w * 0.5f, 0f), Offset(w, h * 0.5f), strokeW)
        drawLine(lineColor, Offset(w, h * 0.5f), Offset(w * 0.5f, h), strokeW)
        drawLine(lineColor, Offset(w * 0.5f, h), Offset(0f, h * 0.5f), strokeW)
        drawLine(lineColor, Offset(0f, h * 0.5f), Offset(w * 0.5f, 0f), strokeW)

        for (house in 1..12) {
            val center = houseCenters.getValue(house)
            val rashiNum = ((lagnaIdx + house - 1) % 12) + 1
            val rashiStr = PanchangaEngine.toDevanagari(rashiNum)
            val planets = housePlanets[house].orEmpty().joinToString(" ")

            val numResult = textMeasurer.measure(
                text = rashiStr,
                style = TextStyle(color = PatroColors.SacredGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            )
            val numOffset = Offset(
                x = center.x * w - numResult.size.width / 2f,
                y = center.y * h - (if (planets.isNotEmpty()) 14.dp.toPx() else numResult.size.height / 2f)
            )
            drawText(numResult, topLeft = numOffset)

            if (planets.isNotEmpty()) {
                val planetResult = textMeasurer.measure(
                    text = planets,
                    style = TextStyle(color = PatroColors.WarmCream, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                )
                val pOffset = Offset(
                    x = center.x * w - planetResult.size.width / 2f,
                    y = center.y * h + 2.dp.toPx()
                )
                drawText(planetResult, topLeft = pOffset)
            }
        }
    }
}

@Composable
private fun JyotishSectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(PatroColors.CardBronze)
            .border(1.dp, PatroColors.GoldBorder, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(text = title, color = PatroColors.SacredGold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        HorizontalDivider(color = PatroColors.GoldBorder, thickness = 0.6.dp)
        content()
    }
}

@Composable
private fun KeyValueRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(text = label, color = Color(0xCCE5B869), fontSize = 12.sp, modifier = Modifier.weight(0.38f))
        Text(
            text = value,
            color = PatroColors.WarmCream,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.62f)
        )
    }
}

@Composable
private fun DistrictPickerDialog(
    selected: NepalDistrict,
    onDismiss: () -> Unit,
    onSelect: (NepalDistrict) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        if (query.isBlank()) NepalDistricts.ALL_77
        else {
            val q = query.trim().lowercase()
            NepalDistricts.ALL_77.filter {
                it.nameNp.contains(q) || it.nameEn.lowercase().contains(q)
            }
        }
    }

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
                text = "नेपालका ७७ जिल्ला छान्नुहोस्",
                color = PatroColors.SacredGold,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("जिल्ला खोज्नुहोस् (Search District)...", color = Color(0x88F8F1E5), fontSize = 12.sp) },
                singleLine = true,
                colors = jyotishFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filtered) { d ->
                    val isSel = d == selected
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSel) PatroColors.SacredGold else Color(0x55241705))
                            .border(0.6.dp, PatroColors.GoldBorder, RoundedCornerShape(10.dp))
                            .clickable { onSelect(d) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${d.nameNp} (${d.nameEn})",
                            color = if (isSel) PatroColors.AgedBronzeBottom else PatroColors.WarmCream,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = String.format("%.2f°N", d.lat),
                            color = if (isSel) PatroColors.AgedBronzeBottom else PatroColors.SacredGold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) {
                    Text("बन्द गर्नुहोस्", color = PatroColors.SacredGold)
                }
            }
        }
    }
}

@Composable
private fun jyotishFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = PatroColors.WarmCream,
    unfocusedTextColor = PatroColors.WarmCream,
    focusedBorderColor = PatroColors.SacredGold,
    unfocusedBorderColor = PatroColors.GoldBorder,
    cursorColor = PatroColors.SacredGold,
    focusedContainerColor = Color(0x55241705),
    unfocusedContainerColor = Color(0x55241705)
)

/**
 * Generates an A4 multi-page PDF containing:
 * - App logo (R.drawable.app_icon) & Purna Paatro header
 * - Lord Ganesh header (R.drawable.lord_ganesh)
 * - North-Indian Diamond Kundali Chart
 * - Complete 7-section Kundali analysis & Guru Dhiraj Adhikari footer
 * Shares immediately via FileProvider + Android Share Sheet.
 */
private fun shareKundaliPdf(context: Context, k: KundaliReport) {
    try {
        val pdfDoc = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 36f
        val contentWidth = (pageWidth - margin * 2).toInt()

        val titlePaint = TextPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#660F24")
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val sectionPaint = TextPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#702D09")
            textSize = 12.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = TextPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#241705")
            textSize = 10.5f
        }
        val subPaint = TextPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#5C3D1E")
            textSize = 9.5f
        }

        var pageNum = 1
        var page = pdfDoc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas = page.canvas
        var y = 34f

        fun drawWrapped(text: String, paint: TextPaint, indent: Float = 0f, spaceAfter: Float = 6f) {
            val width = (contentWidth - indent).toInt().coerceAtLeast(100)
            val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(2f, 1.08f)
                .build()
            if (y + layout.height > pageHeight - 44f) {
                pdfDoc.finishPage(page)
                pageNum++
                page = pdfDoc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                y = 40f
            }
            canvas.save()
            canvas.translate(margin + indent, y)
            layout.draw(canvas)
            canvas.restore()
            y += layout.height + spaceAfter
        }

        // Top App Logo & Brand Banner
        ContextCompat.getDrawable(context, R.drawable.app_icon)?.let { logo ->
            logo.setBounds(margin.toInt(), y.toInt(), (margin + 46).toInt(), (y + 46).toInt())
            logo.draw(canvas)
        }
        ContextCompat.getDrawable(context, R.drawable.lord_ganesh)?.let { ganesh ->
            ganesh.setBounds((pageWidth - margin - 46).toInt(), y.toInt(), (pageWidth - margin).toInt(), (y + 46).toInt())
            ganesh.draw(canvas)
        }

        canvas.drawText("Purna Paatro — पूर्ण पात्रो", margin + 56f, y + 18f, titlePaint)
        canvas.drawText("The Complete Hindu Calendar • श्री गणेशाय नमः", margin + 56f, y + 34f, subPaint)
        y += 58f

        val dividerPaint = AndroidPaint().apply {
            color = AndroidColor.parseColor("#E5B869")
            strokeWidth = 1.5f
        }
        canvas.drawLine(margin, y, pageWidth - margin, y, dividerPaint)
        y += 14f

        drawWrapped("जन्म कुण्डली तथा वैदिक फलित प्रतिवेदन — ${k.fullName}", titlePaint, spaceAfter = 4f)
        drawWrapped("जन्म मिति: ${k.birthBsFormatted} (${k.birthAdFormatted}) • जन्म समय: ${k.birthTimeFormatted}", bodyPaint, spaceAfter = 2f)
        drawWrapped("जन्म स्थान: ${k.birthPlaceLabel} (${k.coordinatesLabel})", bodyPaint, spaceAfter = 6f)
        drawWrapped("लग्न: ${k.lagnaNp} (${k.lagnaEn}) • चन्द्र राशि: ${k.chandraRashiNp} • नक्षत्र: ${k.nakshatraNp} (पाद ${PanchangaEngine.toDevanagari(k.nakshatraPada)})", bodyPaint, spaceAfter = 12f)

        // Draw Vector North-Indian Diamond Kundali Chart on PDF
        val chartSize = 210f
        val chartLeft = (pageWidth - chartSize) / 2f
        val chartTop = y
        val chartPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#702D09")
            style = AndroidPaint.Style.STROKE
            strokeWidth = 1.6f
        }
        val chartBg = AndroidPaint().apply {
            color = AndroidColor.parseColor("#FFF8EC")
            style = AndroidPaint.Style.FILL
        }
        canvas.drawRect(RectF(chartLeft, chartTop, chartLeft + chartSize, chartTop + chartSize), chartBg)
        canvas.drawRect(RectF(chartLeft, chartTop, chartLeft + chartSize, chartTop + chartSize), chartPaint)
        canvas.drawLine(chartLeft, chartTop, chartLeft + chartSize, chartTop + chartSize, chartPaint)
        canvas.drawLine(chartLeft + chartSize, chartTop, chartLeft, chartTop + chartSize, chartPaint)
        canvas.drawLine(chartLeft + chartSize / 2f, chartTop, chartLeft + chartSize, chartTop + chartSize / 2f, chartPaint)
        canvas.drawLine(chartLeft + chartSize, chartTop + chartSize / 2f, chartLeft + chartSize / 2f, chartTop + chartSize, chartPaint)
        canvas.drawLine(chartLeft + chartSize / 2f, chartTop + chartSize, chartLeft, chartTop + chartSize / 2f, chartPaint)
        canvas.drawLine(chartLeft, chartTop + chartSize / 2f, chartLeft + chartSize / 2f, chartTop, chartPaint)

        val centers = mapOf(
            1 to Pair(0.50f, 0.25f), 2 to Pair(0.25f, 0.11f), 3 to Pair(0.11f, 0.25f),
            4 to Pair(0.25f, 0.50f), 5 to Pair(0.11f, 0.75f), 6 to Pair(0.25f, 0.89f),
            7 to Pair(0.50f, 0.75f), 8 to Pair(0.75f, 0.89f), 9 to Pair(0.89f, 0.75f),
            10 to Pair(0.75f, 0.50f), 11 to Pair(0.89f, 0.25f), 12 to Pair(0.75f, 0.11f)
        )
        val numPdfPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#660F24")
            textSize = 9.5f
            textAlign = AndroidPaint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val plPdfPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#241705")
            textSize = 9.5f
            textAlign = AndroidPaint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        for (h in 1..12) {
            val c = centers.getValue(h)
            val cx = chartLeft + c.first * chartSize
            val cy = chartTop + c.second * chartSize
            val rashiNum = PanchangaEngine.toDevanagari(((k.lagnaIdx + h - 1) % 12) + 1)
            canvas.drawText(rashiNum, cx, cy - 3f, numPdfPaint)
            val pls = k.housePlanets[h].orEmpty().joinToString(" ")
            if (pls.isNotEmpty()) {
                canvas.drawText(pls, cx, cy + 10f, plPdfPaint)
            }
        }
        y += chartSize + 14f

        drawWrapped("१. शुभ वस्तु, बार र ७ दिने वस्त्र तालिका", sectionPaint, spaceAfter = 4f)
        drawWrapped("• शुभ वस्तु: ${k.luckyObjectsNp}", bodyPaint, indent = 8f, spaceAfter = 2f)
        drawWrapped("• शुभ बार/अंक: ${k.luckyNumbersDaysNp}", bodyPaint, indent = 8f, spaceAfter = 4f)
        k.dailyDressColors.forEach { dc ->
            drawWrapped("• ${dc.dayNp}: ${dc.colorNp} — ${dc.benefitNp}", bodyPaint, indent = 12f, spaceAfter = 2f)
        }
        y += 6f

        drawWrapped("२. वर्जित र सकारात्मक सावधानी", sectionPaint, spaceAfter = 4f)
        k.preventiveGuidanceNp.forEachIndexed { i, g ->
            drawWrapped("${PanchangaEngine.toDevanagari(i + 1)}. $g", bodyPaint, indent = 8f, spaceAfter = 2f)
        }
        y += 6f

        drawWrapped("३. वर्तमान दशा र ग्रह स्थिति", sectionPaint, spaceAfter = 4f)
        drawWrapped("• ${k.currentDasha.mahadashaNp} / ${k.currentDasha.antardashaNp} (${k.currentDasha.periodLabelNp})", bodyPaint, indent = 8f, spaceAfter = 2f)
        drawWrapped("  उपाय र मन्त्र: ${k.currentDasha.actionNp} • ${k.currentDasha.remedyMantraNp}", bodyPaint, indent = 8f, spaceAfter = 4f)
        k.grahaDoshas.forEach { d ->
            drawWrapped("• ${d.titleNp} (${d.statusNp}) — ${d.guidanceNp} [मन्त्र: ${d.mantraRemedyNp}]", bodyPaint, indent = 8f, spaceAfter = 3f)
        }
        y += 6f

        drawWrapped("४. रत्न धारण तथा प्राण-प्रतिष्ठा विधि", sectionPaint, spaceAfter = 4f)
        drawWrapped("• रत्न: ${k.gemstoneGuide.stoneNp} | तौल: ${k.gemstoneGuide.weightRattiCarat} | धातु: ${k.gemstoneGuide.metalNp} | ${k.gemstoneGuide.fingerAndDayNp}", bodyPaint, indent = 8f, spaceAfter = 3f)
        k.gemstoneGuide.purificationStepsNp.forEach { s ->
            drawWrapped(s, bodyPaint, indent = 12f, spaceAfter = 2f)
        }
        drawWrapped("• मन्त्र: ${k.gemstoneGuide.mantraNp}", bodyPaint, indent = 8f, spaceAfter = 6f)

        drawWrapped("५. कार्यक्षेत्र, इष्टदेव, विवाह र सन्तान", sectionPaint, spaceAfter = 4f)
        drawWrapped("• कार्यक्षेत्र: ${k.careerNp}", bodyPaint, indent = 8f, spaceAfter = 2f)
        drawWrapped("• इष्टदेवता: ${k.ishtaDevataNp}", bodyPaint, indent = 8f, spaceAfter = 2f)
        drawWrapped("• विवाह एवं दाम्पत्य: ${k.marriageWindowNp}", bodyPaint, indent = 8f, spaceAfter = 2f)
        drawWrapped("• सन्तान योग: ${k.childrenIndicationNp}", bodyPaint, indent = 8f, spaceAfter = 10f)

        drawWrapped("Generated by Purna Paatro • Powered by InfoGiant Pte Ltd", subPaint)

        pdfDoc.finishPage(page)

        val dir = File(context.cacheDir, "kundali_pdfs").apply { mkdirs() }
        val safeName = k.fullName.replace(Regex("[^a-zA-Z0-9\\u0900-\\u097F]+"), "_").ifBlank { "Kundali" }
        val pdfFile = File(dir, "PurnaPaatro_${safeName}_Kundali.pdf")
        FileOutputStream(pdfFile).use { out -> pdfDoc.writeTo(out) }
        pdfDoc.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Purna Paatro Kundali Report - ${k.fullName}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Kundali PDF"))
    } catch (e: Exception) {
        Toast.makeText(context, "PDF तयार पार्न समस्या आयो: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
    }
}
