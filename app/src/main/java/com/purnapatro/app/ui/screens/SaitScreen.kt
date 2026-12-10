package com.purnapatro.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.purnapatro.app.data.sait.SaitCategory
import com.purnapatro.app.data.sait.SaitEntry
import com.purnapatro.app.data.sait.SaitRepository
import com.purnapatro.app.domain.panchanga.PanchangaEngine
import com.purnapatro.app.ui.theme.PatroColors

@Composable
fun SaitScreen() {
    var selectedCategory by remember { mutableStateOf(SaitCategory.ALL) }
    val allSaits = remember {
        SaitRepository.getUpcomingSaits(PanchangaEngine.getTodayBs(), horizonDays = 240)
    }
    val filteredSaits = remember(selectedCategory, allSaits) {
        if (selectedCategory == SaitCategory.ALL) allSaits
        else allSaits.filter { it.category == selectedCategory }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(SaitCategory.entries) { category ->
                val selected = category == selectedCategory
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (selected) PatroColors.SacredGold else PatroColors.CardBronze)
                        .border(
                            width = 1.dp,
                            color = if (selected) PatroColors.SacredGold else PatroColors.GoldBorder,
                            shape = CircleShape
                        )
                        .clickable { selectedCategory = category }
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = category.pillTitle,
                        color = if (selected) PatroColors.AgedBronzeBottom else PatroColors.WarmCream,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(top = 4.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredSaits, key = { it.id }) { entry ->
                SaitCard(entry = entry)
            }
        }
    }
}

@Composable
private fun SaitCard(entry: SaitEntry) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(PatroColors.CardBronze)
            .border(1.dp, PatroColors.GoldBorder, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${entry.category.labelNp} • ${entry.subTitleNp}",
                color = PatroColors.SacredGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = entry.weekdayNp,
                color = PatroColors.WarmCream,
                fontSize = 11.sp
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = entry.bsFormatted,
                color = PatroColors.WarmCream,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = entry.adFormatted,
                color = Color(0xCCE5B869),
                fontSize = 12.sp
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "तिथि: ${entry.tithiFullNp}",
                color = PatroColors.WarmCream,
                fontSize = 12.sp
            )
            Text(
                text = "नक्षत्र: ${entry.nakshatraNp}",
                color = PatroColors.WarmCream,
                fontSize = 12.sp
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0x55241705))
                .border(0.75.dp, PatroColors.GoldBorder, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "शुभ लग्न: ${entry.favorableLagnaNp}",
                color = PatroColors.SacredGold,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "मुहूर्त: ${entry.muhuratWindow}",
                color = PatroColors.ChoghadiyaGood,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
