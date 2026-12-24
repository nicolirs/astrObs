package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "objetos")
data class AstroObject(
    @PrimaryKey(autoGenerate = true) val idObjeto: Long = 0,
    val nome: String,
    val ra: String,
    val dec: String,
    val tipo: String,
    val magnitude: Double?,
    val observatoriosObservados: String,
    val linkFonte: String,
    val tempoTotalObsH: Double,
)

@Entity(tableName = "observatorios")
data class Observatory(
    @PrimaryKey(autoGenerate = true) val idObservatorio: Long = 0,
    val nome: String,
    val latitude: Double,
    val longitude: Double,
    val altitudeM: Double,
    val telescopios: String,
    val linkFonte: String,
)

@Entity(tableName = "observacoes")
data class Observation(
    @PrimaryKey(autoGenerate = true) val idObs: Long = 0,
    val objeto: String,
    val dataObs: String,
    val observatorio: String,
    val telescopio: String,
    val instrumento: String,
    val filtros: String,
    val tempoExposicaoS: Double?,
    val observador: String,
    val notas: String,
    val dia: Int?,
    val mes: Int?,
    val ano: Int?,
    val projeto: String,
    val linkObservatorio: String,
    val linkFonte: String,
    val periodoObservado: String,
    val tempoObservadoH: Double?,
)

@Entity(tableName = "group_articles")
data class GroupArticle(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val targetCollaboratorsNote: String,
    val overleafUrl: String,
    val driveUrl: String,
    val allowedEmailsCsv: String,
    val notes: String = "",
)

fun GroupArticle.allowedEmailsList(): List<String> =
    allowedEmailsCsv
        .split(",", ";", "\n")
        .map { it.trim().lowercase() }
        .filter { it.isNotEmpty() }
        .distinct()

fun String?.orNotInformed(): String {
    val trimmed = this?.trim().orEmpty()
    return if (trimmed.isEmpty() || trimmed.equals("nan", ignoreCase = true) || trimmed.equals("null", ignoreCase = true)) {
        "Não informado"
    } else {
        trimmed
    }
}
