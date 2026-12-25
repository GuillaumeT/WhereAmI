package fr.troupel.whereami.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import fr.troupel.whereami.WhereAmI
import fr.troupel.whereami.data.Settings
import fr.troupel.whereami.data.model.Region
import fr.troupel.whereami.domain.Difficulty
import kotlinx.coroutines.flow.StateFlow

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = (application as WhereAmI).settingsRepository

    val settings: StateFlow<Settings> = repository.settings

    fun setDifficulty(difficulty: Difficulty) = repository.update { it.copy(difficulty = difficulty) }

    fun setShowBorders(show: Boolean) = repository.update { it.copy(showBorders = show) }

    /** Enables or disables [region]. The last enabled one stays, a game needs countries. */
    fun setRegionEnabled(region: Region, enabled: Boolean) = repository.update {
        val regions = if (enabled) it.regions + region else it.regions - region
        if (regions.isEmpty()) it else it.copy(regions = regions)
    }
}
