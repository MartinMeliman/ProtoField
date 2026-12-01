package cl.duoc.protofield.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.protofield.data.remote.PruebaRemoteRepository
import cl.duoc.protofield.model.HistorialServidorUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

/** Trae del backend (GET api/pruebas) todas las pruebas guardadas en el servidor. */
// El repositorio llega por el constructor (con valor por defecto) para que las pruebas unitarias
// puedan pasarle uno simulado con MockK, sin necesitar el backend.
class HistorialServidorViewModel(
    private val remoto: PruebaRemoteRepository = PruebaRemoteRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(HistorialServidorUiState())
    val estado: StateFlow<HistorialServidorUiState> = _estado

    // Se carga apenas se abre la pantalla
    init {
        cargar()
    }

    fun cargar() {
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            try {
                val pruebas = remoto.listar()   // aquí Retrofit va al backend y Gson arma la lista
                _estado.update { it.copy(pruebas = pruebas, cargando = false) }
            } catch (e: IOException) {
                _estado.update { it.copy(cargando = false, error = "No se pudo conectar con el servidor. Revisa que el backend esté corriendo.") }
            } catch (e: HttpException) {
                _estado.update { it.copy(cargando = false, error = "El servidor respondió con error ${e.code()}.") }
            }
        }
    }
}
