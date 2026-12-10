package com.purnapatro.app.data.market

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.text.Html
import android.util.LruCache
import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class ForexRate(
    val iso3: String,
    val name: String,
    val unit: Int,
    val buy: String,
    val sell: String
)

data class ForexData(
    val rateDate: String,
    val rates: List<ForexRate>
)

data class BullionData(
    val updatedAt: String,
    val chhapawalTola: String,
    val tejabiTola: String,
    val silverTola: String,
    val chhapawal10g: String,
    val tejabi10g: String,
    val silver10g: String
)

data class NewsItem(
    val id: String,
    val title: String,
    val link: String,
    val source: String,
    val pubDate: String,
    val publishedEpochMs: Long,
    val summary: String,
    val thumbnailUrl: String?
)

data class NewsPortal(
    val name: String,
    val rssUrl: String,
    val portalUrl: String,
    val domainLabel: String
)

data class MarketSnapshot(
    val forex: ForexData,
    val bullion: BullionData,
    val news: List<NewsItem>,
    val lastSyncedLabel: String,
    val isFromCache: Boolean,
    val isOnline: Boolean
)

object MarketRepository {
    private const val PREFS_NAME = "purna_patro_market_cache"
    private const val KEY_FOREX = "forex_json"
    private const val KEY_BULLION = "bullion_json"
    private const val KEY_NEWS = "news_json"
    private const val KEY_LAST_SYNCED = "last_synced_label"

    private const val USER_AGENT = "PurnaPaatro/1.0 (Android; +https://sites.google.com/view/purnapatro/home)"
    private const val TIMEOUT_MS = 8000

    private val PRIORITY_CURRENCIES = listOf(
        "USD", "INR", "EUR", "GBP", "AUD", "JPY", "QAR", "SAR", "AED", "MYR", "KRW"
    )

    val CURRENCY_FLAGS: Map<String, String> = mapOf(
        "USD" to "🇺🇸",
        "INR" to "🇮🇳",
        "EUR" to "🇪🇺",
        "GBP" to "🇬🇧",
        "AUD" to "🇦🇺",
        "JPY" to "🇯🇵",
        "QAR" to "🇶🇦",
        "SAR" to "🇸🇦",
        "AED" to "🇦🇪",
        "MYR" to "🇲🇾",
        "KRW" to "🇰🇷",
        "CAD" to "🇨🇦",
        "CHF" to "🇨🇭",
        "CNY" to "🇨🇳",
        "SGD" to "🇸🇬",
        "THB" to "🇹🇭",
        "KWD" to "🇰🇼",
        "BHD" to "🇧🇭",
        "OMR" to "🇴🇲",
        "HKD" to "🇭🇰",
        "DKK" to "🇩🇰",
        "SEK" to "🇸🇪"
    )

    val NEWS_FILTER_SOURCES = listOf(
        "All",
        "Nepal Press",
        "Kantipur",
        "Kathmandu Post",
        "Naya Patrika",
        "Annapurna Post",
        "MyRepublica",
        "Jana Aastha",
        "Onlinekhabar",
        "Setopati",
        "Ratopati"
    )

    val RSS_PORTALS = listOf(
        NewsPortal("Nepal Press", "https://www.nepalpress.com/feed/", "https://www.nepalpress.com", "nepalpress.com"),
        NewsPortal("Kantipur", "https://ekantipur.com/rss", "https://ekantipur.com", "ekantipur.com"),
        NewsPortal("Kathmandu Post", "https://kathmandupost.com/rss", "https://kathmandupost.com", "kathmandupost.com"),
        NewsPortal("Naya Patrika", "https://www.nayapatrikadaily.com/feed/", "https://www.nayapatrikadaily.com", "nayapatrikadaily.com"),
        NewsPortal("Annapurna Post", "https://annapurnapost.com/rss", "https://annapurnapost.com", "annapurnapost.com"),
        NewsPortal("MyRepublica", "https://myrepublica.nagariknetwork.com/rss", "https://myrepublica.nagariknetwork.com", "myrepublica.nagariknetwork.com"),
        NewsPortal("Jana Aastha", "https://www.janaaastha.com/feed/", "https://www.janaaastha.com", "janaaastha.com"),
        NewsPortal("Onlinekhabar", "https://www.onlinekhabar.com/feed", "https://www.onlinekhabar.com", "onlinekhabar.com"),
        NewsPortal("Setopati", "https://www.setopati.com/feed", "https://www.setopati.com", "setopati.com"),
        NewsPortal("Ratopati", "https://www.ratopati.com/feed", "https://www.ratopati.com", "ratopati.com")
    )

    val QUICK_VISIT_PORTALS = RSS_PORTALS.take(7)

    private val thumbnailCache = object : LruCache<String, Bitmap>(4 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    private fun fallbackBullion() = BullionData(
        updatedAt = "Offline Default",
        chhapawalTola = "255,700",
        tejabiTola = "234,393",
        silverTola = "3,335",
        chhapawal10g = "219,220",
        tejabi10g = "200,952",
        silver10g = "2,859"
    )

    private fun fallbackForex() = ForexData(
        rateDate = "NRB Reference",
        rates = listOf(
            ForexRate("USD", "U.S. Dollar", 1, "139.00", "139.60"),
            ForexRate("INR", "Indian Rupee", 100, "160.00", "160.15"),
            ForexRate("EUR", "European Euro", 1, "150.50", "151.15"),
            ForexRate("GBP", "UK Pound Sterling", 1, "176.20", "177.00"),
            ForexRate("AUD", "Australian Dollar", 1, "89.40", "89.80"),
            ForexRate("JPY", "Japanese Yen", 10, "9.15", "9.20"),
            ForexRate("QAR", "Qatari Riyal", 1, "38.10", "38.28"),
            ForexRate("SAR", "Saudi Arabian Riyal", 1, "37.05", "37.22"),
            ForexRate("AED", "UAE Dirham", 1, "37.84", "38.01"),
            ForexRate("MYR", "Malaysian Ringgit", 1, "31.20", "31.34"),
            ForexRate("KRW", "South Korean Won", 100, "10.05", "10.12")
        )
    )

    fun isNetworkAvailable(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun loadCachedSnapshot(context: Context): MarketSnapshot {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val forex = prefs.getString(KEY_FOREX, null)?.let { runCatching { parseForexCache(it) }.getOrNull() } ?: fallbackForex()
        val bullion = prefs.getString(KEY_BULLION, null)?.let { runCatching { parseBullionJson(it) }.getOrNull() } ?: fallbackBullion()
        val news = prefs.getString(KEY_NEWS, null)?.let { runCatching { parseNewsCache(it) }.getOrNull() } ?: emptyList()
        val lastSynced = prefs.getString(KEY_LAST_SYNCED, null) ?: "अफलाइन सुरक्षित (Cached)"
        return MarketSnapshot(
            forex = forex,
            bullion = bullion,
            news = news,
            lastSyncedLabel = lastSynced,
            isFromCache = true,
            isOnline = isNetworkAvailable(context)
        )
    }

    suspend fun refreshAll(context: Context): MarketSnapshot = withContext(Dispatchers.IO) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val online = isNetworkAvailable(context)
        val cached = loadCachedSnapshot(context)

        if (!online) {
            return@withContext cached.copy(isFromCache = true, isOnline = false)
        }

        val forexDeferred = async { runCatching { fetchForexLive() }.getOrNull() }
        val bullionDeferred = async { runCatching { fetchBullionLive() }.getOrNull() }
        val newsDeferred = async { runCatching { fetchNewsParallel() }.getOrNull() }

        val liveForex = forexDeferred.await()
        val liveBullion = bullionDeferred.await()
        val liveNews = newsDeferred.await()

        val anyLive = liveForex != null || liveBullion != null || (liveNews != null && liveNews.isNotEmpty())
        val syncedTimeLabel = if (anyLive) currentNstTimeLabel() else cached.lastSyncedLabel

        val finalForex = liveForex ?: cached.forex
        val finalBullion = liveBullion ?: cached.bullion
        val finalNews = if (liveNews != null && liveNews.isNotEmpty()) liveNews else cached.news

        if (anyLive) {
            prefs.edit().apply {
                if (liveForex != null) putString(KEY_FOREX, serializeForexCache(liveForex))
                if (liveBullion != null) putString(KEY_BULLION, serializeBullionCache(liveBullion))
                if (liveNews != null && liveNews.isNotEmpty()) putString(KEY_NEWS, serializeNewsCache(liveNews))
                putString(KEY_LAST_SYNCED, syncedTimeLabel)
                apply()
            }
        }

        MarketSnapshot(
            forex = finalForex,
            bullion = finalBullion,
            news = finalNews,
            lastSyncedLabel = syncedTimeLabel,
            isFromCache = !anyLive,
            isOnline = online
        )
    }

    private fun currentNstTimeLabel(): String {
        val fmt = SimpleDateFormat("MMM dd, hh:mm a", Locale.ENGLISH)
        fmt.timeZone = TimeZone.getTimeZone("GMT+05:45")
        return fmt.format(Date())
    }

    private fun nstDateIso(offsetDays: Int = 0): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
        fmt.timeZone = TimeZone.getTimeZone("GMT+05:45")
        val ms = System.currentTimeMillis() + offsetDays * 86_400_000L
        return fmt.format(Date(ms))
    }

    private fun httpGetText(urlString: String): String {
        var currentUrl = urlString
        var redirects = 0
        while (redirects < 4) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", USER_AGENT)
                setRequestProperty("Accept", "application/json, application/rss+xml, application/xml, text/xml;q=0.9, */*;q=0.8")
            }
            try {
                val code = conn.responseCode
                if (code in 301..308) {
                    val location = conn.getHeaderField("Location") ?: break
                    currentUrl = URL(URL(currentUrl), location).toString()
                    redirects++
                    continue
                }
                if (code !in 200..299) {
                    throw IllegalStateException("HTTP $code from $currentUrl")
                }
                BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { reader ->
                    return reader.readText()
                }
            } finally {
                conn.disconnect()
            }
        }
        throw IllegalStateException("Too many redirects for $urlString")
    }

    private fun fetchForexLive(): ForexData {
        val today = nstDateIso(0)
        val weekAgo = nstDateIso(-7)

        var payloadArr = fetchNrbPayload(today, today, 1)
        if (payloadArr.length() == 0) {
            payloadArr = fetchNrbPayload(weekAgo, today, 10)
        }
        if (payloadArr.length() == 0) {
            throw IllegalStateException("Empty NRB payload")
        }

        // NRB returns payload sorted ascending by date; pick last item for latest available day
        val latest = payloadArr.getJSONObject(payloadArr.length() - 1)
        val rateDate = latest.optString("date", today)
        val ratesJson = latest.getJSONArray("rates")
        val parsed = mutableListOf<ForexRate>()
        for (i in 0 until ratesJson.length()) {
            val item = ratesJson.getJSONObject(i)
            val cur = item.getJSONObject("currency")
            parsed.add(
                ForexRate(
                    iso3 = cur.optString("iso3", ""),
                    name = cur.optString("name", ""),
                    unit = cur.optInt("unit", 1),
                    buy = item.optString("buy", "-"),
                    sell = item.optString("sell", "-")
                )
            )
        }
        val sorted = parsed.sortedWith(
            compareBy<ForexRate> {
                val idx = PRIORITY_CURRENCIES.indexOf(it.iso3)
                if (idx >= 0) idx else 100
            }.thenBy { it.iso3 }
        )
        return ForexData(rateDate = rateDate, rates = sorted)
    }

    private fun fetchNrbPayload(from: String, to: String, perPage: Int): JSONArray {
        val url = "https://www.nrb.org.np/api/forex/v1/rates?page=1&per_page=$perPage&from=$from&to=$to"
        val body = httpGetText(url)
        val root = JSONObject(body)
        return root.getJSONObject("data").getJSONArray("payload")
    }

    private fun fetchBullionLive(): BullionData {
        val url = "https://raw.githubusercontent.com/thisisadhiraj/nepal-bullion-data/refs/heads/main/bullion.json?t=${System.currentTimeMillis()}"
        return parseBullionJson(httpGetText(url))
    }

    private fun parseBullionJson(raw: String): BullionData {
        val obj = JSONObject(raw)
        return BullionData(
            updatedAt = obj.optString("updated_at", ""),
            chhapawalTola = obj.optString("chhapawal_tola", "-"),
            tejabiTola = obj.optString("tejabi_tola", "-"),
            silverTola = obj.optString("silver_tola", "-"),
            chhapawal10g = obj.optString("chhapawal_10g", "-"),
            tejabi10g = obj.optString("tejabi_10g", "-"),
            silver10g = obj.optString("silver_10g", "-")
        )
    }

    private suspend fun fetchNewsParallel(): List<NewsItem> = coroutineScope {
        RSS_PORTALS.map { portal ->
            async(Dispatchers.IO) {
                try {
                    val xml = httpGetText(portal.rssUrl)
                    parseRssFeed(xml, portal)
                } catch (_: Exception) {
                    emptyList()
                }
            }
        }.awaitAll().flatten().sortedByDescending { it.publishedEpochMs }
    }

    private fun parseRssFeed(xml: String, portal: NewsPortal): List<NewsItem> {
        val trimmed = xml.trim()
        if (!trimmed.contains("<item", ignoreCase = true) && !trimmed.contains("<entry", ignoreCase = true)) {
            return emptyList()
        }

        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(trimmed))

        val items = mutableListOf<NewsItem>()
        var insideItem = false
        var title = ""
        var link = ""
        var pubDate = ""
        var descriptionRaw = ""
        var contentEncodedRaw = ""
        var thumbnailUrl: String? = null
        var idx = 0

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            val tagName = parser.name?.lowercase(Locale.ENGLISH) ?: ""
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    if (tagName == "item" || tagName == "entry") {
                        insideItem = true
                        title = ""
                        link = ""
                        pubDate = ""
                        descriptionRaw = ""
                        contentEncodedRaw = ""
                        thumbnailUrl = null
                    } else if (insideItem) {
                        when {
                            tagName == "title" -> title = safeNextText(parser)
                            tagName == "link" -> {
                                val href = parser.getAttributeValue(null, "href")
                                val text = safeNextText(parser)
                                if (link.isBlank()) link = (href ?: text).trim()
                            }
                            tagName == "pubdate" || tagName == "published" -> pubDate = safeNextText(parser).trim()
                            tagName == "description" || tagName == "summary" -> descriptionRaw = safeNextText(parser)
                            tagName == "content:encoded" || tagName == "encoded" -> contentEncodedRaw = safeNextText(parser)
                            tagName == "image" -> {
                                val imgTxt = safeNextText(parser).trim()
                                if (thumbnailUrl == null && imgTxt.startsWith("http")) {
                                    thumbnailUrl = imgTxt
                                }
                            }
                            tagName == "media:thumbnail" || tagName == "media:content" -> {
                                val u = parser.getAttributeValue(null, "url")
                                if (thumbnailUrl == null && !u.isNullOrBlank()) {
                                    thumbnailUrl = u.trim()
                                }
                            }
                            tagName == "enclosure" -> {
                                val u = parser.getAttributeValue(null, "url")
                                val type = parser.getAttributeValue(null, "type") ?: ""
                                if (thumbnailUrl == null && !u.isNullOrBlank() && (type.isBlank() || type.startsWith("image"))) {
                                    thumbnailUrl = u.trim()
                                }
                            }
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    if ((tagName == "item" || tagName == "entry") && insideItem) {
                        insideItem = false
                        val cleanTitle = stripHtml(title)
                        val resolvedThumb = thumbnailUrl ?: extractImgSrc(descriptionRaw) ?: extractImgSrc(contentEncodedRaw)
                        val cleanDesc = stripHtml(descriptionRaw.ifBlank { contentEncodedRaw })
                        val shortSummary = if (cleanDesc.length > 170) cleanDesc.take(167).trim() + "..." else cleanDesc
                        if (cleanTitle.isNotBlank() && items.size < 15) {
                            val epoch = parseRssDateMs(pubDate, idx)
                            items.add(
                                NewsItem(
                                    id = "${portal.name}-$idx-${cleanTitle.take(16)}",
                                    title = cleanTitle,
                                    link = link.ifBlank { portal.portalUrl },
                                    source = portal.name,
                                    pubDate = pubDate,
                                    publishedEpochMs = epoch,
                                    summary = shortSummary,
                                    thumbnailUrl = resolvedThumb
                                )
                            )
                            idx++
                        }
                    }
                }
            }
            eventType = parser.next()
        }
        return items
    }

    private fun safeNextText(parser: XmlPullParser): String {
        return try {
            parser.nextText() ?: ""
        } catch (_: Exception) {
            ""
        }
    }

    private fun extractImgSrc(html: String): String? {
        if (html.isBlank()) return null
        val m = Regex("<img[^>]+src=[\"']([^\"']+)[\"']", RegexOption.IGNORE_CASE).find(html)
        val src = m?.groupValues?.getOrNull(1)?.trim() ?: return null
        return if (src.startsWith("http://") || src.startsWith("https://")) src else null
    }

    private fun stripHtml(raw: String): String {
        if (raw.isBlank()) return ""
        val decoded = Html.fromHtml(raw, Html.FROM_HTML_MODE_LEGACY).toString()
        return decoded.replace(Regex("<[^>]+>"), " ").replace(Regex("\\s+"), " ").trim()
    }

    private fun parseRssDateMs(raw: String, fallbackIdx: Int): Long {
        if (raw.isNotBlank()) {
            val patterns = listOf(
                "EEE, dd MMM yyyy HH:mm:ss Z",
                "EEE, dd MMM yyyy HH:mm:ss z",
                "yyyy-MM-dd'T'HH:mm:ssXXX",
                "yyyy-MM-dd'T'HH:mm:ss'Z'"
            )
            for (pattern in patterns) {
                runCatching {
                    val fmt = SimpleDateFormat(pattern, Locale.ENGLISH)
                    val date = fmt.parse(raw.trim())
                    if (date != null) return date.time
                }
            }
        }
        return System.currentTimeMillis() - fallbackIdx * 60_000L
    }

    private fun serializeForexCache(forex: ForexData): String {
        val arr = JSONArray()
        forex.rates.forEach {
            arr.put(
                JSONObject().apply {
                    put("iso3", it.iso3)
                    put("name", it.name)
                    put("unit", it.unit)
                    put("buy", it.buy)
                    put("sell", it.sell)
                }
            )
        }
        return JSONObject().apply {
            put("rateDate", forex.rateDate)
            put("rates", arr)
        }.toString()
    }

    private fun parseForexCache(raw: String): ForexData {
        val obj = JSONObject(raw)
        val arr = obj.getJSONArray("rates")
        val list = mutableListOf<ForexRate>()
        for (i in 0 until arr.length()) {
            val r = arr.getJSONObject(i)
            list.add(
                ForexRate(
                    iso3 = r.optString("iso3", ""),
                    name = r.optString("name", ""),
                    unit = r.optInt("unit", 1),
                    buy = r.optString("buy", "-"),
                    sell = r.optString("sell", "-")
                )
            )
        }
        return ForexData(rateDate = obj.optString("rateDate", ""), rates = list)
    }

    private fun serializeBullionCache(b: BullionData): String = JSONObject().apply {
        put("updated_at", b.updatedAt)
        put("chhapawal_tola", b.chhapawalTola)
        put("tejabi_tola", b.tejabiTola)
        put("silver_tola", b.silverTola)
        put("chhapawal_10g", b.chhapawal10g)
        put("tejabi_10g", b.tejabi10g)
        put("silver_10g", b.silver10g)
    }.toString()

    private fun serializeNewsCache(items: List<NewsItem>): String {
        val arr = JSONArray()
        items.take(80).forEach { n ->
            arr.put(
                JSONObject().apply {
                    put("id", n.id)
                    put("title", n.title)
                    put("link", n.link)
                    put("source", n.source)
                    put("pubDate", n.pubDate)
                    put("publishedEpochMs", n.publishedEpochMs)
                    put("summary", n.summary)
                    put("thumbnailUrl", n.thumbnailUrl ?: "")
                }
            )
        }
        return arr.toString()
    }

    private fun parseNewsCache(raw: String): List<NewsItem> {
        val arr = JSONArray(raw)
        val list = mutableListOf<NewsItem>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val thumb = o.optString("thumbnailUrl", "").ifBlank { null }
            list.add(
                NewsItem(
                    id = o.optString("id", "$i"),
                    title = o.optString("title", ""),
                    link = o.optString("link", ""),
                    source = o.optString("source", ""),
                    pubDate = o.optString("pubDate", ""),
                    publishedEpochMs = o.optLong("publishedEpochMs", 0L),
                    summary = o.optString("summary", ""),
                    thumbnailUrl = thumb
                )
            )
        }
        return list
    }

    suspend fun loadThumbnailBitmap(url: String): Bitmap? = withContext(Dispatchers.IO) {
        thumbnailCache.get(url)?.let { return@withContext it }
        runCatching {
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
                setRequestProperty("User-Agent", USER_AGENT)
            }
            try {
                if (conn.responseCode !in 200..299) return@runCatching null
                val bytes = conn.inputStream.use { it.readBytes() }
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
                var sample = 1
                while (opts.outWidth / sample > 360 || opts.outHeight / sample > 260) {
                    sample *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts)
                if (bmp != null) thumbnailCache.put(url, bmp)
                bmp
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }
}
