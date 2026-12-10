package com.purnapatro.app.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.purnapatro.app.data.market.BullionData
import com.purnapatro.app.data.market.ForexData
import com.purnapatro.app.data.market.MarketRepository
import com.purnapatro.app.data.market.NewsItem
import com.purnapatro.app.ui.theme.PatroColors
import kotlinx.coroutines.launch

enum class MarketSectionMode {
    MARKET,
    NEWS
}

enum class MarketSubTab(val labelNp: String) {
    FOREX("विनिमय दर (Forex)"),
    BULLION("सुनचाँदी दर (Bullion)")
}

@Composable
fun MarketNewsScreen(mode: MarketSectionMode = MarketSectionMode.MARKET) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var snapshot by remember { mutableStateOf(MarketRepository.loadCachedSnapshot(context)) }
    var isRefreshing by remember { mutableStateOf(false) }
    var activeSubTab by remember { mutableStateOf(MarketSubTab.FOREX) }
    var selectedNewsSource by remember { mutableStateOf("All") }
    var activeArticle by remember { mutableStateOf<NewsItem?>(null) }

    LaunchedEffect(Unit) {
        isRefreshing = true
        snapshot = MarketRepository.refreshAll(context)
        isRefreshing = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header Status + Refresh Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(PatroColors.CardBronze)
                .border(1.dp, PatroColors.GoldBorder, RoundedCornerShape(18.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (mode == MarketSectionMode.MARKET) {
                        "नेपाली बजार (Market)"
                    } else {
                        "ताजा समाचार (News)"
                    },
                    color = PatroColors.WarmCream,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                val statusText = if (!snapshot.isOnline || snapshot.isFromCache) {
                    "Offline • Last synced: ${snapshot.lastSyncedLabel}"
                } else {
                    "Synced: ${snapshot.lastSyncedLabel}"
                }
                Text(
                    text = statusText,
                    color = if (!snapshot.isOnline || snapshot.isFromCache) Color(0xFFFFA726) else Color(0xFF66BB6A),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0x33E5B869))
                    .border(1.dp, PatroColors.SacredGold, CircleShape)
                    .clickable(enabled = !isRefreshing) {
                        scope.launch {
                            isRefreshing = true
                            snapshot = MarketRepository.refreshAll(context)
                            isRefreshing = false
                        }
                    }
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isRefreshing) {
                    CircularProgressIndicator(
                        color = PatroColors.SacredGold,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Text(
                        text = "↻ रिफ्रेस",
                        color = PatroColors.SacredGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 2 Sub-Tabs (Forex & Bullion only when viewing बजार)
        if (mode == MarketSectionMode.MARKET) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(Color(0x88241705))
                    .border(1.dp, PatroColors.GoldBorder, CircleShape)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MarketSubTab.entries.forEach { tab ->
                    val selected = tab == activeSubTab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (selected) PatroColors.SacredGold else Color.Transparent)
                            .clickable { activeSubTab = tab }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.labelNp,
                            color = if (selected) PatroColors.AgedBronzeBottom else PatroColors.WarmCream,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (mode == MarketSectionMode.NEWS) {
                NewsSection(
                    news = snapshot.news,
                    selectedSource = selectedNewsSource,
                    onSelectSource = { selectedNewsSource = it },
                    onOpenArticle = { activeArticle = it }
                )
            } else {
                when (activeSubTab) {
                    MarketSubTab.FOREX -> ForexSection(snapshot.forex)
                    MarketSubTab.BULLION -> BullionSection(snapshot.bullion)
                }
            }
        }
    }

    // In-App WebView Article Reader Modal
    activeArticle?.let { article ->
        NewsWebViewDialog(
            article = article,
            onDismiss = { activeArticle = null }
        )
    }
}

@Composable
private fun ForexSection(forex: ForexData) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(PatroColors.CardBronze)
                    .border(1.dp, PatroColors.GoldBorder, RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "नेपाल राष्ट्र बैंक विनिमय दर (NRB)",
                        color = PatroColors.SacredGold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = forex.rateDate,
                        color = PatroColors.WarmCream,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text("मुद्रा (Currency)", color = Color(0xCCE5B869), fontSize = 11.sp, modifier = Modifier.weight(1.4f))
                    Text("खरिद (Buy)", color = Color(0xCCE5B869), fontSize = 11.sp, textAlign = TextAlign.End, modifier = Modifier.weight(0.8f))
                    Text("बिक्री (Sell)", color = Color(0xCCE5B869), fontSize = 11.sp, textAlign = TextAlign.End, modifier = Modifier.weight(0.8f))
                }
            }
        }

        items(forex.rates, key = { it.iso3 }) { rate ->
            val flag = MarketRepository.CURRENCY_FLAGS[rate.iso3] ?: "🏳️"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(PatroColors.CardBronze)
                    .border(0.8.dp, PatroColors.GoldBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1.4f)) {
                    Text(
                        text = "$flag  ${rate.iso3} (${rate.unit} ${rate.iso3})",
                        color = PatroColors.WarmCream,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = rate.name,
                        color = Color(0xBBE5B869),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "रु. ${rate.buy}",
                    color = Color(0xFF66BB6A),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                    modifier = Modifier.weight(0.8f)
                )
                Text(
                    text = "रु. ${rate.sell}",
                    color = PatroColors.SacredGold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                    modifier = Modifier.weight(0.8f)
                )
            }
        }
    }
}

@Composable
private fun BullionSection(bullion: BullionData) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(PatroColors.CardBronze)
                .border(1.dp, PatroColors.GoldBorder, RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = "Updated: ${bullion.updatedAt}",
                color = PatroColors.SacredGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        BullionMetalCard(
            titleNp = "छापावाल सुन (Chhapawal Gold)",
            subtitleNp = "२४ क्यारेट शुद्ध सुन",
            tolaPrice = bullion.chhapawalTola,
            tenGramPrice = bullion.chhapawal10g,
            accentColor = PatroColors.SacredGold
        )

        BullionMetalCard(
            titleNp = "तेजाबी सुन (Tejabi Gold)",
            subtitleNp = "नेपाली बजार मानक सुन",
            tolaPrice = bullion.tejabiTola,
            tenGramPrice = bullion.tejabi10g,
            accentColor = Color(0xFFFFB74D)
        )

        BullionMetalCard(
            titleNp = "चाँदी (Silver)",
            subtitleNp = "असली चाँदी दर",
            tolaPrice = bullion.silverTola,
            tenGramPrice = bullion.silver10g,
            accentColor = Color(0xFFE0E0E0)
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun BullionMetalCard(
    titleNp: String,
    subtitleNp: String,
    tolaPrice: String,
    tenGramPrice: String,
    accentColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(PatroColors.CardBronze)
            .border(1.dp, PatroColors.GoldBorder, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(titleNp, color = accentColor, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(subtitleNp, color = Color(0xBBF8F1E5), fontSize = 11.sp)
            }
            Text("NPR", color = PatroColors.SacredGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x66241705))
                    .border(0.8.dp, PatroColors.GoldBorder, RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                Text("प्रति १ तोला (1 Tola)", color = Color(0xCCE5B869), fontSize = 11.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "रु. $tolaPrice",
                    color = PatroColors.WarmCream,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x66241705))
                    .border(0.8.dp, PatroColors.GoldBorder, RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                Text("प्रति १० ग्राम (10g)", color = Color(0xCCE5B869), fontSize = 11.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "रु. $tenGramPrice",
                    color = PatroColors.WarmCream,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
        }
    }
}

@Composable
private fun NewsSection(
    news: List<NewsItem>,
    selectedSource: String,
    onSelectSource: (String) -> Unit,
    onOpenArticle: (NewsItem) -> Unit
) {
    val context = LocalContext.current
    val filtered = remember(news, selectedSource) {
        if (selectedSource == "All") news else news.filter { it.source == selectedSource }
    }

    val sourceCounts = remember(news) {
        news.groupingBy { it.source }.eachCount()
    }
    val orderedSources = remember(sourceCounts) {
        val others = MarketRepository.NEWS_FILTER_SOURCES.filter { it != "All" }
        val available = others.filter { (sourceCounts[it] ?: 0) > 0 }
        val unavailable = others.filter { (sourceCounts[it] ?: 0) == 0 }
        listOf("All") + available + unavailable
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Source Filter Chip Bar (working RSS feeds first, unavailable feeds sent to far right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            orderedSources.forEach { src ->
                val selected = src == selectedSource
                val isUnavailable = src != "All" && (sourceCounts[src] ?: 0) == 0
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            when {
                                selected -> PatroColors.SacredGold
                                isUnavailable -> Color(0x55241705)
                                else -> PatroColors.CardBronze
                            }
                        )
                        .border(
                            1.dp,
                            when {
                                selected -> PatroColors.SacredGold
                                isUnavailable -> Color(0x26E5B869)
                                else -> PatroColors.GoldBorder
                            },
                            CircleShape
                        )
                        .clickable { onSelectSource(src) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = src,
                        color = when {
                            selected -> PatroColors.AgedBronzeBottom
                            isUnavailable -> Color(0x88F8F1E5)
                            else -> PatroColors.WarmCream
                        },
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }

        // Quick-Links Row: Visit Portals directly
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Visit Portals:",
                color = PatroColors.SacredGold,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            MarketRepository.QUICK_VISIT_PORTALS.forEach { portal ->
                Text(
                    text = portal.domainLabel,
                    color = PatroColors.WarmCream,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x55241705))
                        .border(0.75.dp, PatroColors.GoldBorder, RoundedCornerShape(10.dp))
                        .clickable {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(portal.portalUrl)))
                            }
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(PatroColors.CardBronze)
                    .border(1.dp, PatroColors.GoldBorder, RoundedCornerShape(18.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (news.isEmpty()) {
                        "ताजा समाचार लोड गर्न इन्टरनेट जडान जाँच गरी रिफ्रेस गर्नुहोस् वा माथिका पोर्टलहरू भ्रमण गर्नुहोस्।"
                    } else {
                        "$selectedSource को RSS फिड हाल उपलब्ध छैन — कृपया माथिका Visit Portals लिङ्कबाट पढ्नुहोस्।"
                    },
                    color = PatroColors.WarmCream,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filtered, key = { it.id }) { item ->
                    NewsArticleCard(item = item, onClick = { onOpenArticle(item) })
                }
            }
        }
    }
}

@Composable
private fun NewsArticleCard(item: NewsItem, onClick: () -> Unit) {
    var bitmap by remember(item.thumbnailUrl) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(item.thumbnailUrl) {
        val url = item.thumbnailUrl
        if (!url.isNullOrBlank()) {
            bitmap = MarketRepository.loadThumbnailBitmap(url)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PatroColors.CardBronze)
            .border(1.dp, PatroColors.GoldBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!.asImageBitmap(),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(82.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(0.8.dp, PatroColors.GoldBorder, RoundedCornerShape(12.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .size(82.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x88660F24))
                    .border(0.8.dp, PatroColors.GoldBorder, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.source.take(2).uppercase(),
                    color = PatroColors.SacredGold,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = item.source,
                    color = PatroColors.SacredGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                if (item.pubDate.isNotBlank()) {
                    Text(
                        text = "• ${item.pubDate.take(22)}",
                        color = Color(0xAAE5B869),
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(
                text = item.title,
                color = PatroColors.WarmCream,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 19.sp
            )
            if (item.summary.isNotBlank()) {
                Text(
                    text = item.summary,
                    color = Color(0xCCF8F1E5),
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
private fun NewsWebViewDialog(article: NewsItem, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var isLoading by remember { mutableStateOf(true) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(PatroColors.AgedBronzeBottom)
                .border(1.5.dp, PatroColors.SacredGold, RoundedCornerShape(20.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PatroColors.CrimsonTop)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = article.source,
                        color = PatroColors.SacredGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = article.title,
                        color = PatroColors.WarmCream,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(article.link)))
                            }
                        }
                    ) {
                        Text("Browser", color = PatroColors.SacredGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = onDismiss) {
                        Text("बन्द", color = PatroColors.WarmCream, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (isLoading) {
                LinearProgressIndicator(
                    color = PatroColors.SacredGold,
                    trackColor = PatroColors.CardBronzeSolid,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, url: String?) {
                                isLoading = false
                            }
                        }
                        loadUrl(article.link)
                    }
                },
                modifier = Modifier.weight(1f).fillMaxWidth()
            )
        }
    }
}
