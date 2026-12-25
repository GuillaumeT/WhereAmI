package fr.troupel.whereami.domain

import fr.troupel.whereami.data.model.Country
import fr.troupel.whereami.data.model.Region
import fr.troupel.whereami.util.stripAccents

/**
 * Countries that can be the solution of a game.
 *
 * Some combinations match nothing (no country of Oceania is populated enough for
 * [Difficulty.EASY]): the closest population ranks of the chosen [regions] are used then.
 */
fun solutionCandidates(
    countries: Collection<Country>,
    difficulty: Difficulty,
    regions: Set<Region>,
): List<Country> {
    val inRegions = countries.filter { it.region in regions }.ifEmpty { countries.toList() }
    fun rank(country: Country) = country.popRank ?: 0

    return inRegions.filter {
        when (difficulty) {
            Difficulty.EASY -> rank(it) >= 17
            Difficulty.NORMAL -> rank(it) >= 11
            Difficulty.DIFFICULT -> true // any country is accepted
            Difficulty.INSANE -> rank(it) <= 10
        }
    }.ifEmpty {
        val closest = if (difficulty == Difficulty.INSANE) inRegions.minOf(::rank) else inRegions.maxOf(::rank)
        inRegions.filter { rank(it) == closest }
    }
}

/**
 * The country called [name], ignoring case and accents. Two countries can share a name (both
 * parts of Saint-Martin): the [solution] wins then, or it could never be found.
 */
fun findCountryByName(
    countries: Collection<Country>,
    name: String,
    solution: Country,
): Country? {
    fun normalize(value: String) = value.trim().stripAccents().lowercase()

    val matches = countries.filter { normalize(it.name) == normalize(name) }
    return matches.find { it == solution } ?: matches.firstOrNull()
}
