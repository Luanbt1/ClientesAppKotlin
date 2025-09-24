package com.example.clientesapp.data.data.remote

import retrofit2.http.GET


interface ClientApi {
    // Retorna uma lista de “usuários” de teste
    @GET("users")
    suspend fun getUsers(): List<ClientDto>
}