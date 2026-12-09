package com.example.ucp2_ternakku.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Catalog : Screen("catalog")
    data object AddHewan : Screen("add_hewan")
    data object DetailHewan : Screen("detail_hewan/{hewanId}") {
        const val ARG_HEWAN_ID = "hewanId"
        fun createRoute(hewanId: Int): String = "detail_hewan/$hewanId"
    }
}
