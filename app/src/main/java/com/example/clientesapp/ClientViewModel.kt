package com.example.clientesapp

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.clientesapp.data.data.ClientRepository
import com.example.clientesapp.data.data.local.ClientEntity
import com.example.clientesapp.di.ServiceLocator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch



class ClientViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = ClientRepository(
        dao = ServiceLocator.provideDb(app).clientDao(),
        api = ServiceLocator.provideApi()
    )


    val clients: StateFlow<List<ClientEntity>> = repo.clients.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptyList()
    )


    var nome by mutableStateOf("")
    var email by mutableStateOf("")
    var showDialog by mutableStateOf(false)
    var errorMsg by mutableStateOf<String?>(null)


    init {
        viewModelScope.launch { repo.seed20IfEmpty() }
    }


    fun addClient() = viewModelScope.launch {
        if (nome.isBlank()) { errorMsg = "Informe o nome"; return@launch }
        if (!email.contains("@")) { errorMsg = "E-mail inválido"; return@launch }


        repo.add(nome.trim(), email.trim())
        nome = ""; email = ""; showDialog = false; errorMsg = null
    }


    fun deleteClient(c: ClientEntity) = viewModelScope.launch { repo.remove(c) }
    fun sync() = viewModelScope.launch { repo.syncFromApi() }
}