package ao.co.isptec.aplm.projecto.data.local

import ao.co.isptec.aplm.projecto.data.model.Advertisement
import ao.co.isptec.aplm.projecto.data.model.AdvertisementShare
import ao.co.isptec.aplm.projecto.data.model.AdvertisementStatus
import ao.co.isptec.aplm.projecto.data.model.Location
import ao.co.isptec.aplm.projecto.data.model.Tag
import ao.co.isptec.aplm.projecto.data.model.User
import ao.co.isptec.aplm.projecto.data.model.UserTagCrossRef

object MockData {
    val users = listOf(
        User(id = 1, name = "AdminUser", email = "admin@email.com", passwordHash = "1234", createdAt = 1672531200000, updatedAt = 1672531200000, lastLoginAt = 1672531200000),
        User(id = 2, name = "TestUser", email = "test@email.com", passwordHash = "5678", createdAt = 1672531200000, updatedAt = 1672531200000, lastLoginAt = 1672531200000)
    )

    val tags = listOf(
        Tag(id = 1, userId = 1, name = "Football", createdAt = 1672531200000, isActive = true),
        Tag(id = 2, userId = 1, name = "Pasta", createdAt = 1672531200000, isActive = true),
        Tag(id = 3, userId = 2, name = "Tecnologia", createdAt = 1672531200000, isActive = true),
        Tag(id = 4, userId = 1, name = "Restaurante", createdAt = 1672531200000, isActive = false)
    )

    val locations = listOf(
        Location(id = 1, latitude = -8.8368, longitude = 13.2343, country = "Angola", state = "Luanda", city = "Luanda", municipality = "Luanda", neighborhood = "Centro"),
        Location(id = 2, latitude = -8.9333, longitude = 13.2, country = "Angola", state = "Luanda", city = "Talatona", municipality = "Talatona", neighborhood = "Condomínio X")
    )

    val advertisements = listOf(
        Advertisement(id = 1, userId = 1, locationId = 1, title = "Promoção de Verão", description = "Grandes descontos.", status = AdvertisementStatus.PUBLISHED, startsAt = 1672531200000, expiresAt = 1673136000000, createdAt = 1672531200000, updatedAt = 1672531200000, isFeatured = true),
        Advertisement(id = 2, userId = 2, locationId = 2, title = "Novo Smartphone XPTO", description = "Chegou o novo smartphone.", status = AdvertisementStatus.PUBLISHED, startsAt = 1672617600000, expiresAt = 1673222400000, createdAt = 1672617600000, updatedAt = 1672617600000),
        Advertisement(id = 3, userId = 1, locationId = 1, title = "Rascunho de Teste", description = "Isto é um rascunho.", status = AdvertisementStatus.DRAFT, startsAt = 0, expiresAt = 0, createdAt = 1672704000000, updatedAt = 1672704000000),
        Advertisement(id = 4, userId = 2, locationId = 2, title = "Anúncio Secreto", description = "Partilhado apenas consigo.", status = AdvertisementStatus.PUBLISHED, startsAt = 1672790400000, expiresAt = 1673395200000, createdAt = 1672790400000, updatedAt = 1672790400000)

    )

    val adTags = listOf(
        1 to 1, 1 to 2,
        2 to 3, 2 to 4,
        4 to 4
    )

    val userTags = listOf(
        UserTagCrossRef(userId = 1, tagId = 3),
        UserTagCrossRef(userId = 1, tagId = 2)
    )

    val adShares = listOf(
        AdvertisementShare(advertisementId = 4, sentByUserId = 2, sentToUserId = 1, sentAt = 1672876800000)
    )
}
