package fr.troupel.whereami.domain

import android.util.Log
import fr.troupel.whereami.data.COUNTRIES
import fr.troupel.whereami.data.model.Country
import fr.troupel.whereami.data.model.Game
import fr.troupel.whereami.data.model.Region

enum class Difficulty {
    EASY, NORMAL, DIFFICULT, INSANE
}

class GuessTheCountry(
    val difficulty: Difficulty = Difficulty.NORMAL,
    regions: Set<Region> = Region.entries.toSet(),
) : Game("Guess the Country") {
    val solution: Country
    private var _guesses: Array<Country> = emptyArray<Country>()

    val guesses: List<Country>
        get() = _guesses.toList()

    init {
        require(COUNTRIES.isNotEmpty()) {
            "Country list was not initialized. Could not initialize random country to guess."
        }
        solution = solutionCandidates(COUNTRIES.values, difficulty, regions).random()

        Log.i("GuessTheCountry", "Game initialized with country to guess: $solution")
    }

    fun guess(country: Country): Boolean {
        _guesses += country
        return country == solution
    }

}

