package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.TimeUnit

data class SbdbBodyInfo(
    val designation: String,
    val fullName: String,
    val orbitClass: String,
    val absoluteMagnitudeH: Double?,
    val diameterKm: Double?,
    val albedo: Double?,
    val semiMajorAxisAu: Double?,
    val eccentricity: Double?,
    val inclinationDeg: Double?,
    val lookupUrl: String,
)

data class HorizonsEphemerisPoint(
    val dateUtc: String,
    val raStr: String,
    val decStr: String,
    val elevationDeg: Double?,
    val apparentMag: Double?,
    val azimuthDeg: Double?,
)

sealed class JplResult<out T> {
    data class Success<T>(val data: T) : JplResult<T>()
    data class Error(val message: String) : JplResult<Nothing>()
}

/**
 * Public, key-free client for NASA/JPL Small-Body Database (SBDB) Lookup
 * and JPL Horizons observer ephemerides.
 */
object JplAstroClient {
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    suspend fun lookupSmallBody(query: String): JplResult<SbdbBodyInfo> = withContext(Dispatchers.IO) {
        val cleaned = query.trim()
        if (cleaned.isEmpty()) {
            return@withContext JplResult.Error("Digite o nome ou número do corpo (ex: 3548 Eurybates ou Ceres).")
        }
        try {
            val encoded = URLEncoder.encode(cleaned, "UTF-8")
            val url = "https://ssd-api.jpl.nasa.gov/sbdb.api?sstr=$encoded&phys-par=1"
            val req = Request.Builder().url(url).get().build()
            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    return@withContext JplResult.Error("Erro na API SBDB (HTTP ${resp.code}). Verifique o nome do objeto.")
                }
                val json = JSONObject(body)
                if (json.has("code") && json.optInt("code") >= 300) {
                    val msg = json.optString("message", "Objeto não encontrado na base SBDB.")
                    return@withContext JplResult.Error(msg)
                }
                val objJson = json.optJSONObject("object")
                    ?: return@withContext JplResult.Error("Objeto \"$cleaned\" não encontrado no SBDB (tente apenas o número ou nome em inglês).")

                val des = objJson.optString("des").ifBlank { cleaned }
                val fullName = objJson.optString("fullname").ifBlank { des }
                val orbitClass = objJson.optJSONObject("orbit_class")?.optString("name")
                    ?: objJson.optString("kind").ifBlank { "Pequeno Corpo" }

                var absH: Double? = null
                var diamKm: Double? = null
                var albedo: Double? = null
                val physArr = json.optJSONArray("phys_par")
                if (physArr != null) {
                    for (i in 0 until physArr.length()) {
                        val item = physArr.optJSONObject(i) ?: continue
                        when (item.optString("name")) {
                            "H" -> absH = item.optString("value").toDoubleOrNull()
                            "diameter" -> diamKm = item.optString("value").toDoubleOrNull()
                            "albedo" -> albedo = item.optString("value").toDoubleOrNull()
                        }
                    }
                }

                var aAu: Double? = null
                var ecc: Double? = null
                var incDeg: Double? = null
                val elemArr = json.optJSONObject("orbit")?.optJSONArray("elements")
                if (elemArr != null) {
                    for (i in 0 until elemArr.length()) {
                        val el = elemArr.optJSONObject(i) ?: continue
                        when (el.optString("name")) {
                            "a" -> aAu = el.optString("value").toDoubleOrNull()
                            "e" -> ecc = el.optString("value").toDoubleOrNull()
                            "i" -> incDeg = el.optString("value").toDoubleOrNull()
                        }
                    }
                }

                val lookupUrl = "https://ssd.jpl.nasa.gov/tools/sbdb_lookup.html#/?sstr=${URLEncoder.encode(des, "UTF-8")}"
                JplResult.Success(
                    SbdbBodyInfo(
                        designation = des,
                        fullName = fullName,
                        orbitClass = orbitClass,
                        absoluteMagnitudeH = absH,
                        diameterKm = diamKm,
                        albedo = albedo,
                        semiMajorAxisAu = aAu,
                        eccentricity = ecc,
                        inclinationDeg = incDeg,
                        lookupUrl = lookupUrl,
                    )
                )
            }
        } catch (e: Exception) {
            JplResult.Error("Falha ao consultar SBDB: ${e.localizedMessage ?: "verifique a conexão"}")
        }
    }

    /**
     * Queries JPL Horizons observer ephemeris with CSV_FORMAT='YES' for reliable parsing.
     * Quantities: 1 = Astrometric RA/Dec, 4 = Apparent Az/El, 9 = Visual mag & surface brightness (APmag).
     */
    suspend fun fetchHorizonsEphemeris(
        command: String,
        latDeg: Double,
        lonDeg: Double,
        altM: Double,
        startDateIso: String,
        stopDateIso: String,
    ): JplResult<List<HorizonsEphemerisPoint>> = withContext(Dispatchers.IO) {
        val cleanedCmd = command.trim()
        if (cleanedCmd.isEmpty()) {
            return@withContext JplResult.Error("Designação vazia para consulta ao Horizons.")
        }
        try {
            val altKm = altM / 1000.0
            val siteCoord = String.format(Locale.ROOT, "%.5f,%.5f,%.3f", lonDeg, latDeg, altKm)
            val safeStop = if (stopDateIso == startDateIso) "$stopDateIso 23:59" else stopDateIso
            val url = buildString {
                append("https://ssd.jpl.nasa.gov/api/horizons.api?format=json")
                append("&COMMAND=").append(URLEncoder.encode("'$cleanedCmd'", "UTF-8"))
                append("&OBJ_DATA='NO'&MAKE_EPHEM='YES'&EPHEM_TYPE='OBSERVER'")
                append("&CENTER='coord@399'&COORD_TYPE='GEODETIC'")
                append("&SITE_COORD=").append(URLEncoder.encode("'$siteCoord'", "UTF-8"))
                append("&START_TIME=").append(URLEncoder.encode("'$startDateIso'", "UTF-8"))
                append("&STOP_TIME=").append(URLEncoder.encode("'$safeStop'", "UTF-8"))
                append("&STEP_SIZE='1d'&QUANTITIES='1,4,9'&CSV_FORMAT='YES'")
            }

            val req = Request.Builder().url(url).get().build()
            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    return@withContext JplResult.Error("Erro na API Horizons (HTTP ${resp.code}).")
                }
                val json = JSONObject(body)
                if (json.has("error")) {
                    return@withContext JplResult.Error(json.optString("error"))
                }
                val resultText = json.optString("result")
                if (resultText.contains("Multiple major-bodies") || resultText.contains("Matching small-bodies")) {
                    return@withContext JplResult.Error("Mais de um corpo encontrado no Horizons para \"$cleanedCmd\". Use o número (ex: 3548).")
                }
                val soeIdx = resultText.indexOf("\$\$SOE")
                val eoeIdx = resultText.indexOf("\$\$EOE")
                if (soeIdx < 0 || eoeIdx <= soeIdx) {
                    return@withContext JplResult.Error("Horizons não retornou efemérides para \"$cleanedCmd\" neste período.")
                }

                val dataBlock = resultText.substring(soeIdx + 5, eoeIdx)
                val lines = dataBlock.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()
                val points = lines.mapNotNull { line ->
                    val cols = line.split(",").map { it.trim() }
                    if (cols.size < 8) return@mapNotNull null
                    // Horizons CSV columns for QUANTITIES='1,4,9':
                    // [0]=Date__(UT)__HR:MN, [1]=solar, [2]=lunar, [3]=R.A._(ICRF), [4]=DEC__(ICRF),
                    // [5]=Azi_(a-app), [6]=Elev_(a-app), [7]=APmag, [8]=S-brt
                    HorizonsEphemerisPoint(
                        dateUtc = cols.getOrNull(0).orEmpty(),
                        raStr = formatHorizonsRa(cols.getOrNull(3).orEmpty()),
                        decStr = formatHorizonsDec(cols.getOrNull(4).orEmpty()),
                        azimuthDeg = cols.getOrNull(5)?.toDoubleOrNull(),
                        elevationDeg = cols.getOrNull(6)?.toDoubleOrNull(),
                        apparentMag = cols.getOrNull(7)?.toDoubleOrNull(),
                    )
                }
                if (points.isEmpty()) {
                    JplResult.Error("Nenhuma linha de efeméride pôde ser lida do Horizons.")
                } else {
                    JplResult.Success(points)
                }
            }
        } catch (e: Exception) {
            JplResult.Error("Falha ao consultar Horizons: ${e.localizedMessage ?: "verifique a conexão"}")
        }
    }

    private fun formatHorizonsRa(raw: String): String {
        val parts = raw.trim().split(Regex("\\s+"))
        return if (parts.size == 3) "${parts[0]}h${parts[1]}m${parts[2]}s" else raw.trim()
    }

    private fun formatHorizonsDec(raw: String): String {
        val parts = raw.trim().split(Regex("\\s+"))
        return if (parts.size == 3) "${parts[0]}d${parts[1]}m${parts[2]}s" else raw.trim()
    }
}
