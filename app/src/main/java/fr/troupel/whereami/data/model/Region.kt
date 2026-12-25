package fr.troupel.whereami.data.model

/** Geographic zones a game can be limited to. [unName] is Natural Earth's `REGION_UN`. */
enum class Region(val unName: String) {
    AFRICA("Africa"),
    AMERICAS("Americas"),
    ASIA("Asia"),
    EUROPE("Europe"),
    OCEANIA("Oceania");

    companion object {
        fun fromUnName(unName: String): Region? = entries.find { it.unName == unName }
    }
}
