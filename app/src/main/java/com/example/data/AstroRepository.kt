package com.example.data

import kotlinx.coroutines.flow.Flow

class AstroRepository(
    private val objectDao: AstroObjectDao,
    private val observatoryDao: ObservatoryDao,
    private val observationDao: ObservationDao,
) {
    val objects: Flow<List<AstroObject>> = objectDao.getAllObjects()
    val observatories: Flow<List<Observatory>> = observatoryDao.getAllObservatories()
    val observations: Flow<List<Observation>> = observationDao.getAllObservations()

    suspend fun ensureSeeded() {
        if (observatoryDao.count() == 0) {
            observatoryDao.insertAll(
                listOf(
                    Observatory(
                        nome = "Observatório do Pico dos Dias (OPD)",
                        latitude = -22.5344,
                        longitude = -45.5825,
                        altitudeM = 1864.0,
                        telescopios = "Boller & Chivens 0.6m (F/6.7), Perkin-Elmer 1.6m, Zeiss 0.6m",
                        linkFonte = "https://www.gov.br/lna/pt-br/composicao-1/opd",
                    ),
                    Observatory(
                        nome = "Goytacazes",
                        latitude = -21.7545,
                        longitude = -41.3244,
                        altitudeM = 14.0,
                        telescopios = "Telescópio Goytacazes",
                        linkFonte = "",
                    ),
                    Observatory(
                        nome = "OASI",
                        latitude = -8.7272,
                        longitude = -38.6833,
                        altitudeM = 292.0,
                        telescopios = "Telescópio 1.0m",
                        linkFonte = "",
                    ),
                )
            )
        }
        if (objectDao.count() == 0) {
            objectDao.insertAll(
                listOf(
                    AstroObject(
                        nome = "3548 Eurybates",
                        ra = "13h34m24.23s",
                        dec = "-08d19m34.99s",
                        tipo = "Asteroide",
                        magnitude = 16.8,
                        observatoriosObservados = "",
                        linkFonte = "",
                        tempoTotalObsH = 0.0,
                    ),
                    AstroObject(
                        nome = "623 Chimaera",
                        ra = "11h41m35.38s",
                        dec = "-04d35m07.01s",
                        tipo = "Asteroide",
                        magnitude = 14.2,
                        observatoriosObservados = "",
                        linkFonte = "",
                        tempoTotalObsH = 0.0,
                    ),
                    AstroObject(
                        nome = "13294 Rockox",
                        ra = "07h01m11.42s",
                        dec = "+26d44m21.22s",
                        tipo = "Asteroide",
                        magnitude = 17.4,
                        observatoriosObservados = "",
                        linkFonte = "",
                        tempoTotalObsH = 0.0,
                    ),
                )
            )
        }
    }

    suspend fun addObject(obj: AstroObject): Long = objectDao.insert(obj)
    suspend fun deleteObject(obj: AstroObject) = objectDao.delete(obj)
    suspend fun importObjects(list: List<AstroObject>) = objectDao.insertAll(list)

    suspend fun addObservatory(obs: Observatory): Long = observatoryDao.insert(obs)
    suspend fun deleteObservatory(obs: Observatory) = observatoryDao.delete(obs)
    suspend fun importObservatories(list: List<Observatory>) = observatoryDao.insertAll(list)

    suspend fun addObservation(observation: Observation): Long = observationDao.insert(observation)
    suspend fun deleteObservation(observation: Observation) = observationDao.delete(observation)
    suspend fun importObservations(list: List<Observation>) = observationDao.insertAll(list)
}
