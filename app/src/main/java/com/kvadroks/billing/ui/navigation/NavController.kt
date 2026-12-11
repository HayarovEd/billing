package com.kvadroks.billing.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import com.kvadroks.billing.ui.blocking_screen.BlockingScreenRoot
import com.kvadroks.billing.ui.home_screen.HomeScreenRoot
import com.kvadroks.billing.ui.login_screen.LoginScreenRoot
import com.kvadroks.billing.ui.payment_history.HistoryPaymentScreenRoot
import com.kvadroks.billing.ui.payment_screen.PaymentScreenRoot
import com.kvadroks.billing.ui.profile_screen.ProfileScreenRoot
import com.kvadroks.billing.ui.promise_screen.PromiseScreenRoot
import com.kvadroks.billing.ui.settings_screen.SettingsScreenRoot
import com.kvadroks.billing.ui.splash_screen.SplashScreenRoot
import com.kvadroks.billing.ui.uikit.PortraitOnly
import com.kvadroks.billing.ui.uikit.model.NavigationRoute
import com.kvadroks.chat.ui.chat_screen.ChatScreenRoot
import com.kvadroks.chat.ui.main_screen.MainScreenRoot
import com.kvadroks.chat.ui.navigation.NavigationChatRoute


@Composable
fun NavController(
    navController: NavHostController = rememberNavController(),
    startDestination: NavigationRoute = NavigationRoute.SplashRoute,
) {
    PortraitOnly()
    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300)
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(300)
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(300)
            )
        }
    ) {

        composable<NavigationRoute.SplashRoute> {
            SplashScreenRoot(
                onNavigateToLogin = {
                    navController.navigate(NavigationRoute.LoginRoute) {
                        popUpTo<NavigationRoute.SplashRoute> {
                            inclusive = true
                        }
                    }
                },
                onNavigateToProfile = {
                    navController.navigate(NavigationRoute.ProfileRoute) {
                        popUpTo<NavigationRoute.SplashRoute> {
                            inclusive = true
                        }
                    }
                }
            )
        }
        composable<NavigationRoute.LoginRoute> {
            LoginScreenRoot(
                onNavigateToAccounts = {
                    navController.navigate(NavigationRoute.ProfileRoute) {
                        popUpTo<NavigationRoute.LoginRoute> {
                            inclusive = true
                        }
                    }
                }
            )
        }
        composable<NavigationRoute.ProfileRoute>(
            deepLinks = listOf(
                navDeepLink<NavigationRoute.ProfileRoute>(basePath = "billing://profile/")
            )
        ) {
            ProfileScreenRoot(
                onNavigateToPayment = { number, operId, phone ->
                    navController.navigate(
                        NavigationRoute.PaymentRoute(
                            number = number,
                            operId = operId,
                            phone = phone
                        )
                    )
                },
                onNavigateToLogin = {
                    navController.navigate(NavigationRoute.LoginRoute) {
                        popUpTo<NavigationRoute.ProfileRoute> {
                            inclusive = true
                        }
                    }
                },
                onNavigateToMore = {
                    navController.navigate(NavigationRoute.HomeRoute(it))
                },
                onClickPaymentHistory = { agrmId, vgId, tarifId ->
                    navController.navigate(
                        NavigationRoute.HistoryPaymentRoute(
                            agrmId = agrmId,
                            vgId = vgId,
                            tariffId = tarifId
                        )
                    )
                },
                onNavigateToSettings = { uid ->
                    navController.navigate(
                        NavigationRoute.SettingsRoute(
                            userId = uid,
                        )
                    )
                },
                onNavigateToBlocking = {
                    navController.navigate(
                        NavigationRoute.BlockingRoute(
                            vgId = it
                        )
                    )
                },
                onClickPromisePayment = {
                    navController.navigate(
                        NavigationRoute.PromiseRoute(
                            agrmId = it
                        )
                    )
                },
                onNavigateToMainChat = { name, login, email, groupName, phone ->
                    navController.navigate(
                        NavigationChatRoute.MainRoute(
                            name = name,
                            login = login,
                            email = email,
                            operId = groupName,
                            phone = phone
                        )
                    )
                },
                onNavigateToChat = { chatId ->
                    navController.navigate(
                        NavigationChatRoute.ChatRoute(
                            chatId = chatId,
                        )
                    )
                }
            )
        }

        composable<NavigationRoute.PaymentRoute> {
            PaymentScreenRoot(
                navigateToBack = {
                    navController.navigateUp()
                }
            )
        }
        composable<NavigationRoute.HomeRoute> {
            HomeScreenRoot(
                onNavigateToLogin = {
                    navController.navigateToLoginClearingBackStack()
                },
                onNavigateToBack = {
                    navController.navigateUp()
                }
            )
        }

        composable<NavigationRoute.HistoryPaymentRoute> {
            HistoryPaymentScreenRoot(
                onNavigateToLogin = {
                    navController.navigateToLoginClearingBackStack()
                },
                onBack = {
                    navController.navigateUp()
                }
            )
        }

        composable<NavigationRoute.SettingsRoute> {
            SettingsScreenRoot(
                onNavigateToLogin = {
                    navController.navigateToLoginClearingBackStack()
                },
                onBack = {
                    navController.navigateUp()
                }
            )
        }

        composable<NavigationRoute.BlockingRoute> {
            BlockingScreenRoot(
                onNavigateToLogin = {
                    navController.navigateToLoginClearingBackStack()
                },
                onBack = {
                    navController.navigateUp()
                }
            )
        }

        composable<NavigationRoute.PromiseRoute> {
            PromiseScreenRoot(
                onNavigateToLogin = {
                    navController.navigateToLoginClearingBackStack()
                },
                onBack = {
                    navController.navigateUp()
                }
            )
        }

        //chat
        composable<NavigationChatRoute.MainRoute> {
            MainScreenRoot(
                onNavigateToChat = { chatId->
                    navController.navigate(
                        NavigationChatRoute.ChatRoute(
                            chatId = chatId,
                        )
                    )
                }
            )
        }
        composable<NavigationChatRoute.ChatRoute> {
            ChatScreenRoot(
                onNavigateToLogin = {
                    navController.popBackStack<NavigationChatRoute.MainRoute>(inclusive = true)
                }
            )
        }
    }
}

private fun NavHostController.navigateToLoginClearingBackStack() {
    navigate(NavigationRoute.LoginRoute) {
        popUpTo(graph.id) {
            inclusive = true
        }
        launchSingleTop = true
    }
}