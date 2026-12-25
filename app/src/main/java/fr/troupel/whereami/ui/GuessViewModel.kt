package fr.troupel.whereami.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import fr.troupel.whereami.WhereAmI
import fr.troupel.whereami.data.COUNTRIES
import fr.troupel.whereami.data.ID_CODE
import fr.troupel.whereami.data.model.Country
import fr.troupel.whereami.domain.GuessTheCountry
import fr.troupel.whereami.domain.findCountryByName
import fr.troupel.whereami.util.jaroWinkler
import fr.troupel.whereami.util.stripAccents
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import org.maplibre.geojson.FeatureCollection

/**
 * ViewModel holding the current [GuessTheCountry] game state.
 */
class GuessViewModel(application: Application) : AndroidViewModel(application) {
    private val settings = (application as WhereAmI).settingsRepository.settings
    private var game: GuessTheCountry = createGame()

    val _confetti = MutableSharedFlow<Unit>(replay = 1, extraBufferCapacity = 1)
    val confetti = _confetti.asSharedFlow()

    private val _guesses = MutableLiveData(game.guesses)

    /** Exposes the list of guessed countries. */
    val guesses: LiveData<List<Country>> = _guesses

    /** Current solution. */
    val solution: Country
        get() = game.solution

    private fun createGame() = settings.value.let { GuessTheCountry(it.difficulty, it.regions) }

    /** Start a new game with the current settings. */
    fun newGame() {
        game = createGame()
        _guesses.value = game.guesses
        Log.d("WAI", "Game: ${game.solution}")
    }

    /**
     * Try to guess a country from its [name].
     * Returns a [CountryGuessResult] describing the result.
     */
    fun guessCountry(name: String): CountryGuessResult {
        val country = findCountryByName(COUNTRIES.values, name, game.solution)

        val isFound = if (country != null) game.guess(country) else false
        if (isFound) launchKonfetties()

        country?.let {
            // update guesses list whenever a country is guessed
            _guesses.value = game.guesses
        }

        val suggestions = if (country == null) COUNTRIES.values.filter {
            val score = jaroWinkler(
                name.trim().stripAccents().lowercase(),
                it.name.trim().stripAccents().lowercase()
            )
            score > .85
        } else emptyList()

        return CountryGuessResult(
            isCountryGuessed = isFound,
            country = country,
            suggestions = suggestions
        )
    }

    /**
     * Update all features in [collection] with their distance to the solution.
     */
    fun updateDistances(collection: FeatureCollection) {
        collection.features()?.forEach { feature ->
            val country = COUNTRIES[feature.getProperty(ID_CODE).asString] ?: return@forEach
            feature.properties()?.addProperty("distance", country.distanceTo[game.solution] ?: -1)
        }
    }

    fun launchKonfetties() {
        _confetti.tryEmit(Unit)
    }
}

/** Result returned when trying to guess a country. */
data class CountryGuessResult(
    val isCountryGuessed: Boolean,
    val country: Country?,
    val suggestions: List<Country> = emptyList(),
)
