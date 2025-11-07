// Em ao/co/isptec/aplm/projecto/util/GeocoderManager.kt
package ao.co.isptec.aplm.projecto.util

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.Locale

// Data class para retornar os dados de forma estruturada
data class AddressDetails(
    val country: String = "Desconhecido",
    val state: String = "Desconhecido", // Província
    val city: String = "Desconhecido",   // Cidade
    val municipality: String = "Desconhecido" // Município
)

class GeocoderManager(private val context: Context) {
    private val geocoder = Geocoder(context, Locale.getDefault())

    // Usamos uma suspend function para não bloquear a thread principal
    // withContext(Dispatchers.IO) é essencial para operações de rede/disco
    suspend fun getAddressDetails(latitude: Double, longitude: Double): AddressDetails? {
        return withContext(Dispatchers.IO) {
            try {
                // A versão mais recente do Android tem uma forma assíncrona,
                // enquanto as mais antigas têm uma síncrona que precisa ser
                // chamada numa thread de I/O.
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    var address: Address? = null
                    geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                        address = addresses.firstOrNull()
                    }
                    // Pequena espera para garantir que o callback foi chamado
                    // (Esta é uma limitação da API de callback)
                    var attempts = 0
                    while (address == null && attempts < 10) {
                        kotlinx.coroutines.delay(100)
                        attempts++
                    }
                    address?.toAddressDetails()
                } else {
                    // Para versões antigas do Android
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()?.toAddressDetails()
                }
            } catch (e: IOException) {
                e.printStackTrace()
                null // Retorna nulo se houver erro de rede ou I/O
            } catch (e: Exception) {
                e.printStackTrace()
                null // Outras exceções
            }
        }
    }

    // Função de extensão para converter um Address do sistema para a nossa data class
    private fun Address.toAddressDetails(): AddressDetails {
        return AddressDetails(
            country = this.countryName ?: "Angola",
            state = this.adminArea ?: "Província Desconhecida", // Província
            city = this.locality ?: "Cidade Desconhecida", // Cidade
            municipality = this.subAdminArea ?: this.locality ?: "Município Desconhecido" // Município
        )
    }
}
