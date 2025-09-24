import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.clientesapp.data.data.local.ClientEntity
import com.example.clientesapp.ClientViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientListScreen(vm: ClientViewModel) {
    // <- o "by" funciona porque coletamos para State
    val lista by vm.clients.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Clientes") },
                actions = {
                    IconButton(onClick = { vm.sync() }) {
                        Icon(Icons.Filled.CloudDownload, contentDescription = "Sincronizar API")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { vm.showDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Adicionar")
            }
        }
    ) { inner ->
        Box(Modifier.padding(inner)) {
            if (lista.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Sem clientes ainda. Toque em + para adicionar.")
                }
            } else {
                LazyColumn(Modifier.fillMaxSize().padding(8.dp)) {
                    items(lista, key = { it.id }) { c ->
                        ClientRow(c, onDelete = { vm.deleteClient(c) })
                    }
                }
            }

            if (vm.showDialog) AddClientDialog(vm)
        }
    }
}

@Composable
private fun ClientRow(c: ClientEntity, onDelete: () -> Unit) {
    ElevatedCard(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    c.nome,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    c.email,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Excluir")
            }
        }
    }
}

@Composable
private fun AddClientDialog(vm: ClientViewModel) {
    AlertDialog(
        onDismissRequest = { vm.showDialog = false },
        confirmButton = {
            TextButton(onClick = { vm.addClient() }) { Text("Salvar") }
        },
        dismissButton = {
            TextButton(onClick = { vm.showDialog = false }) { Text("Cancelar") }
        },
        title = { Text("Novo cliente") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.OutlinedTextField(
                    value = vm.nome,
                    onValueChange = { vm.nome = it },
                    label = { Text("Nome") },
                    singleLine = true
                )
                androidx.compose.material3.OutlinedTextField(
                    value = vm.email,
                    onValueChange = { vm.email = it },
                    label = { Text("E-mail") },
                    singleLine = true
                )
                vm.errorMsg?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    )
}