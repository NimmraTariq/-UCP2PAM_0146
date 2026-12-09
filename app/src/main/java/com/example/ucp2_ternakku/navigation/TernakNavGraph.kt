package com.example.ucp2_ternakku.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2_ternakku.di.AppContainer
import com.example.ucp2_ternakku.ui.screen.AddHewanScreen
import com.example.ucp2_ternakku.ui.screen.CatalogScreen
import com.example.ucp2_ternakku.ui.screen.DetailEditHewanScreen
import com.example.ucp2_ternakku.ui.screen.LoginScreen
import com.example.ucp2_ternakku.ui.screen.RegisterScreen
import com.example.ucp2_ternakku.ui.viewmodel.AddHewanViewModel
import com.example.ucp2_ternakku.ui.viewmodel.CatalogViewModel
import com.example.ucp2_ternakku.ui.viewmodel.DetailEditHewanViewModel
import com.example.ucp2_ternakku.ui.viewmodel.LoginViewModel
import com.example.ucp2_ternakku.ui.viewmodel.RegisterViewModel
import com.example.ucp2_ternakku.ui.viewmodel.TernakViewModelFactory

private const val KEY_REFRESH_CATALOG = "refresh_catalog"
private const val KEY_CATALOG_MESSAGE = "catalog_message"

@Composable
fun TernakNavGraph(
    container: AppContainer
) {
    var startDestination by remember { mutableStateOf<String?>(null) }
    var loginNotice by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val savedToken = container.authRepository.getSavedToken()
        startDestination = if (!savedToken.isNullOrBlank()) {
            Screen.Catalog.route
        } else {
            Screen.Login.route
        }
    }

    val resolvedStart = startDestination
    if (resolvedStart == null) {
        SplashLoadingView()
        return
    }

    val navController = rememberNavController()

    val navigateToLoginClearingStack: (String?) -> Unit = { notice ->
        loginNotice = notice
        navController.navigate(Screen.Login.route) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = resolvedStart
    ) {
        composable(Screen.Login.route) {
            val loginViewModel: LoginViewModel = viewModel(
                factory = TernakViewModelFactory(container)
            )
            LoginScreen(
                viewModel = loginViewModel,
                noticeMessage = loginNotice,
                onNoticeConsumed = { loginNotice = null },
                onNavigateToCatalog = {
                    navController.navigate(Screen.Catalog.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            val registerViewModel: RegisterViewModel = viewModel(
                factory = TernakViewModelFactory(container)
            )
            RegisterScreen(
                viewModel = registerViewModel,
                onNavigateBack = { navController.popBackStack() },
                onRegisterSuccess = { message ->
                    loginNotice = message
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Catalog.route) { backStackEntry ->
            val catalogViewModel: CatalogViewModel = viewModel(
                factory = TernakViewModelFactory(container)
            )
            val refreshSignal by backStackEntry.savedStateHandle
                .getStateFlow(KEY_REFRESH_CATALOG, false)
                .collectAsStateWithLifecycle()
            val feedbackMessage by backStackEntry.savedStateHandle
                .getStateFlow<String?>(KEY_CATALOG_MESSAGE, null)
                .collectAsStateWithLifecycle()

            CatalogScreen(
                viewModel = catalogViewModel,
                refreshSignal = refreshSignal,
                feedbackMessage = feedbackMessage,
                onRefreshConsumed = {
                    backStackEntry.savedStateHandle[KEY_REFRESH_CATALOG] = false
                },
                onFeedbackConsumed = {
                    backStackEntry.savedStateHandle[KEY_CATALOG_MESSAGE] = null
                },
                onAddClick = {
                    navController.navigate(Screen.AddHewan.route)
                },
                onItemClick = { hewanId ->
                    navController.navigate(Screen.DetailHewan.createRoute(hewanId))
                },
                onLoggedOut = { notice ->
                    navigateToLoginClearingStack(notice)
                }
            )
        }

        composable(Screen.AddHewan.route) {
            val addViewModel: AddHewanViewModel = viewModel(
                factory = TernakViewModelFactory(container)
            )
            AddHewanScreen(
                viewModel = addViewModel,
                onNavigateBack = { navController.popBackStack() },
                onCreated = { message ->
                    navController.previousBackStackEntry?.savedStateHandle?.apply {
                        set(KEY_REFRESH_CATALOG, true)
                        set(KEY_CATALOG_MESSAGE, message)
                    }
                    navController.popBackStack()
                },
                onSessionExpired = { message ->
                    navigateToLoginClearingStack(message)
                }
            )
        }

        composable(
            route = Screen.DetailHewan.route,
            arguments = listOf(
                navArgument(Screen.DetailHewan.ARG_HEWAN_ID) {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt(Screen.DetailHewan.ARG_HEWAN_ID) ?: -1
            val detailViewModel: DetailEditHewanViewModel = viewModel(
                factory = TernakViewModelFactory(container, hewanId = hewanId)
            )
            DetailEditHewanScreen(
                viewModel = detailViewModel,
                onNavigateBack = { navController.popBackStack() },
                onDataChanged = {
                    navController.previousBackStackEntry?.savedStateHandle?.set(
                        KEY_REFRESH_CATALOG,
                        true
                    )
                },
                onDeleted = { message ->
                    navController.previousBackStackEntry?.savedStateHandle?.apply {
                        set(KEY_REFRESH_CATALOG, true)
                        set(KEY_CATALOG_MESSAGE, message)
                    }
                    navController.popBackStack()
                },
                onSessionExpired = { message ->
                    navigateToLoginClearingStack(message)
                }
            )
        }
    }
}

@Composable
private fun SplashLoadingView() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Agriculture,
                    contentDescription = "TernakKU",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(42.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "TernakKU",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(20.dp))
            CircularProgressIndicator(modifier = Modifier.size(28.dp))
        }
    }
}
