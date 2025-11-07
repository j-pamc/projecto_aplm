package ao.co.isptec.aplm.projecto.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Representa a tabela TagsAnuncio
@Entity
data class AdvertisementTagCrossRef(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val advertisementId: Int,
    val tagId: Int
)
