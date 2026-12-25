package fr.troupel.whereami.data

import android.content.Context
import androidx.core.content.edit
import fr.troupel.whereami.data.model.Region
import fr.troupel.whereami.domain.Difficulty
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class Settings(
    val difficulty: Difficulty = Difficulty.NORMAL,
    val showBorders: Boolean = true,
    val regions: Set<Region> = Region.entries.toSet(),
)

/** Player preferences, kept between launches. */
class SettingsRepository(context: Context) {
    private val preferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<Settings> = _settings.asStateFlow()

    fun update(transform: (Settings) -> Settings) {
        val updated = transform(_settings.value)
        _settings.value = updated
        preferences.edit {
            putString(KEY_DIFFICULTY, updated.difficulty.name)
            putBoolean(KEY_SHOW_BORDERS, updated.showBorders)
            putStringSet(KEY_REGIONS, updated.regions.map { it.name }.toSet())
        }
    }

    private fun load(): Settings {
        val default = Settings()
        val difficulty = preferences.getString(KEY_DIFFICULTY, null)
        val regions = preferences.getStringSet(KEY_REGIONS, null)
        return Settings(
            difficulty = Difficulty.entries.find { it.name == difficulty } ?: default.difficulty,
            showBorders = preferences.getBoolean(KEY_SHOW_BORDERS, default.showBorders),
            regions = Region.entries.filter { regions?.contains(it.name) == true }.toSet()
                .ifEmpty { default.regions },
        )
    }

    private companion object {
        const val KEY_DIFFICULTY = "difficulty"
        const val KEY_SHOW_BORDERS = "show_borders"
        const val KEY_REGIONS = "regions"
    }
}
