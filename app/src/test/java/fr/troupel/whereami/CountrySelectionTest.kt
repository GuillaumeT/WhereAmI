package fr.troupel.whereami

import fr.troupel.whereami.data.model.Country
import fr.troupel.whereami.data.model.Region
import fr.troupel.whereami.domain.Difficulty
import fr.troupel.whereami.domain.findCountryByName
import fr.troupel.whereami.domain.solutionCandidates
import org.junit.Assert.assertEquals
import org.junit.Test

class CountrySelectionTest {
    private fun country(iso: String, name: String, popRank: Int, region: Region) =
        Country(iso, name, popRank = popRank, region = region)

    private val india = country("IND", "Inde", 18, Region.ASIA)
    private val bhutan = country("BTN", "Bhoutan", 11, Region.ASIA)
    private val australia = country("AUS", "Australie", 15, Region.OCEANIA)
    private val nauru = country("NRU", "Nauru", 6, Region.OCEANIA)
    private val saintMartin = country("MAF", "Saint-Martin", 7, Region.AMERICAS)
    private val sintMaarten = country("SXM", "Saint-Martin", 7, Region.AMERICAS)
    private val countries = listOf(india, bhutan, australia, nauru, saintMartin, sintMaarten)
    private val all = Region.entries.toSet()

    private fun candidates(difficulty: Difficulty, regions: Set<Region>) =
        solutionCandidates(countries, difficulty, regions).toSet()

    @Test
    fun difficultyFiltersOnPopulation() {
        assertEquals(setOf(india), candidates(Difficulty.EASY, all))
        assertEquals(setOf(india, bhutan, australia), candidates(Difficulty.NORMAL, all))
        assertEquals(countries.toSet(), candidates(Difficulty.DIFFICULT, all))
        assertEquals(setOf(nauru, saintMartin, sintMaarten), candidates(Difficulty.INSANE, all))
    }

    @Test
    fun onlyEnabledRegionsAreUsed() {
        assertEquals(setOf(india, bhutan), candidates(Difficulty.NORMAL, setOf(Region.ASIA)))
        assertEquals(setOf(australia, nauru), candidates(Difficulty.DIFFICULT, setOf(Region.OCEANIA)))
    }

    @Test
    fun emptyCombinationFallsBackToTheClosestRankOfTheRegion() {
        assertEquals(setOf(australia), candidates(Difficulty.EASY, setOf(Region.OCEANIA)))
        assertEquals(setOf(bhutan), candidates(Difficulty.INSANE, setOf(Region.ASIA)))
    }

    @Test
    fun solutionWinsWhenTwoCountriesShareItsName() {
        assertEquals("SXM", findCountryByName(countries, " saint-martin", sintMaarten)?.iso)
        assertEquals("MAF", findCountryByName(countries, "Saint-Martin", saintMartin)?.iso)
        assertEquals(null, findCountryByName(countries, "Atlantide", india))
    }
}
