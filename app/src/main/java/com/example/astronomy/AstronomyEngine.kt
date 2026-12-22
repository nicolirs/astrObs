package com.example.astronomy

import com.example.data.AstroObject
import com.example.data.Observatory
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tan

data class DateYmd(val year: Int, val month: Int, val day: Int) : Comparable<DateYmd> {
    override fun compareTo(other: DateYmd): Int {
        return compareValuesBy(this, other, DateYmd::year, DateYmd::month, DateYmd::day)
    }

    fun formatBr(): String = String.format(Locale.ROOT, "%02d/%02d/%04d", day, month, year)
    fun formatIso(): String = String.format(Locale.ROOT, "%04d-%02d-%02d", year, month, day)

    fun plusDays(days: Int): DateYmd {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.set(year, month - 1, day, 12, 0, 0)
        cal.add(Calendar.DAY_OF_MONTH, days)
        return DateYmd(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH),
        )
    }

    companion object {
        fun todayUtc(): DateYmd {
            val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
            return DateYmd(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH),
            )
        }

        fun parse(raw: String): DateYmd? {
            val s = raw.trim()
            val iso = Regex("""^(\d{4})-(\d{1,2})-(\d{1,2})$""").find(s)
            if (iso != null) {
                val y = iso.groupValues[1].toIntOrNull() ?: return null
                val m = iso.groupValues[2].toIntOrNull() ?: return null
                val d = iso.groupValues[3].toIntOrNull() ?: return null
                return if (m in 1..12 && d in 1..31) DateYmd(y, m, d) else null
            }
            val br = Regex("""^(\d{1,2})/(\d{1,2})/(\d{4})$""").find(s)
            if (br != null) {
                val d = br.groupValues[1].toIntOrNull() ?: return null
                val m = br.groupValues[2].toIntOrNull() ?: return null
                val y = br.groupValues[3].toIntOrNull() ?: return null
                return if (m in 1..12 && d in 1..31) DateYmd(y, m, d) else null
            }
            return null
        }

        fun daysBetweenInclusive(start: DateYmd, end: DateYmd, maxDays: Int = 60): List<DateYmd> {
            if (end < start) return listOf(start)
            val list = mutableListOf<DateYmd>()
            var cur = start
            while (cur <= end && list.size < maxDays) {
                list.add(cur)
                cur = cur.plusDays(1)
            }
            return list
        }
    }
}

data class EquatorialCoord(val raDeg: Double, val decDeg: Double)

sealed class CoordParseResult {
    data class Success(val coord: EquatorialCoord) : CoordParseResult()
    data class Error(val message: String) : CoordParseResult()
}

data class NightSample(
    val offsetHoursFromSunsetRef: Double,
    val hourUtc: Double,
    val hourLocal: Double,
    val altitudeDeg: Double,
    val azimuthDeg: Double,
    val airmass: Double?,
    val sunAltitudeDeg: Double,
    val isAstronomicalNight: Boolean,
)

enum class VisibilityStatus(val label: String) {
    VISIBLE("Visível"),
    PARTIAL("Parcial"),
    NOT_VISIBLE("Não visível"),
}

data class NightlyVisibilitySummary(
    val date: DateYmd,
    val maxAltitudeDeg: Double,
    val minAirmass: Double?,
    val peakHourLocal: Double,
    val status: VisibilityStatus,
)

data class ObservatoryVisibilityResult(
    val observatory: Observatory,
    val status: VisibilityStatus,
    val suitableNightsCount: Int,
    val totalNightsChecked: Int,
    val bestNight: DateYmd,
    val maxAltitudeDeg: Double,
    val minAirmass: Double?,
    val sampleSuitableNights: List<DateYmd>,
    val peakHourLocal: Double,
    val visibleHoursBestNight: Double,
    val profile: List<NightSample>,
    val nightlySummaries: List<NightlyVisibilitySummary> = emptyList(),
)

data class ObjectVisibilityResult(
    val astroObject: AstroObject,
    val status: VisibilityStatus,
    val suitableNightsCount: Int,
    val totalNightsChecked: Int,
    val bestNight: DateYmd,
    val maxAltitudeDeg: Double,
    val minAirmass: Double?,
    val visibleHoursBestNight: Double,
    val peakHourLocal: Double,
    val parseError: String? = null,
    val nightlySummaries: List<NightlyVisibilitySummary> = emptyList(),
)

object AstronomyEngine {

    /**
     * Parses RA/Dec strings matching Astropy SkyCoord common formats:
     * - RA: "13h34m24.23s", "13:34:24.23", "13 34 24.23", or decimal degrees "203.6009"
     * - Dec: "-08d19m34.99s", "+26d44m21.22s", "-08:19:34.99", "-8 19 34.99", or decimal degrees "-8.3264"
     */
    fun parseCoordinates(raInput: String, decInput: String): CoordParseResult {
        val raDeg = parseRaToDegrees(raInput)
            ?: return CoordParseResult.Error("RA inválida: \"$raInput\". Use formato 13h34m24.23s, 13:34:24 ou graus decimais.")
        val decDeg = parseDecToDegrees(decInput)
            ?: return CoordParseResult.Error("Dec inválida: \"$decInput\". Use formato -08d19m34.99s, +26:44:21 ou graus decimais.")
        if (raDeg < 0.0 || raDeg >= 360.0) {
            return CoordParseResult.Error("RA fora do intervalo válido (0° a 360°).")
        }
        if (decDeg < -90.0 || decDeg > 90.0) {
            return CoordParseResult.Error("Dec fora do intervalo válido (-90° a +90°).")
        }
        return CoordParseResult.Success(EquatorialCoord(raDeg, decDeg))
    }

    private fun parseRaToDegrees(raw: String): Double? {
        val s = raw.trim().lowercase(Locale.ROOT)
        if (s.isEmpty()) return null

        // Sexagesimal hms: 13h34m24.23s
        val hms = Regex("""^(\d{1,2})\s*h\s*(\d{1,2})?\s*m?\s*(\d+(?:\.\d+)?)?\s*s?$""").find(s)
        if (hms != null) {
            val h = hms.groupValues[1].toDoubleOrNull() ?: return null
            val m = hms.groupValues[2].toDoubleOrNull() ?: 0.0
            val sec = hms.groupValues[3].toDoubleOrNull() ?: 0.0
            if (h >= 24.0 || m >= 60.0 || sec >= 60.0) return null
            return (h + m / 60.0 + sec / 3600.0) * 15.0
        }

        // Colon or space separated hours: 13:34:24.23
        val colon = Regex("""^(\d{1,2})[:\s]+(\d{1,2})(?:[:\s]+(\d+(?:\.\d+)?))?$""").find(s)
        if (colon != null) {
            val h = colon.groupValues[1].toDoubleOrNull() ?: return null
            val m = colon.groupValues[2].toDoubleOrNull() ?: return null
            val sec = colon.groupValues[3].toDoubleOrNull() ?: 0.0
            if (h >= 24.0 || m >= 60.0 || sec >= 60.0) return null
            return (h + m / 60.0 + sec / 3600.0) * 15.0
        }

        // Decimal degrees
        val deg = s.replace(",", ".").removeSuffix("d").removeSuffix("°").toDoubleOrNull()
        return deg?.let { normalizeDeg360(it) }
    }

    private fun parseDecToDegrees(raw: String): Double? {
        val s = raw.trim().lowercase(Locale.ROOT).replace("−", "-")
        if (s.isEmpty()) return null

        // Sexagesimal dms: -08d19m34.99s
        val dms = Regex("""^([+-]?)(\d{1,2})\s*[d°]\s*(\d{1,2})?\s*[m'′]?\s*(\d+(?:\.\d+)?)?\s*[s"″]?$""").find(s)
        if (dms != null) {
            val sign = if (dms.groupValues[1] == "-") -1.0 else 1.0
            val d = dms.groupValues[2].toDoubleOrNull() ?: return null
            val m = dms.groupValues[3].toDoubleOrNull() ?: 0.0
            val sec = dms.groupValues[4].toDoubleOrNull() ?: 0.0
            if (d > 90.0 || m >= 60.0 || sec >= 60.0) return null
            return sign * (d + m / 60.0 + sec / 3600.0)
        }

        // Colon or space separated: -08:19:34.99
        val colon = Regex("""^([+-]?)(\d{1,2})[:\s]+(\d{1,2})(?:[:\s]+(\d+(?:\.\d+)?))?$""").find(s)
        if (colon != null) {
            val sign = if (colon.groupValues[1] == "-") -1.0 else 1.0
            val d = colon.groupValues[2].toDoubleOrNull() ?: return null
            val m = colon.groupValues[3].toDoubleOrNull() ?: return null
            val sec = colon.groupValues[4].toDoubleOrNull() ?: 0.0
            if (d > 90.0 || m >= 60.0 || sec >= 60.0) return null
            return sign * (d + m / 60.0 + sec / 3600.0)
        }

        // Decimal degrees
        return s.replace(",", ".").removeSuffix("d").removeSuffix("°").toDoubleOrNull()
    }

    fun formatLocalHour(hour: Double): String {
        val norm = ((hour % 24.0) + 24.0) % 24.0
        val h = norm.toInt()
        val m = ((norm - h) * 60.0).toInt().coerceIn(0, 59)
        return String.format(Locale.ROOT, "%02d:%02d", h, m)
    }

    fun formatAirmass(airmass: Double?): String {
        return if (airmass == null || airmass > 15.0) "—" else String.format(Locale.ROOT, "%.2f", airmass)
    }

    /**
     * Evaluates visibility of a single target across all observatories over [startDate..endDate].
     */
    fun analyzeObjectAcrossObservatories(
        coord: EquatorialCoord,
        observatories: List<Observatory>,
        startDate: DateYmd,
        endDate: DateYmd,
        minElevationDeg: Double,
    ): List<ObservatoryVisibilityResult> {
        val dates = DateYmd.daysBetweenInclusive(startDate, endDate, maxDays = 45)
        return observatories.map { obs ->
            var bestNight = dates.first()
            var overallMaxAlt = -90.0
            var overallBestProfile: List<NightSample> = emptyList()
            var overallPeakLocal = 0.0
            var overallVisibleHours = 0.0
            val suitableDates = mutableListOf<DateYmd>()
            val nightlySummaries = mutableListOf<NightlyVisibilitySummary>()

            for (date in dates) {
                val profile = computeNightProfile(coord, obs.latitude, obs.longitude, date)
                val astroPoints = profile.filter { it.isAstronomicalNight }
                val peak = astroPoints.maxByOrNull { it.altitudeDeg }
                val visibleCount = astroPoints.count { it.altitudeDeg >= minElevationDeg }
                val visibleHours = visibleCount * NIGHT_STEP_HOURS
                val peakAlt = peak?.altitudeDeg ?: -90.0
                val nightStatus = when {
                    visibleCount > 0 && peakAlt >= minElevationDeg + 5.0 -> VisibilityStatus.VISIBLE
                    visibleCount > 0 -> VisibilityStatus.PARTIAL
                    else -> VisibilityStatus.NOT_VISIBLE
                }

                nightlySummaries.add(
                    NightlyVisibilitySummary(
                        date = date,
                        maxAltitudeDeg = peakAlt,
                        minAirmass = if (peakAlt > 1.0) computeAirmass(peakAlt) else null,
                        peakHourLocal = peak?.hourLocal ?: 0.0,
                        status = nightStatus,
                    )
                )

                if (visibleCount > 0) {
                    suitableDates.add(date)
                }

                if (peakAlt > overallMaxAlt || overallBestProfile.isEmpty()) {
                    overallMaxAlt = peakAlt
                    bestNight = date
                    overallBestProfile = profile
                    overallPeakLocal = peak?.hourLocal ?: 0.0
                    overallVisibleHours = visibleHours
                }
            }

            val status = when {
                suitableDates.isNotEmpty() && overallMaxAlt >= minElevationDeg + 5.0 -> VisibilityStatus.VISIBLE
                suitableDates.isNotEmpty() -> VisibilityStatus.PARTIAL
                else -> VisibilityStatus.NOT_VISIBLE
            }
            val minAirmass = if (overallMaxAlt > 1.0) computeAirmass(overallMaxAlt) else null

            ObservatoryVisibilityResult(
                observatory = obs,
                status = status,
                suitableNightsCount = suitableDates.size,
                totalNightsChecked = dates.size,
                bestNight = bestNight,
                maxAltitudeDeg = overallMaxAlt,
                minAirmass = minAirmass,
                sampleSuitableNights = suitableDates.take(5),
                peakHourLocal = overallPeakLocal,
                visibleHoursBestNight = overallVisibleHours,
                profile = overallBestProfile,
                nightlySummaries = nightlySummaries,
            )
        }.sortedByDescending { it.maxAltitudeDeg }
    }

    /**
     * Evaluates visibility of all catalog objects from one observatory over [startDate..endDate].
     */
    fun analyzeCatalogForObservatory(
        objects: List<AstroObject>,
        observatory: Observatory,
        startDate: DateYmd,
        endDate: DateYmd,
        minElevationDeg: Double,
    ): List<ObjectVisibilityResult> {
        val dates = DateYmd.daysBetweenInclusive(startDate, endDate, maxDays = 30)
        return objects.map { obj ->
            when (val parsed = parseCoordinates(obj.ra, obj.dec)) {
                is CoordParseResult.Error -> ObjectVisibilityResult(
                    astroObject = obj,
                    status = VisibilityStatus.NOT_VISIBLE,
                    suitableNightsCount = 0,
                    totalNightsChecked = dates.size,
                    bestNight = dates.first(),
                    maxAltitudeDeg = -90.0,
                    minAirmass = null,
                    visibleHoursBestNight = 0.0,
                    peakHourLocal = 0.0,
                    parseError = parsed.message,
                )
                is CoordParseResult.Success -> {
                    var bestNight = dates.first()
                    var maxAlt = -90.0
                    var peakLocal = 0.0
                    var bestHours = 0.0
                    var suitableCount = 0
                    val nightlySummaries = mutableListOf<NightlyVisibilitySummary>()

                    for (date in dates) {
                        val profile = computeNightProfile(parsed.coord, observatory.latitude, observatory.longitude, date)
                        val astroPoints = profile.filter { it.isAstronomicalNight }
                        val peak = astroPoints.maxByOrNull { it.altitudeDeg }
                        val visCount = astroPoints.count { it.altitudeDeg >= minElevationDeg }
                        val peakAlt = peak?.altitudeDeg ?: -90.0
                        val nightStatus = when {
                            visCount > 0 && peakAlt >= minElevationDeg + 5.0 -> VisibilityStatus.VISIBLE
                            visCount > 0 -> VisibilityStatus.PARTIAL
                            else -> VisibilityStatus.NOT_VISIBLE
                        }
                        nightlySummaries.add(
                            NightlyVisibilitySummary(
                                date = date,
                                maxAltitudeDeg = peakAlt,
                                minAirmass = if (peakAlt > 1.0) computeAirmass(peakAlt) else null,
                                peakHourLocal = peak?.hourLocal ?: 0.0,
                                status = nightStatus,
                            )
                        )
                        if (visCount > 0) suitableCount++
                        if (peakAlt > maxAlt) {
                            maxAlt = peakAlt
                            bestNight = date
                            peakLocal = peak?.hourLocal ?: 0.0
                            bestHours = visCount * NIGHT_STEP_HOURS
                        }
                    }

                    val status = when {
                        suitableCount > 0 && maxAlt >= minElevationDeg + 5.0 -> VisibilityStatus.VISIBLE
                        suitableCount > 0 -> VisibilityStatus.PARTIAL
                        else -> VisibilityStatus.NOT_VISIBLE
                    }
                    ObjectVisibilityResult(
                        astroObject = obj,
                        status = status,
                        suitableNightsCount = suitableCount,
                        totalNightsChecked = dates.size,
                        bestNight = bestNight,
                        maxAltitudeDeg = maxAlt,
                        minAirmass = if (maxAlt > 1.0) computeAirmass(maxAlt) else null,
                        visibleHoursBestNight = bestHours,
                        peakHourLocal = peakLocal,
                        nightlySummaries = nightlySummaries,
                    )
                }
            }
        }.sortedWith(
            compareByDescending<ObjectVisibilityResult> { it.suitableNightsCount > 0 }
                .thenByDescending { it.maxAltitudeDeg }
        )
    }

    /**
     * Computes a 14-hour observing window from 17:00 local solar time to 07:00 next morning
     * in 15-minute increments for accurate twilight shading and airmass plotting.
     */
    fun computeNightProfile(
        coord: EquatorialCoord,
        latDeg: Double,
        lonDeg: Double,
        nightStartDate: DateYmd,
    ): List<NightSample> {
        val tzOffsetHours = (lonDeg / 15.0).let { Math.round(it).toDouble() }
        val startLocalHour = 17.0
        val totalHours = 14.0
        val steps = (totalHours / NIGHT_STEP_HOURS).toInt()
        val samples = mutableListOf<NightSample>()

        val baseJd = julianDate(nightStartDate.year, nightStartDate.month, nightStartDate.day, 0.0)
        for (i in 0..steps) {
            val offsetH = i * NIGHT_STEP_HOURS
            val localHour = startLocalHour + offsetH
            val utcHour = localHour - tzOffsetHours
            val jd = baseJd + utcHour / 24.0

            val targetAltAz = equatorialToAltAz(coord.raDeg, coord.decDeg, latDeg, lonDeg, jd)
            val sunEq = sunEquatorialPosition(jd)
            val sunAltAz = equatorialToAltAz(sunEq.raDeg, sunEq.decDeg, latDeg, lonDeg, jd)

            val alt = targetAltAz.first
            val airmass = if (alt > 5.0) computeAirmass(alt) else null
            samples.add(
                NightSample(
                    offsetHoursFromSunsetRef = offsetH,
                    hourUtc = ((utcHour % 24.0) + 24.0) % 24.0,
                    hourLocal = ((localHour % 24.0) + 24.0) % 24.0,
                    altitudeDeg = alt,
                    azimuthDeg = targetAltAz.second,
                    airmass = airmass,
                    sunAltitudeDeg = sunAltAz.first,
                    isAstronomicalNight = sunAltAz.first <= -18.0,
                )
            )
        }
        return samples
    }

    /**
     * Kasten & Young (1989) airmass approximation.
     */
    fun computeAirmass(altitudeDeg: Double): Double? {
        if (altitudeDeg <= 0.5) return null
        val zDeg = 90.0 - altitudeDeg
        val denom = sin(Math.toRadians(altitudeDeg)) + 0.50572 * (altitudeDeg + 6.07995).pow(-1.6364)
        val x = 1.0 / denom
        return if (zDeg > 89.0 || x > 15.0) null else x
    }

    /**
     * Julian Date (Meeus Astronomical Algorithms Ch. 7).
     */
    fun julianDate(year: Int, month: Int, day: Int, utHours: Double): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + utHours / 24.0 + b - 1524.5
    }

    /**
     * Greenwich Mean Sidereal Time in degrees (Meeus Ch. 12).
     */
    private fun gmstDeg(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        val theta = 280.46061837 +
            360.98564736629 * (jd - 2451545.0) +
            0.000387933 * t * t -
            (t * t * t) / 38710000.0
        return normalizeDeg360(theta)
    }

    /**
     * Converts equatorial coordinates (RA/Dec in degrees) to horizontal (Alt, Az in degrees).
     */
    private fun equatorialToAltAz(
        raDeg: Double,
        decDeg: Double,
        latDeg: Double,
        lonDeg: Double,
        jd: Double,
    ): Pair<Double, Double> {
        val lstDeg = normalizeDeg360(gmstDeg(jd) + lonDeg)
        val haRad = Math.toRadians(normalizeDeg360(lstDeg - raDeg))
        val decRad = Math.toRadians(decDeg)
        val latRad = Math.toRadians(latDeg)

        val sinAlt = sin(decRad) * sin(latRad) + cos(decRad) * cos(latRad) * cos(haRad)
        val altRad = asin(sinAlt.coerceIn(-1.0, 1.0))

        val y = -sin(haRad)
        val x = tan(decRad) * cos(latRad) - sin(latRad) * cos(haRad)
        val azDeg = normalizeDeg360(Math.toDegrees(atan2(y, x)))

        return Math.toDegrees(altRad) to azDeg
    }

    /**
     * Low-precision solar equatorial position (~0.01° accuracy, Meeus Ch. 25) for twilight timing.
     */
    private fun sunEquatorialPosition(jd: Double): EquatorialCoord {
        val n = jd - 2451545.0
        val l = normalizeDeg360(280.460 + 0.9856474 * n)
        val g = Math.toRadians(normalizeDeg360(357.528 + 0.9856003 * n))
        val lambdaDeg = normalizeDeg360(l + 1.915 * sin(g) + 0.020 * sin(2.0 * g))
        val epsilonRad = Math.toRadians(23.439 - 0.0000004 * n)
        val lambdaRad = Math.toRadians(lambdaDeg)

        val raRad = atan2(cos(epsilonRad) * sin(lambdaRad), cos(lambdaRad))
        val decRad = asin((sin(epsilonRad) * sin(lambdaRad)).coerceIn(-1.0, 1.0))
        return EquatorialCoord(
            raDeg = normalizeDeg360(Math.toDegrees(raRad)),
            decDeg = Math.toDegrees(decRad),
        )
    }

    private fun normalizeDeg360(deg: Double): Double {
        var r = deg % 360.0
        if (r < 0.0) r += 360.0
        return r
    }

    private const val NIGHT_STEP_HOURS = 0.25
}
