package ao.co.isptec.aplm.projecto.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "advertisements")
data class Advertisement(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val locationId: Int,
    val title: String,
    val description: String,
    val startsAt: Long,
    val expiresAt: Long,
    val isOnServer: Boolean = false,
    val status: AdvertisementStatus = AdvertisementStatus.DRAFT,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isFeatured: Boolean = false // Novo campo para o filtro "Destaque"
)
