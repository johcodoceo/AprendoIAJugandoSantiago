package cl.triskeledu.aprendoia.data.repository

import cl.triskeledu.aprendoia.data.remote.ClimaApi
import cl.triskeledu.aprendoia.data.remote.RetoRemoto
import cl.triskeledu.aprendoia.data.remote.RetoRequest
import cl.triskeledu.aprendoia.data.remote.RetosApi

interface RetosOnlineRepository {
    suspend fun listar(): List<RetoRemoto>
    suspend fun crear(request: RetoRequest): RetoRemoto
    suspend fun actualizar(id: Long, request: RetoRequest): RetoRemoto
    suspend fun eliminar(id: Long)
}

class RetosOnlineRepositoryImpl(private val api: RetosApi) : RetosOnlineRepository {
    override suspend fun listar() = api.listar()
    override suspend fun crear(request: RetoRequest) = api.crear(request)
    override suspend fun actualizar(id: Long, request: RetoRequest) = api.actualizar(id, request)
    override suspend fun eliminar(id: Long) = api.eliminar(id)
}

interface ClimaRepository { suspend fun temperaturaActual(): Double }
class ClimaRepositoryImpl(private val api: ClimaApi) : ClimaRepository {
    override suspend fun temperaturaActual(): Double = api.obtenerClima().current.temperatura
}
