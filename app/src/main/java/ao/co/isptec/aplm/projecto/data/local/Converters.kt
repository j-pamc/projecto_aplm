package ao.co.isptec.aplm.projecto.data.local

import androidx.room.TypeConverter
import ao.co.isptec.aplm.projecto.data.model.AdvertisementStatus

class Converters {
    @TypeConverter
    fun fromAdvertisementStatus(value: AdvertisementStatus): String {
        return value.name
    }

    @TypeConverter
    fun toAdvertisementStatus(value: String): AdvertisementStatus {
        return AdvertisementStatus.valueOf(value)
    }
}
