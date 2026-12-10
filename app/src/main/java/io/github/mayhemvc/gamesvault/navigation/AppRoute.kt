package io.github.mayhemvc.gamesvault.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

//Todas as rotas estão aqui e não pode criar rota que não existe por isso é sealed
@Serializable
sealed interface AppRoute : NavKey {

    @Serializable
    data object Vault : AppRoute

    @Serializable
    data object Explore : AppRoute

    @Serializable
    data class Detail(val gameId: Int) : AppRoute
}
