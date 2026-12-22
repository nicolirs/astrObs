package com.example.data

import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class VisibilityExportRow(
    val data: String,
    val elevacaoGraus: Double?,
    val magnitudeAparente: Double?,
    val objeto: String,
    val observatorio: String,
    val airmass: Double?,
    val horarioPico: String,
    val status: String,
    val fonte: String,
)

/**
 * Pure-Kotlin minimal OOXML (.xlsx) writer using java.util.zip.
 * Generates genuine Excel workbooks with zero external dependencies.
 */
object ExcelExporter {

    fun buildVisibilityWorkbook(rows: List<VisibilityExportRow>): ByteArray {
        val headers = listOf(
            "Datas",
            "Elevação (°)",
            "Magnitude Aparente",
            "Objeto",
            "Observatório",
            "Airmass",
            "Horário Pico (Local)",
            "Status",
            "Fonte",
        )

        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zip ->
            addEntry(zip, "[Content_Types].xml", contentTypesXml())
            addEntry(zip, "_rels/.rels", rootRelsXml())
            addEntry(zip, "xl/workbook.xml", workbookXml("Visibilidade"))
            addEntry(zip, "xl/_rels/workbook.xml.rels", workbookRelsXml())
            addEntry(zip, "xl/styles.xml", stylesXml())
            addEntry(zip, "xl/worksheets/sheet1.xml", sheetXml(headers, rows))
        }
        return out.toByteArray()
    }

    private fun addEntry(zip: ZipOutputStream, name: String, xml: String) {
        zip.putNextEntry(ZipEntry(name))
        zip.write(xml.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }

    private fun contentTypesXml(): String = """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
          <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
          <Default Extension="xml" ContentType="application/xml"/>
          <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
          <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
          <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
        </Types>
    """.trimIndent()

    private fun rootRelsXml(): String = """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
          <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
        </Relationships>
    """.trimIndent()

    private fun workbookXml(sheetName: String): String = """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"
                  xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
          <sheets>
            <sheet name="${escapeXml(sheetName)}" sheetId="1" r:id="rId1"/>
          </sheets>
        </workbook>
    """.trimIndent()

    private fun workbookRelsXml(): String = """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
          <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
          <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
        </Relationships>
    """.trimIndent()

    private fun stylesXml(): String = """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
          <fonts count="2">
            <font><sz val="11"/><name val="Calibri"/></font>
            <font><b/><sz val="11"/><color rgb="FFFFFFFF"/><name val="Calibri"/></font>
          </fonts>
          <fills count="3">
            <fill><patternFill patternType="none"/></fill>
            <fill><patternFill patternType="gray125"/></fill>
            <fill><patternFill patternType="solid"><fgColor rgb="FF0C2D48"/></patternFill></fill>
          </fills>
          <borders count="1"><border><left/><right/><top/><bottom/><diagonal/></border></borders>
          <cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>
          <cellXfs count="2">
            <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
            <xf numFmtId="0" fontId="1" fillId="2" borderId="0" xfId="0" applyFont="1" applyFill="1"/>
          </cellXfs>
        </styleSheet>
    """.trimIndent()

    private fun sheetXml(headers: List<String>, rows: List<VisibilityExportRow>): String {
        val sb = StringBuilder()
        sb.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        sb.append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">""")
        sb.append("<cols>")
        listOf(14, 14, 20, 22, 34, 12, 20, 14, 20).forEachIndexed { idx, w ->
            val col = idx + 1
            sb.append("""<col min="$col" max="$col" width="$w" customWidth="1"/>""")
        }
        sb.append("</cols>")
        sb.append("<sheetData>")

        // Header row
        sb.append("""<row r="1">""")
        headers.forEachIndexed { colIdx, text ->
            val ref = "${colLetter(colIdx)}1"
            sb.append("""<c r="$ref" t="inlineStr" s="1"><is><t>${escapeXml(text)}</t></is></c>""")
        }
        sb.append("</row>")

        // Data rows
        rows.forEachIndexed { idx, row ->
            val r = idx + 2
            sb.append("""<row r="$r">""")
            appendStrCell(sb, colLetter(0), r, row.data)
            appendNumCell(sb, colLetter(1), r, row.elevacaoGraus)
            appendNumCell(sb, colLetter(2), r, row.magnitudeAparente)
            appendStrCell(sb, colLetter(3), r, row.objeto)
            appendStrCell(sb, colLetter(4), r, row.observatorio)
            appendNumCell(sb, colLetter(5), r, row.airmass)
            appendStrCell(sb, colLetter(6), r, row.horarioPico)
            appendStrCell(sb, colLetter(7), r, row.status)
            appendStrCell(sb, colLetter(8), r, row.fonte)
            sb.append("</row>")
        }

        sb.append("</sheetData></worksheet>")
        return sb.toString()
    }

    private fun appendStrCell(sb: StringBuilder, col: String, row: Int, value: String) {
        sb.append("""<c r="$col$row" t="inlineStr"><is><t>${escapeXml(value)}</t></is></c>""")
    }

    private fun appendNumCell(sb: StringBuilder, col: String, row: Int, value: Double?) {
        if (value == null || value.isNaN() || value.isInfinite()) {
            appendStrCell(sb, col, row, "Não informado")
        } else {
            sb.append("""<c r="$col$row"><v>${String.format(java.util.Locale.ROOT, "%.2f", value)}</v></c>""")
        }
    }

    private fun colLetter(index: Int): String = ('A' + index).toString()

    private fun escapeXml(s: String): String = s
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;")

    fun buildGenericWorkbook(
        sheetName: String,
        headers: List<String>,
        rows: List<List<String>>,
    ): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zip ->
            addEntry(zip, "[Content_Types].xml", contentTypesXml())
            addEntry(zip, "_rels/.rels", rootRelsXml())
            addEntry(zip, "xl/workbook.xml", workbookXml(sheetName))
            addEntry(zip, "xl/_rels/workbook.xml.rels", workbookRelsXml())
            addEntry(zip, "xl/styles.xml", stylesXml())
            val sb = StringBuilder()
            sb.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
            sb.append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">""")
            sb.append("<sheetData>")
            sb.append("""<row r="1">""")
            headers.forEachIndexed { colIdx, text ->
                sb.append("""<c r="${colLetter(colIdx)}1" t="inlineStr" s="1"><is><t>${escapeXml(text)}</t></is></c>""")
            }
            sb.append("</row>")
            rows.forEachIndexed { idx, row ->
                val r = idx + 2
                sb.append("""<row r="$r">""")
                row.forEachIndexed { colIdx, cell ->
                    appendStrCell(sb, colLetter(colIdx), r, cell)
                }
                sb.append("</row>")
            }
            sb.append("</sheetData></worksheet>")
            addEntry(zip, "xl/worksheets/sheet1.xml", sb.toString())
        }
        return out.toByteArray()
    }
}
