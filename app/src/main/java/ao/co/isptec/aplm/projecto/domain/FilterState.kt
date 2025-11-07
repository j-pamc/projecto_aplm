package ao.co.isptec.aplm.projecto.domain

enum class SortOrder { RECENTES, ANTIGOS }

data class FilterState(
    val searchTerm: String = "",
    val isFeatured: Boolean = false,
    val selectedTagIds: Set<Int> = emptySet(),
    val sortOrder: SortOrder = SortOrder.RECENTES
)
