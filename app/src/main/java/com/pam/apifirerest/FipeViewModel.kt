package com.pam.apifirerest

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FipeUiState(
    val tipo: String = "carros",
    val marcas: List<Marca> = emptyList(),
    val modelos: List<Modelo> = emptyList(),
    val anos: List<Ano> = emptyList(),
    val marcaSel: Marca? = null,
    val modeloSel: Modelo? = null,
    val anoSel: Ano? = null,
    val veiculo: Veiculo? = null,
    val loading: Boolean = false,
    val erro: String? = null
)

class FipeViewModel(private val api: FipeApi = FipeApi()) : ViewModel() {

    private val _state = MutableStateFlow(FipeUiState())
    val state: StateFlow<FipeUiState> = _state.asStateFlow()

    init {
        carregarMarcas()
    }

    fun selecionarTipo(tipo: String) {
        _state.value = FipeUiState(tipo = tipo)
        carregarMarcas()
    }

    private fun carregarMarcas() = executar {
        val marcas = api.marcas(_state.value.tipo)
        _state.update { it.copy(marcas = marcas) }
    }

    fun selecionarMarca(marca: Marca) {
        // Ao trocar a marca, limpa tudo que depende dela
        _state.update {
            it.copy(
                marcaSel = marca, modeloSel = null, anoSel = null,
                modelos = emptyList(), anos = emptyList(), veiculo = null
            )
        }
        executar {
            val modelos = api.modelos(_state.value.tipo, marca.codigo)
            _state.update { it.copy(modelos = modelos) }
        }
    }

    fun selecionarModelo(modelo: Modelo) {
        val marca = _state.value.marcaSel ?: return
        _state.update {
            it.copy(modeloSel = modelo, anoSel = null, anos = emptyList(), veiculo = null)
        }
        executar {
            val anos = api.anos(_state.value.tipo, marca.codigo, modelo.codigo)
            _state.update { it.copy(anos = anos) }
        }
    }

    fun selecionarAno(ano: Ano) {
        val marca = _state.value.marcaSel ?: return
        val modelo = _state.value.modeloSel ?: return
        _state.update { it.copy(anoSel = ano, veiculo = null) }
        executar {
            val veiculo = api.valor(_state.value.tipo, marca.codigo, modelo.codigo, ano.codigo)
            _state.update { it.copy(veiculo = veiculo) }
        }
    }

    // Roda a chamada em coroutine, controlando loading e erro
    private fun executar(bloco: suspend () -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, erro = null) }
            try {
                bloco()
            } catch (e: Exception) {
                _state.update { it.copy(erro = "Erro: ${e.message}") }
            } finally {
                _state.update { it.copy(loading = false) }
            }
        }
    }
}
