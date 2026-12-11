package io.github.mayhemvc.gamesvault.ui.vault

import androidx.lifecycle.ViewModel
import io.github.mayhemvc.gamesvault.data.VaultRepository
import io.github.mayhemvc.gamesvault.model.VaultGame
import kotlinx.coroutines.flow.StateFlow

class VaultViewModel : ViewModel() {
    val games: StateFlow<List<VaultGame>> = VaultRepository.games
}
