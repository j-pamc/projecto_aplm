package ao.co.isptec.aplm.projecto.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "locations")
data class Location(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0, // id localizacao
    val latitude: Double,
    val longitude: Double,
    val country: String, // país
    val state: String, // provincial/estado
    val city: String, // cidade
    val municipality: String, // município
    val neighborhood: String // bairro
)
