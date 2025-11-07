package ao.co.isptec.aplm.projecto.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Representa a tabela TagsUser
@Entity
data class UserTagCrossRef(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val tagId: Int
)
