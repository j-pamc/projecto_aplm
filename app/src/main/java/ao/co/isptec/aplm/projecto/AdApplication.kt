package ao.co.isptec.aplm.projecto

import android.app.Application
import ao.co.isptec.aplm.projecto.data.local.AppDatabase
import ao.co.isptec.aplm.projecto.data.repository.AdvertisementRepository
import ao.co.isptec.aplm.projecto.data.repository.LocationRepository
import ao.co.isptec.aplm.projecto.data.repository.TagRepository
import ao.co.isptec.aplm.projecto.data.repository.UserRepository
import ao.co.isptec.aplm.projecto.domain.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class AdApplication : Application() {

    // Scope para corrotinas que devem viver durante toda a vida da aplicação
    val applicationScope = CoroutineScope(SupervisorJob())

    // A base de dados agora é criada com o scope da aplicação
    val database by lazy { AppDatabase.getDatabase(this, applicationScope) }
    
    val advertisementRepository by lazy { AdvertisementRepository(database.advertisementDao()) }
    val locationRepository by lazy { LocationRepository(database.locationDao()) }
    val tagRepository by lazy { TagRepository(database.tagDao()) }
    val userRepository by lazy { UserRepository(database.userDao()) }
    val sessionManager by lazy { SessionManager(this) }
}
