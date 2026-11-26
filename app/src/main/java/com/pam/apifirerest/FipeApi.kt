package com.pam.apifirerest

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.okhttp.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class Marca(val codigo: String, val nome: String)

@Serializable
data class Modelo(val codigo: Int, val nome: String)

@Serializable
data class ModelosResponse(val modelos: List<Modelo>)

@Serializable
data class Ano(val codigo: String, val nome: String)

@Serializable
data class Veiculo(
    @SerialName("Valor") val valor: String,
    @SerialName("Marca") val marca: String,
    @SerialName("Modelo") val modelo: String,
    @SerialName("AnoModelo") val anoModelo: Int,
    @SerialName("Combustivel") val combustivel: String,
    @SerialName("CodigoFipe") val codigoFipe: String,
    @SerialName("MesReferencia") val mesReferencia: String
)

class FipeApi {
    private val baseUrl = "https://parallelum.com.br/fipe/api/v1"

    private val client = HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    suspend fun marcas(tipo: String): List<Marca> =
        client.get("$baseUrl/$tipo/marcas").body()

    suspend fun modelos(tipo: String, marca: String): List<Modelo> =
        client.get("$baseUrl/$tipo/marcas/$marca/modelos").body<ModelosResponse>().modelos

    suspend fun anos(tipo: String, marca: String, modelo: Int): List<Ano> =
        client.get("$baseUrl/$tipo/marcas/$marca/modelos/$modelo/anos").body()

    suspend fun valor(tipo: String, marca: String, modelo: Int, ano: String): Veiculo =
        client.get("$baseUrl/$tipo/marcas/$marca/modelos/$modelo/anos/$ano").body()
}
