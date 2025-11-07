package ao.co.isptec.aplm.projecto.data.model

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

data class AdvertisementWithTags(
    @Embedded val advertisement: Advertisement,
    @Relation(
        parentColumn = "id",
        entity = Tag::class,
        entityColumn = "id",
        associateBy = Junction(
            value = AdvertisementTagCrossRef::class,
            parentColumn = "advertisementId",
            entityColumn = "tagId"
        )
    )
    val tags: List<Tag>
)
