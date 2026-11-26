package com.pam.apifirerest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    FipeScreen()
                }
            }
        }
    }
}

@Composable
fun FipeScreen(vm: FipeViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Consulta FIPE", style = MaterialTheme.typography.headlineMedium)

        // Tipo de veículo
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("carros" to "Carros", "motos" to "Motos", "caminhoes" to "Caminhões")
                .forEach { (valor, rotulo) ->
                    FilterChip(
                        selected = state.tipo == valor,
                        onClick = { vm.selecionarTipo(valor) },
                        label = { Text(rotulo) }
                    )
                }
        }

        Dropdown(
            label = "Marca",
            items = state.marcas,
            selected = state.marcaSel,
            texto = { it.nome },
            enabled = state.marcas.isNotEmpty(),
            onSelect = vm::selecionarMarca
        )
        Dropdown(
            label = "Modelo",
            items = state.modelos,
            selected = state.modeloSel,
            texto = { it.nome },
            enabled = state.modelos.isNotEmpty(),
            onSelect = vm::selecionarModelo
        )
        Dropdown(
            label = "Ano",
            items = state.anos,
            selected = state.anoSel,
            texto = { it.nome },
            enabled = state.anos.isNotEmpty(),
            onSelect = vm::selecionarAno
        )

        if (state.loading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        state.erro?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        state.veiculo?.let { v ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(v.valor, style = MaterialTheme.typography.headlineMedium)
                    Text("${v.marca} ${v.modelo}")
                    Text("Ano ${v.anoModelo} • ${v.combustivel}")
                    Text("Código FIPE: ${v.codigoFipe}")
                    Text("Referência: ${v.mesReferencia}")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> Dropdown(
    label: String,
    items: List<T>,
    selected: T?,
    texto: (T) -> String,
    enabled: Boolean,
    onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled) expanded = it }
    ) {
        OutlinedTextField(
            value = selected?.let(texto) ?: "",
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = { Text(texto(item)) },
                    onClick = {
                        onSelect(item)
                        expanded = false
                    }
                )
            }
        }
    }
}
