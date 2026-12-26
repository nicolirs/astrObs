package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class NeoApproachRow(
    val designation: String,
    val closeApproachDate: String,
    val distanceAu: Double?,
    val vRelKmS: Double?,
    val absoluteMagH: Double?,
)

data class SmallBodySummaryRow(
    val fullName: String,
    val orbitClass: String,
    val absoluteMagH: Double?,
    val perihelionAu: Double?,
    val eccentricity: Double?,
    val inclinationDeg: Double?,
    val perihelionDate: String,
)

/**
 * Live public NASA/JPL client (no API key required) for:
 * - CNEOS Close Approach Data (NEO approaches)
 * - SBDB Query API (comets and asteroid classes)
 */
object SmallBodiesClient {
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    suspend fun fetchNeoApproaches(limit: Int = 25): JplResult<List<NeoApproachRow>> = withContext(Dispatchers.IO) {
        val url = "https://ssd-api.jpl.nasa.gov/cad.api?dist-max=0.05&date-min=now&sort=date&limit=$limit"
        try {
            val req = Request.Builder().url(url).get().build()
            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    return@withContext JplResult.Error("Erro na API JPL CAD (HTTP ${resp.code}).")
                }
                val json = JSONObject(body)
                val fieldsArr = json.optJSONArray("fields")
                val dataArr = json.optJSONArray("data")
                if (fieldsArr == null || dataArr == null) {
                    return@withContext JplResult.Success(emptyList())
                }
                val idxMap = mutableMapOf<String, Int>()
                for (i in 0 until fieldsArr.length()) {
                    idxMap[fieldsArr.optString(i)] = i
                }
                val rows = mutableListOf<NeoApproachRow>()
                for (r in 0 until dataArr.length()) {
                    val rowArr = dataArr.optJSONArray(r) ?: continue
                    val des = idxMap["des"]?.let { rowArr.optString(it) }.orEmpty()
                    val cd = idxMap["cd"]?.let { rowArr.optString(it) }.orEmpty()
                    val dist = idxMap["dist"]?.let { rowArr.optString(it).toDoubleOrNull() }
                    val vRel = idxMap["v_rel"]?.let { rowArr.optString(it).toDoubleOrNull() }
                    val hMag = idxMap["h"]?.let { rowArr.optString(it).toDoubleOrNull() }
                    rows.add(
                        NeoApproachRow(
                            designation = des,
                            closeApproachDate = cd,
                            distanceAu = dist,
                            vRelKmS = vRel,
                            absoluteMagH = hMag,
                        )
                    )
                }
                JplResult.Success(rows)
            }
        } catch (e: Exception) {
            JplResult.Error("Falha ao consultar aproximações NEO (JPL CAD): ${e.localizedMessage ?: "verifique a conexão"}")
        }
    }

    suspend fun fetchCometsFromSbdb(sortExpr: String = "-tp", limit: Int = 20): JplResult<List<SmallBodySummaryRow>> =
        fetchSbdbQuery(
            url = "https://ssd-api.jpl.nasa.gov/sbdb_query.api?fields=full_name,class,H,q,e,i,tp_cal&sb-kind=c&sort=$sortExpr&limit=$limit"
        )

    suspend fun fetchAsteroidsByClass(sbClass: String, limit: Int = 20): JplResult<List<SmallBodySummaryRow>> =
        fetchSbdbQuery(
            url = "https://ssd-api.jpl.nasa.gov/sbdb_query.api?fields=full_name,class,H,q,e,i,tp_cal&sb-kind=a&sb-class=$sbClass&sort=H&limit=$limit"
        )

    private suspend fun fetchSbdbQuery(url: String): JplResult<List<SmallBodySummaryRow>> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder().url(url).get().build()
            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    return@withContext JplResult.Error("Erro na API JPL SBDB Query (HTTP ${resp.code}).")
                }
                val json = JSONObject(body)
                val fieldsArr = json.optJSONArray("fields")
                val dataArr = json.optJSONArray("data")
                if (fieldsArr == null || dataArr == null) {
                    return@withContext JplResult.Success(emptyList())
                }
                val idxMap = mutableMapOf<String, Int>()
                for (i in 0 until fieldsArr.length()) {
                    idxMap[fieldsArr.optString(i)] = i
                }
                val rows = mutableListOf<SmallBodySummaryRow>()
                for (r in 0 until dataArr.length()) {
                    val rowArr = dataArr.optJSONArray(r) ?: continue
                    rows.add(
                        SmallBodySummaryRow(
                            fullName = idxMap["full_name"]?.let { rowArr.optString(it) }?.trim().orEmpty(),
                            orbitClass = idxMap["class"]?.let { rowArr.optString(it) }?.trim().orEmpty(),
                            absoluteMagH = idxMap["H"]?.let { rowArr.optString(it).toDoubleOrNull() },
                            perihelionAu = idxMap["q"]?.let { rowArr.optString(it).toDoubleOrNull() },
                            eccentricity = idxMap["e"]?.let { rowArr.optString(it).toDoubleOrNull() },
                            inclinationDeg = idxMap["i"]?.let { rowArr.optString(it).toDoubleOrNull() },
                            perihelionDate = idxMap["tp_cal"]?.let { rowArr.optString(it) }?.trim().orEmpty(),
                        )
                    )
                }
                JplResult.Success(rows)
            }
        } catch (e: Exception) {
            JplResult.Error("Falha ao consultar JPL SBDB Query: ${e.localizedMessage ?: "verifique a conexão"}")
        }
    }
}
