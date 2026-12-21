package com.example.data

import java.util.Locale

object CsvHelper {
    private val ignoredColumns = setOf("resumo das observações", "resumo das observacoes")

    fun parseCsv(text: String): List<Map<String, String>> {
        val lines = text
            .removePrefix("\uFEFF")
            .lineSequence()
            .filter { it.isNotBlank() }
            .toList()
        if (lines.size < 2) return emptyList()

        val delimiter = if (lines.first().count { it == ';' } > lines.first().count { it == ',' }) ';' else ','
        val rawHeaders = splitCsvLine(lines.first(), delimiter)

        val validColumnIndices = rawHeaders.mapIndexedNotNull { idx, rawHeader ->
            val header = rawHeader.trim().lowercase(Locale.ROOT)
            val isUnnamed = header.startsWith("unnamed:") || header.isEmpty()
            val isSummary = header in ignoredColumns || header.contains("resumo")
            if (isUnnamed || isSummary || idx >= 18) null else idx to header
        }

        return lines.drop(1).mapNotNull { line ->
            val cells = splitCsvLine(line, delimiter)
            val row = validColumnIndices.associate { (idx, key) ->
                val value = cells.getOrNull(idx)?.trim().orEmpty()
                val cleaned = if (value.equals("nan", true) || value.equals("none", true)) "" else value
                key to cleaned
            }
            if (row.values.all { it.isBlank() }) null else row
        }
    }

    fun parseObservations(text: String): List<Observation> {
        return parseCsv(text).mapNotNull { row ->
            val objeto = row["objeto"].orEmpty()
            if (objeto.isBlank()) return@mapNotNull null
            val dataObs = row["data_obs"].orEmpty()
            val inferredDate = inferDayMonthYear(dataObs)
            Observation(
                objeto = objeto,
                dataObs = dataObs,
                observatorio = row["observatorio"].orEmpty(),
                telescopio = row["telescopio"].orEmpty(),
                instrumento = row["instrumento"].orEmpty(),
                filtros = row["filtros"].orEmpty(),
                tempoExposicaoS = parseDoubleFlexible(row["tempo_exposicao_s"]),
                observador = row["observador"].orEmpty(),
                notas = row["notas"].orEmpty(),
                dia = row["dia"]?.toIntOrNull() ?: inferredDate.first,
                mes = row["mes"]?.toIntOrNull() ?: inferredDate.second,
                ano = row["ano"]?.toIntOrNull() ?: inferredDate.third,
                projeto = row["projeto"].orEmpty(),
                linkObservatorio = row["link_observatorio"].orEmpty(),
                linkFonte = row["link_fonte"].orEmpty(),
                periodoObservado = row["periodo_observado"].orEmpty(),
                tempoObservadoH = parseDoubleFlexible(row["tempo_observado_h"]),
            )
        }
    }

    fun parseObjects(text: String): List<AstroObject> {
        return parseCsv(text).mapNotNull { row ->
            val nome = row["nome"].orEmpty()
            if (nome.isBlank()) return@mapNotNull null
            AstroObject(
                nome = nome,
                ra = row["ra"].orEmpty(),
                dec = row["dec"].orEmpty(),
                tipo = row["tipo"].orEmpty().ifBlank { "Não informado" },
                magnitude = parseDoubleFlexible(row["magnitude"]),
                observatoriosObservados = row["observatorios_observados"].orEmpty(),
                linkFonte = row["link_fonte"].orEmpty(),
                tempoTotalObsH = parseDoubleFlexible(row["tempo_total_obs_h"]) ?: 0.0,
            )
        }
    }

    fun parseObservatories(text: String): List<Observatory> {
        return parseCsv(text).mapNotNull { row ->
            val nome = row["nome"].orEmpty()
            val lat = parseDoubleFlexible(row["latitude"])
            val lon = parseDoubleFlexible(row["longitude"])
            if (nome.isBlank() || lat == null || lon == null) return@mapNotNull null
            Observatory(
                nome = nome,
                latitude = lat,
                longitude = lon,
                altitudeM = parseDoubleFlexible(row["altitude_m"]) ?: 0.0,
                telescopios = row["telescopios"].orEmpty(),
                linkFonte = row["link_fonte"].orEmpty(),
            )
        }
    }

    fun exportObservationsCsv(observations: List<Observation>): String {
        val sb = StringBuilder()
        sb.appendLine("id_obs,objeto,data_obs,observatorio,telescopio,instrumento,filtros,tempo_exposicao_s,observador,notas,dia,mes,ano,projeto,link_observatorio,link_fonte,periodo_observado,tempo_observado_h")
        observations.forEach { obs ->
            sb.appendLine(
                listOf(
                    obs.idObs.toString(),
                    escapeCsv(obs.objeto),
                    escapeCsv(obs.dataObs),
                    escapeCsv(obs.observatorio),
                    escapeCsv(obs.telescopio),
                    escapeCsv(obs.instrumento),
                    escapeCsv(obs.filtros),
                    obs.tempoExposicaoS?.toString().orEmpty(),
                    escapeCsv(obs.observador),
                    escapeCsv(obs.notas),
                    obs.dia?.toString().orEmpty(),
                    obs.mes?.toString().orEmpty(),
                    obs.ano?.toString().orEmpty(),
                    escapeCsv(obs.projeto),
                    escapeCsv(obs.linkObservatorio),
                    escapeCsv(obs.linkFonte),
                    escapeCsv(obs.periodoObservado),
                    obs.tempoObservadoH?.toString().orEmpty(),
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    private fun escapeCsv(value: String): String {
        val sanitized = if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
        return sanitized
    }

    private fun parseDoubleFlexible(raw: String?): Double? {
        if (raw.isNullOrBlank()) return null
        return raw.trim().replace(",", ".").toDoubleOrNull()
    }

    private fun inferDayMonthYear(dataObs: String): Triple<Int?, Int?, Int?> {
        val iso = Regex("""^(\d{4})-(\d{1,2})-(\d{1,2})""").find(dataObs.trim())
        if (iso != null) {
            return Triple(iso.groupValues[3].toIntOrNull(), iso.groupValues[2].toIntOrNull(), iso.groupValues[1].toIntOrNull())
        }
        val br = Regex("""^(\d{1,2})/(\d{1,2})/(\d{4})""").find(dataObs.trim())
        if (br != null) {
            return Triple(br.groupValues[1].toIntOrNull(), br.groupValues[2].toIntOrNull(), br.groupValues[3].toIntOrNull())
        }
        return Triple(null, null, null)
    }

    private fun splitCsvLine(line: String, delimiter: Char): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' -> {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        current.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                c == delimiter && !inQuotes -> {
                    result.add(current.toString())
                    current.clear()
                }
                else -> current.append(c)
            }
            i++
        }
        result.add(current.toString())
        return result
    }
}
