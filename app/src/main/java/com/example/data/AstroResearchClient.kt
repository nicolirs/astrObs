package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.TimeUnit
import java.util.zip.GZIPInputStream

data class TargetIdentifier(
    val rawQuery: String,
    val number: String?,
    val name: String?,
) {
    fun primarySearchTerm(): String = name?.takeIf { it.isNotBlank() } ?: number ?: rawQuery.trim()
}

data class DamitModelRecord(
    val asteroidId: String,
    val label: String,
    val poleLambdaDeg: String?,
    val poleBetaDeg: String?,
    val periodHours: String?,
    val url: String,
)

data class DamitSearchResult(
    val query: String,
    val hasShapeModel: Boolean,
    val matchedName: String,
    val modelCount: Int,
    val models: List<DamitModelRecord>,
    val portalUrl: String,
    val sourceNote: String,
)

data class AlcdefLightcurveRow(
    val midDate: String,
    val year: String,
    val filter: String,
    val band: String,
    val phase: String,
    val pabl: String,
    val pabb: String,
    val contact: String,
)

data class AlcdefSearchResult(
    val query: String,
    val totalCount: Int,
    val yearsSummary: Map<String, Int>,
    val filtersSummary: Map<String, Int>,
    val rows: List<AlcdefLightcurveRow>,
    val portalUrl: String,
    val sourceNote: String,
)

data class LiteratureReference(
    val title: String,
    val authors: String,
    val year: Int?,
    val venue: String,
    val citedByCount: Int?,
    val doiOrUrl: String,
    val source: String,
)

object AstroResearchClient {
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    fun parseTargetIdentifier(input: String): TargetIdentifier {
        val cleaned = input.trim().replace("(", " ").replace(")", " ").replace(Regex("\\s+"), " ")
        val numMatch = Regex("""^\d+""").find(cleaned)
        val num = numMatch?.value
        val namePart = if (num != null) {
            cleaned.removePrefix(num).trim().ifBlank { null }
        } else {
            cleaned.ifBlank { null }
        }
        return TargetIdentifier(rawQuery = input.trim(), number = num, name = namePart)
    }

    /**
     * Searches DAMIT (https://damit.cuni.cz/) for 3D shape/spin models of an asteroid/comet.
     * Queries the public DAMIT search portal HTML and parses available asteroid entries & models.
     */
    suspend fun searchDamit(rawQuery: String): JplResult<DamitSearchResult> = withContext(Dispatchers.IO) {
        val id = parseTargetIdentifier(rawQuery)
        if (id.rawQuery.isBlank()) {
            return@withContext JplResult.Error("Digite o nome ou número do objeto (ex: 3548 Eurybates).")
        }
        val searchTerm = id.number ?: id.name ?: id.rawQuery
        val encoded = URLEncoder.encode(searchTerm, "UTF-8")
        val portalUrl = "https://damit.cuni.cz/projects/damit/asteroids/search?search=$encoded"

        try {
            val req = Request.Builder()
                .url(portalUrl)
                .header("User-Agent", "AstroPlan/1.0")
                .get()
                .build()

            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    // Try fallback home page search URL
                    val fallbackUrl = "https://damit.cuni.cz/projects/damit/"
                    return@withContext JplResult.Success(
                        DamitSearchResult(
                            query = id.rawQuery,
                            hasShapeModel = false,
                            matchedName = id.rawQuery,
                            modelCount = 0,
                            models = emptyList(),
                            portalUrl = fallbackUrl,
                            sourceNote = "Não foi possível consultar a busca automática (HTTP ${resp.code}). Abra o portal DAMIT pelo botão abaixo.",
                        )
                    )
                }

                val html = resp.body?.string().orEmpty()
                val viewMatches = Regex(
                    """href=["'](/projects/damit/asteroids/view/(\d+))["'][^>]*>([^<]*)</a>""",
                    RegexOption.IGNORE_CASE,
                ).findAll(html).toList()

                if (viewMatches.isEmpty()) {
                    // Check if the response redirected directly to an asteroid view page
                    val modelDetails = parseDamitModelsFromHtml(html, resp.request.url.toString(), id.rawQuery)
                    if (modelDetails.isNotEmpty()) {
                        return@withContext JplResult.Success(
                            DamitSearchResult(
                                query = id.rawQuery,
                                hasShapeModel = true,
                                matchedName = id.rawQuery,
                                modelCount = modelDetails.size,
                                models = modelDetails,
                                portalUrl = resp.request.url.toString(),
                                sourceNote = "Consulta direta ao portal DAMIT (damit.cuni.cz).",
                            )
                        )
                    }
                    return@withContext JplResult.Success(
                        DamitSearchResult(
                            query = id.rawQuery,
                            hasShapeModel = false,
                            matchedName = id.rawQuery,
                            modelCount = 0,
                            models = emptyList(),
                            portalUrl = portalUrl,
                            sourceNote = "Nenhum modelo de forma encontrado automaticamente no DAMIT para \"${id.rawQuery}\". Você pode confirmar direto no site.",
                        )
                    )
                }

                // Follow first matching asteroid view link to read its models
                val bestMatch = viewMatches.firstOrNull { m ->
                    val txt = m.groupValues[3].lowercase(Locale.ROOT)
                    (id.number != null && txt.contains(id.number)) ||
                        (id.name != null && txt.contains(id.name.lowercase(Locale.ROOT)))
                } ?: viewMatches.first()

                val viewPath = bestMatch.groupValues[1]
                val asteroidId = bestMatch.groupValues[2]
                val matchedLabel = stripHtml(bestMatch.groupValues[3]).ifBlank { id.rawQuery }
                val viewUrl = "https://damit.cuni.cz$viewPath"

                val detailModels = fetchDamitAsteroidModels(viewUrl, asteroidId, matchedLabel)
                JplResult.Success(
                    DamitSearchResult(
                        query = id.rawQuery,
                        hasShapeModel = detailModels.isNotEmpty(),
                        matchedName = matchedLabel,
                        modelCount = detailModels.size,
                        models = detailModels,
                        portalUrl = viewUrl,
                        sourceNote = "Dados obtidos em tempo real de damit.cuni.cz.",
                    )
                )
            }
        } catch (e: Exception) {
            JplResult.Error("Falha ao consultar DAMIT: ${e.localizedMessage ?: "verifique a conexão"}")
        }
    }

    private fun fetchDamitAsteroidModels(
        viewUrl: String,
        asteroidId: String,
        matchedLabel: String,
    ): List<DamitModelRecord> {
        return try {
            val req = Request.Builder().url(viewUrl).header("User-Agent", "AstroPlan/1.0").get().build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val html = resp.body?.string().orEmpty()
                val parsed = parseDamitModelsFromHtml(html, viewUrl, matchedLabel)
                if (parsed.isNotEmpty()) parsed else listOf(
                    DamitModelRecord(
                        asteroidId = asteroidId,
                        label = matchedLabel,
                        poleLambdaDeg = null,
                        poleBetaDeg = null,
                        periodHours = null,
                        url = viewUrl,
                    )
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseDamitModelsFromHtml(
        html: String,
        pageUrl: String,
        defaultLabel: String,
    ): List<DamitModelRecord> {
        val modelLinks = Regex(
            """href=["'](/projects/damit/asteroid_models/view/(\d+))["']""",
            RegexOption.IGNORE_CASE,
        ).findAll(html).map { it.groupValues[2] }.distinct().toList()

        val rowRegex = Regex("""<tr[^>]*>(.*?)</tr>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
        val cellRegex = Regex("""<t[dh][^>]*>(.*?)</t[dh]>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
        val results = mutableListOf<DamitModelRecord>()

        rowRegex.findAll(html).forEach { rowMatch ->
            val rowHtml = rowMatch.groupValues[1]
            val modelIdMatch = Regex("""asteroid_models/view/(\d+)""").find(rowHtml) ?: return@forEach
            val modelId = modelIdMatch.groupValues[1]
            val cells = cellRegex.findAll(rowHtml).map { stripHtml(it.groupValues[1]) }.toList()
            val nums = cells.mapNotNull { Regex("""[+-]?\d+(?:\.\d+)?""").find(it)?.value }
            results.add(
                DamitModelRecord(
                    asteroidId = modelId,
                    label = "$defaultLabel — Modelo #$modelId",
                    poleLambdaDeg = nums.getOrNull(0),
                    poleBetaDeg = nums.getOrNull(1),
                    periodHours = nums.getOrNull(2),
                    url = "https://damit.cuni.cz/projects/damit/asteroid_models/view/$modelId",
                )
            )
        }

        if (results.isEmpty() && modelLinks.isNotEmpty()) {
            return modelLinks.map { id ->
                DamitModelRecord(
                    asteroidId = id,
                    label = "$defaultLabel — Modelo #$id",
                    poleLambdaDeg = null,
                    poleBetaDeg = null,
                    periodHours = null,
                    url = "https://damit.cuni.cz/projects/damit/asteroid_models/view/$id",
                )
            }
        }

        return results.distinctBy { it.asteroidId }
    }

    /**
     * Queries ALCDEF (https://alcdef.org/) for asteroid lightcurve files matching:
     * Mid-Date | Filter | Band | Phase | PABL | PABB | Contact
     */
    suspend fun searchAlcdef(rawQuery: String): JplResult<AlcdefSearchResult> = withContext(Dispatchers.IO) {
        val id = parseTargetIdentifier(rawQuery)
        if (id.rawQuery.isBlank()) {
            return@withContext JplResult.Error("Digite o número ou nome do asteroide (ex: 3548 Eurybates).")
        }
        val queryKey = id.number ?: id.name ?: id.rawQuery
        val encoded = URLEncoder.encode(queryKey, "UTF-8")
        val url = "https://alcdef.org/php/alcdef_GenerateALCDEFPage.php?AstInfo=$encoded"

        try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "AstroPlan/1.0")
                .get()
                .build()

            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext JplResult.Success(
                        AlcdefSearchResult(
                            query = id.rawQuery,
                            totalCount = 0,
                            yearsSummary = emptyMap(),
                            filtersSummary = emptyMap(),
                            rows = emptyList(),
                            portalUrl = url,
                            sourceNote = "Não foi possível consultar automaticamente (HTTP ${resp.code}). Abra a página no ALCDEF pelo botão abaixo.",
                        )
                    )
                }

                val html = resp.body?.string().orEmpty()
                val parsedRows = parseAlcdefTable(html)
                val years = parsedRows
                    .mapNotNull { it.year.takeIf { y -> y.length == 4 } }
                    .groupingBy { it }
                    .eachCount()
                    .toSortedMap()
                val filters = parsedRows
                    .map { it.filter.ifBlank { it.band }.ifBlank { "Não informado" } }
                    .groupingBy { it }
                    .eachCount()

                JplResult.Success(
                    AlcdefSearchResult(
                        query = id.rawQuery,
                        totalCount = parsedRows.size,
                        yearsSummary = years,
                        filtersSummary = filters,
                        rows = parsedRows,
                        portalUrl = url,
                        sourceNote = if (parsedRows.isNotEmpty()) {
                            "Dados extraídos diretamente de alcdef.org."
                        } else {
                            "Nenhuma curva de luz listada para \"$queryKey\" (ou o site retornou formato alternativo). Confira no link abaixo."
                        },
                    )
                )
            }
        } catch (e: Exception) {
            JplResult.Error("Falha ao consultar ALCDEF: ${e.localizedMessage ?: "verifique a conexão"}")
        }
    }

    private fun parseAlcdefTable(html: String): List<AlcdefLightcurveRow> {
        val rowRegex = Regex("""<tr[^>]*>(.*?)</tr>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
        val cellRegex = Regex("""<t[dh][^>]*>(.*?)</t[dh]>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
        val dateRegex = Regex("""\d{4}-\d{2}-\d{2}(?:\s+\d{2}:\d{2}:\d{2})?""")

        val results = mutableListOf<AlcdefLightcurveRow>()
        for (rowMatch in rowRegex.findAll(html)) {
            val cells = cellRegex.findAll(rowMatch.groupValues[1])
                .map { stripHtml(it.groupValues[1]) }
                .toList()
            if (cells.size < 6) continue

            // Locate Mid-Date column flexibly (handles optional Plot/Save columns at start)
            val dateIdx = cells.indexOfFirst { dateRegex.containsMatchIn(it) }
            if (dateIdx < 0) continue

            val midDate = dateRegex.find(cells[dateIdx])?.value ?: cells[dateIdx]
            val year = midDate.take(4)
            val filter = cells.getOrNull(dateIdx + 1).orEmpty().ifBlank { "—" }
            val band = cells.getOrNull(dateIdx + 2).orEmpty().ifBlank { "—" }
            val phase = cells.getOrNull(dateIdx + 3).orEmpty().ifBlank { "—" }
            val pabl = cells.getOrNull(dateIdx + 4).orEmpty().ifBlank { "—" }
            val pabb = cells.getOrNull(dateIdx + 5).orEmpty().ifBlank { "—" }
            val contact = cells.getOrNull(dateIdx + 6).orEmpty().ifBlank { "Não informado" }

            results.add(
                AlcdefLightcurveRow(
                    midDate = midDate,
                    year = year,
                    filter = filter,
                    band = band,
                    phase = phase,
                    pabl = pabl,
                    pabb = pabb,
                    contact = contact,
                )
            )
        }
        return results
    }

    /**
     * Searches scholarly publications citing the asteroid/comet name or number in the TITLE
     * via OpenAlex API (free, no key) + arXiv astro-ph API.
     */
    suspend fun searchReferencesInTitle(
        rawQuery: String,
        strictNameMatch: Boolean = true,
    ): JplResult<List<LiteratureReference>> = withContext(Dispatchers.IO) {
        val id = parseTargetIdentifier(rawQuery)
        if (id.rawQuery.isBlank()) {
            return@withContext JplResult.Error("Digite o nome ou número do asteroide/cometa (ex: 3548 Eurybates).")
        }

        val refs = mutableListOf<LiteratureReference>()
        var lastError: String? = null

        // 1. OpenAlex (title.search strict filter)
        try {
            val titleExpr = when {
                id.name != null && id.number != null && !strictNameMatch ->
                    "\"${id.name}\" OR \"(${id.number})\" OR \"${id.number} ${id.name}\""
                id.name != null -> "\"${id.name}\""
                else -> "\"${id.rawQuery}\""
            }
            val filter = URLEncoder.encode("title.search:$titleExpr", "UTF-8")
            val url = "https://api.openalex.org/works?filter=$filter&sort=cited_by_count:desc&per_page=25"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "AstroPlan/1.0 (mailto:research@astroplan.local)")
                .get()
                .build()

            client.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    val json = JSONObject(resp.body?.string().orEmpty())
                    val resultsArr = json.optJSONArray("results")
                    if (resultsArr != null) {
                        for (i in 0 until resultsArr.length()) {
                            val w = resultsArr.optJSONObject(i) ?: continue
                            val title = w.optString("title").trim()
                            if (title.isEmpty()) continue
                            val year = if (w.isNull("publication_year")) null else w.optInt("publication_year")
                            val cites = if (w.isNull("cited_by_count")) null else w.optInt("cited_by_count")
                            val doi = w.optString("doi").trim()
                            val landingUrl = w.optJSONObject("primary_location")
                                ?.optString("landing_page_url")
                                .orEmpty()
                            val venue = w.optJSONObject("primary_location")
                                ?.optJSONObject("source")
                                ?.optString("display_name")
                                .orEmpty()
                                .ifBlank { "Periódico / Preprint" }

                            val authorsArr = w.optJSONArray("authorships")
                            val authorNames = mutableListOf<String>()
                            if (authorsArr != null) {
                                for (j in 0 until minOf(authorsArr.length(), 4)) {
                                    val a = authorsArr.optJSONObject(j)
                                        ?.optJSONObject("author")
                                        ?.optString("display_name")
                                        .orEmpty()
                                    if (a.isNotBlank()) authorNames.add(a)
                                }
                                if (authorsArr.length() > 4) authorNames.add("et al.")
                            }

                            refs.add(
                                LiteratureReference(
                                    title = title,
                                    authors = authorNames.joinToString(", ").ifBlank { "Não informado" },
                                    year = year,
                                    venue = venue,
                                    citedByCount = cites,
                                    doiOrUrl = doi.ifBlank { landingUrl },
                                    source = "OpenAlex",
                                )
                            )
                        }
                    }
                } else {
                    lastError = "OpenAlex HTTP ${resp.code}"
                }
            }
        } catch (e: Exception) {
            lastError = "OpenAlex: ${e.localizedMessage}"
        }

        // 2. arXiv API (title search `ti:`)
        try {
            val term = id.name ?: id.rawQuery
            val encodedTi = URLEncoder.encode("ti:\"$term\"", "UTF-8")
            val arxivUrl = "https://export.arxiv.org/api/query?search_query=$encodedTi&max_results=12&sortBy=submittedDate&sortOrder=descending"
            val req = Request.Builder().url(arxivUrl).header("User-Agent", "AstroPlan/1.0").get().build()
            client.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    val xml = resp.body?.string().orEmpty()
                    val entryRegex = Regex("""<entry>(.*?)</entry>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
                    for (m in entryRegex.findAll(xml)) {
                        val block = m.groupValues[1]
                        val title = extractXmlTag(block, "title")?.replace(Regex("\\s+"), " ").orEmpty()
                        if (title.isBlank()) continue
                        val alreadyExists = refs.any { it.title.equals(title, ignoreCase = true) }
                        if (alreadyExists) continue
                        val link = extractXmlTag(block, "id").orEmpty()
                        val published = extractXmlTag(block, "published").orEmpty()
                        val year = published.take(4).toIntOrNull()
                        val authors = Regex("""<name>(.*?)</name>""", RegexOption.DOT_MATCHES_ALL)
                            .findAll(block)
                            .map { it.groupValues[1].trim() }
                            .toList()
                        val authorText = if (authors.size > 4) {
                            authors.take(4).joinToString(", ") + ", et al."
                        } else {
                            authors.joinToString(", ").ifBlank { "Não informado" }
                        }
                        refs.add(
                            LiteratureReference(
                                title = title,
                                authors = authorText,
                                year = year,
                                venue = "arXiv",
                                citedByCount = null,
                                doiOrUrl = link,
                                source = "arXiv",
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            // Keep OpenAlex results if arXiv times out
        }

        if (refs.isEmpty() && lastError != null) {
            JplResult.Error("Falha ao buscar referências: $lastError")
        } else {
            JplResult.Success(refs.sortedWith(compareByDescending<LiteratureReference> { it.citedByCount ?: -1 }.thenByDescending { it.year ?: 0 }))
        }
    }

    private fun extractXmlTag(xml: String, tag: String): String? {
        val m = Regex("""<$tag[^>]*>(.*?)</$tag>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)).find(xml)
        return m?.groupValues?.get(1)?.trim()
    }

    private fun stripHtml(raw: String): String {
        return raw
            .replace(Regex("""<[^>]+>"""), " ")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace(Regex("""\s+"""), " ")
            .trim()
    }
}
