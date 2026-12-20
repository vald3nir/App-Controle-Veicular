package com.vald3nir.controleveicular.presentation.features.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.vald3nir.controleveicular.domain.models.CategoriaLancamento
import com.vald3nir.controleveicular.presentation.features.lancamentos.FormularioScreen
import com.vald3nir.controleveicular.presentation.features.lancamentos.LancamentosScreen
import com.vald3nir.controleveicular.presentation.features.relatorio.RelatorioScreen
import com.vald3nir.controleveicular.presentation.features.veiculo.VeiculoScreen
import com.vald3nir.controleveicular.presentation.features.veiculos.VeiculosScreen
import com.vald3nir.controleveicular.presentation.navigation.Rotas
import com.vald3nir.toolkit.designsystem.components.containers.ToolkitBackground
import com.vald3nir.toolkit.designsystem.components.containers.ToolkitGradientBackground
import com.vald3nir.toolkit.designsystem.templates.ToolkitScaffold
import com.vald3nir.toolkit.designsystem.theme.providers.LocalGradientColors

@Composable
internal fun AppScreen(viewModel: AppViewModel = hiltViewModel()) {
    val snackBarHostState = remember { SnackbarHostState() }
    val navController: NavHostController = rememberNavController()

    LaunchedEffect(Unit) {
        viewModel.messageObserver().collect { message ->
            if (message.isNotEmpty()) {
                snackBarHostState.showSnackbar(
                    message = message,
                    duration = SnackbarDuration.Short
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.navigateObserver().collect {
            navController.popBackStack()
        }
    }

    ToolkitBackground(modifier = Modifier) {
        ToolkitGradientBackground(gradientColors = LocalGradientColors.current) {
            ToolkitScaffold(snackBarHostState = snackBarHostState) {
                AppNavigation(navController = navController)
            }
        }
    }
}

private val argumentoVeiculo = navArgument(Rotas.ARG_VEICULO) { type = NavType.LongType }

private fun NavBackStackEntry.veiculoId(): Long = arguments?.getLong(Rotas.ARG_VEICULO) ?: 0L

@Composable
private fun AppNavigation(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Rotas.VEICULOS,
        modifier = Modifier.fillMaxSize(),
    ) {
        composable(Rotas.VEICULOS) {
            VeiculosScreen(
                onAbrirVeiculo = { id -> navController.navigate(Rotas.veiculo(id)) },
            )
        }

        composable(Rotas.VEICULO, arguments = listOf(argumentoVeiculo)) { entry ->
            val veiculoId = entry.veiculoId()
            VeiculoScreen(
                onVoltar = { navController.popBackStack() },
                onAbrirCategoria = { categoria ->
                    navController.navigate(Rotas.lancamentos(veiculoId, categoria))
                },
                onAbrirRelatorio = { navController.navigate(Rotas.relatorio(veiculoId)) },
            )
        }

        composable(Rotas.LANCAMENTOS, arguments = listOf(argumentoVeiculo)) { entry ->
            val veiculoId = entry.veiculoId()
            val categoria = CategoriaLancamento.valueOf(
                checkNotNull(entry.arguments?.getString(Rotas.ARG_CATEGORIA)),
            )
            LancamentosScreen(
                onVoltar = { navController.popBackStack() },
                onNovoLancamento = { navController.navigate(Rotas.formulario(veiculoId, categoria)) },
            )
        }

        composable(Rotas.FORMULARIO, arguments = listOf(argumentoVeiculo)) {
            FormularioScreen(onVoltar = { navController.popBackStack() })
        }

        composable(Rotas.RELATORIO, arguments = listOf(argumentoVeiculo)) {
            RelatorioScreen(onVoltar = { navController.popBackStack() })
        }
    }
}
