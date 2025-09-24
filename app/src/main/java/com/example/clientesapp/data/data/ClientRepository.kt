package com.example.clientesapp.data.data

import com.example.clientesapp.data.data.local.ClientDao
import com.example.clientesapp.data.data.local.ClientEntity
import com.example.clientesapp.data.data.remote.ClientApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first


class ClientRepository(
    private val dao: ClientDao,
    private val api: ClientApi
) {
    val clients: Flow<List<ClientEntity>> = dao.observeAll()


    suspend fun add(nome: String, email: String) {
        dao.upsert(ClientEntity(nome = nome, email = email))
    }


    suspend fun remove(client: ClientEntity) {
        dao.delete(client)
    }


    /**
     * Popula com 20 clientes de exemplo **apenas** se estiver vazio
     */
    suspend fun seed20IfEmpty() {
        val atual = clients.first()
        if (atual.isEmpty()) {
            val seed = (1..20).map { i ->
                ClientEntity(nome = "Cliente $i", email = "cliente$i@exemplo.com")
            }
            dao.upsertAll(seed)
        }
    }


    /**
     * Busca da API e salva/atualiza no Room
     */
    suspend fun syncFromApi() {
        val remoto = api.getUsers()
        val mapeado = remoto.map { dto ->
            ClientEntity(
// deixamos o id do Room autogerar
                nome = dto.name,
                email = dto.email
            )
        }
        dao.upsertAll(mapeado)
    }
}