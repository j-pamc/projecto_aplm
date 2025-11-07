package ao.co.isptec.aplm.projecto.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tags")
data class Tag(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int, // id user adicionou
    val name: String, // nome
    val createdAt: Long = System.currentTimeMillis(), // criado a
    val isActive: Boolean = true // activo
)
