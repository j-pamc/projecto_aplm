// Em ao/co/isptec/aplm/projecto/util/LocationManager.kt
package ao.co.isptec.aplm.projecto.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.annotation.RequiresPermission
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await

class LocationManager(private val context: Context) {
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    // Verifica se a permissão foi concedida
    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    // Função suspensa para obter a localização atual de forma assíncrona
    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    suspend fun getCurrentLocation(): Location? {
        if (!hasLocationPermission()) {
            return null // Não temos permissão, retornamos nulo
        }

        // Usa o CancellationToken para gerir o timeout e o cancelamento
        val cancellationTokenSource = CancellationTokenSource()
        return try {
            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationTokenSource.token
            ).await() // Usamos await() da biblioteca ktx para trabalhar com coroutines
        } catch (e: Exception) {
            // Aconteceu um erro (ex: localização desligada, timeout, etc)
            e.printStackTrace()
            null
        }
    }
}
