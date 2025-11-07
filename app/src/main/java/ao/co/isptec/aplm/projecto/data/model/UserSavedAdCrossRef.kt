package ao.co.isptec.aplm.projecto.data.model

import androidx.room.Entity

@Entity(primaryKeys = ["userId", "advertisementId"])
data class UserSavedAdCrossRef(
    val userId: Int,
    val advertisementId: Int
)
