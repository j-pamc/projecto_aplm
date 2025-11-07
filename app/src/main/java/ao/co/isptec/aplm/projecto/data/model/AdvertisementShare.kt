package ao.co.isptec.aplm.projecto.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "advertisement_shares")
data class AdvertisementShare(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val advertisementId: Int, // id anuncio
    val sentByUserId: Int, // id user enviado
    val sentToUserId: Int, // id user que recebe (inferido do contexto)
    val sentAt: Long = System.currentTimeMillis(), // enviado a
    val hasAccepted: Boolean? = null // aceitou (null = pendente, true = aceitou, false = recusou)
)
