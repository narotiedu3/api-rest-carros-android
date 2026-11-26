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
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.TextButton
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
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

    // inicio da navegação
    var abaSelecionada by remember {
        mutableIntStateOf(0)
    }
    val historico = remember {
        mutableStateListOf<ConsultaHistorico>()
    }
    // registro pag de histórico
    LaunchedEffect(state.veiculo) {
        state.veiculo?.let { v ->

            historico.add(
                ConsultaHistorico(
                    marca = v.marca,
                    modelo = v.modelo,
                    ano = v.anoModelo.toString(),
                    combustivel = v.combustivel,
                    valor = v.valor,
                    data = java.text.SimpleDateFormat(
                        "dd/MM/yyyy, HH:mm",
                        java.util.Locale.getDefault()
                    ).format(java.util.Date())
                )
            )
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Consulta FIPE", style = MaterialTheme.typography.headlineMedium)
        Text("Consulte o valor do seu veículo", style = MaterialTheme.typography.bodySmall)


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
        // navegação
        Navegacao(
            abaSelecionada = abaSelecionada,
            onAbaSelecionada = { abaSelecionada = it },
            quantidadeHistorico = historico.size
        )
        when (abaSelecionada) {

            0 -> {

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
            1 -> {
                HistoryScreen(historico)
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
data class ConsultaHistorico(
    val marca: String,
    val modelo: String,
    val ano: String,
    val combustivel: String,
    val valor: String,
    val data: String
)

// Tela de histórico
@Composable
fun HistoryScreen(
    historico: MutableList<ConsultaHistorico>
) {

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Histórico de consultas",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            TextButton(
                onClick = { historico.clear() },
                enabled = historico.isNotEmpty()
            ) {
                Text("Limpar tudo")
            }
        }

        Text("${historico.size} registro(s) salvo(s)")

        if (historico.isEmpty()) {

            Text("Nenhuma consulta encontrada.")

        } else {

            historico.toList().forEach { consulta ->

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {

                        Text(consulta.marca)

                        Text(
                            consulta.modelo,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "${consulta.ano} • ${consulta.combustivel}"
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Text(
                                consulta.valor,
                                color = Color(0xFF6750A4),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            TextButton(
                                onClick = {
                                    historico.remove(consulta)
                                }
                            ) {
                                Text("Excluir")
                            }
                        }

                        Text(
                            consulta.data,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}

// Função navegação
@Composable
fun Navegacao(
    abaSelecionada: Int,
    onAbaSelecionada: (Int) -> Unit,
    quantidadeHistorico: Int
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Color.White,
                RoundedCornerShape(12.dp)
            )
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        // Botão Consultar
        Button(
            onClick = { onAbaSelecionada(0) },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor =
                    if (abaSelecionada == 0)
                        Color(0xFF6750A4)
                    else Color.White,
                contentColor =
                    if (abaSelecionada == 0)
                        Color.White
                    else Color.Black
            )
        ) {
            Text("Consultar")
        }

        // Botão Histórico
        Button(
            onClick = { onAbaSelecionada(1) },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor =
                    if (abaSelecionada == 1)
                        Color(0xFF6750A4)
                    else Color.White,
                contentColor =
                    if (abaSelecionada == 1)
                        Color.White
                    else Color.Black
            )
        ) {
            Text("Histórico ($quantidadeHistorico)")
        }
    }
}





