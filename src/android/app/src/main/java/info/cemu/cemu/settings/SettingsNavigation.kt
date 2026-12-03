package info.cemu.cemu.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalConfiguration
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import info.cemu.cemu.common.ui.components.LocalSettingsRail
import info.cemu.cemu.common.ui.components.SettingsRail
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.toRoute
import info.cemu.cemu.settings.account.AccountSettingsScreen
import info.cemu.cemu.settings.audio.AudioSettingsScreen
import info.cemu.cemu.settings.customdrivers.CustomDriversScreen
import info.cemu.cemu.settings.emulatedusbdevices.EmulatedUSBDevicesSettingsScreen
import info.cemu.cemu.settings.gamespath.GamePathsScreen
import info.cemu.cemu.settings.general.GeneralSettingsScreen
import info.cemu.cemu.settings.graphics.GraphicsSettingsScreen
import info.cemu.cemu.settings.input.controller.ControllerInputSettingsScreen
import info.cemu.cemu.settings.input.device.DeviceInputSettingsScreen
import info.cemu.cemu.settings.input.hotkeys.HotkeySettingsScreen
import info.cemu.cemu.settings.input.InputSettingsScreen
import info.cemu.cemu.settings.inputoverlay.InputOverlaySettingsScreen
import info.cemu.cemu.settings.overlay.OverlaySettingsScreen
import info.cemu.cemu.settings.storage.DataStorageSettingsScreen
import kotlinx.serialization.Serializable

@Serializable
object SettingsRoute

private object SettingsRoutes {
    @Serializable
    object GeneralSettings

    @Serializable
    object GeneralSettingsScreenRoute

    @Serializable
    object InputSettingsRoute

    @Serializable
    object SettingsHomeScreenRoute

    @Serializable
    object AudioSettingsScreenRoute

    @Serializable
    object GraphicsSettingsScreenRoute

    @Serializable
    object CustomDriversScreenRoute

    @Serializable
    object GamePathsScreenRoute

    @Serializable
    object DataStorageSettingsScreenRoute

    @Serializable
    object OverlaySettingsScreenRoute

    @Serializable
    object InputSettingsScreenRoute

    @Serializable
    object EmulatedUSBDevicesSettingsScreenRoute

    @Serializable
    data class ControllerInputSettingsScreenRoute(val index: Int)

    @Serializable
    object InputOverlaySettingsScreenRoute

    @Serializable
    object DeviceInputSettingsScreenRoute

    @Serializable
    object HotkeySettingsScreenRoute

    @Serializable
    object AccountSettingsScreenRoute
}

private fun navigateToCategory(navController: NavHostController, index: Int) {
    val route: Any = when (index) {
        0 -> SettingsRoutes.GeneralSettings
        1 -> SettingsRoutes.InputSettingsRoute
        2 -> SettingsRoutes.GraphicsSettingsScreenRoute
        3 -> SettingsRoutes.AudioSettingsScreenRoute
        4 -> SettingsRoutes.OverlaySettingsScreenRoute
        5 -> SettingsRoutes.EmulatedUSBDevicesSettingsScreenRoute
        else -> SettingsRoutes.AccountSettingsScreenRoute
    }
    navController.navigate(route) {
        popUpTo(SettingsRoute)
        launchSingleTop = true
    }
}

private inline fun <reified T : Any> NavGraphBuilder.railComposable(
    navController: NavHostController,
    rail: Int,
    isRoot: Boolean = false,
    noinline content: @Composable (NavBackStackEntry) -> Unit,
) {
    composable<T> { entry ->
        CompositionLocalProvider(
            LocalSettingsRail provides SettingsRail(
                selected = rail,
                isRoot = isRoot,
                onSelect = { navigateToCategory(navController, it) },
                exit = { navController.popBackStack(SettingsRoute, inclusive = true) },
            )
        ) {
            content(entry)
        }
    }
}

fun NavGraphBuilder.settingsNavigation(navController: NavHostController) {
    navigation<SettingsRoute>(startDestination = SettingsRoutes.SettingsHomeScreenRoute) {
        composable<SettingsRoutes.SettingsHomeScreenRoute> {
            if (LocalConfiguration.current.screenWidthDp >= 700) {
                LaunchedEffect(Unit) {
                    navController.navigate(SettingsRoutes.GeneralSettings) {
                        popUpTo(SettingsRoutes.SettingsHomeScreenRoute) { inclusive = true }
                    }
                }
                return@composable
            }
            SettingsHomeScreen(
                navigateBack = { navController.popBackStack() },
                goToGeneralSettings = { navController.navigate(SettingsRoutes.GeneralSettings) },
                goToInputSettings = { navController.navigate(SettingsRoutes.InputSettingsRoute) },
                goToGraphicsSettings = { navController.navigate(SettingsRoutes.GraphicsSettingsScreenRoute) },
                goToAudioSettings = { navController.navigate(SettingsRoutes.AudioSettingsScreenRoute) },
                goToOverlaySettings = { navController.navigate(SettingsRoutes.OverlaySettingsScreenRoute) },
                goToAccountSettings = { navController.navigate(SettingsRoutes.AccountSettingsScreenRoute) },
                goToEmulatedUSBDevicesSettings = { navController.navigate(SettingsRoutes.EmulatedUSBDevicesSettingsScreenRoute) },
            )
        }
        railComposable<SettingsRoutes.AudioSettingsScreenRoute>(navController, 3, isRoot = true) {
            AudioSettingsScreen(
                navigateBack = { navController.popBackStack() },
            )
        }
        railComposable<SettingsRoutes.GraphicsSettingsScreenRoute>(navController, 2, isRoot = true) {
            GraphicsSettingsScreen(
                navigateBack = { navController.popBackStack() },
                goToCustomDriversSettings = {
                    navController.navigate(SettingsRoutes.CustomDriversScreenRoute)
                }
            )
        }
        railComposable<SettingsRoutes.CustomDriversScreenRoute>(navController, 2) {
            CustomDriversScreen(
                navigateBack = { navController.popBackStack() },
            )
        }
        railComposable<SettingsRoutes.OverlaySettingsScreenRoute>(navController, 4, isRoot = true) {
            OverlaySettingsScreen(
                navigateBack = { navController.popBackStack() },
            )
        }
        railComposable<SettingsRoutes.EmulatedUSBDevicesSettingsScreenRoute>(navController, 5, isRoot = true) {
            EmulatedUSBDevicesSettingsScreen(
                navigateBack = { navController.popBackStack() },
            )
        }
        navigation<SettingsRoutes.InputSettingsRoute>(startDestination = SettingsRoutes.InputSettingsScreenRoute) {
            railComposable<SettingsRoutes.ControllerInputSettingsScreenRoute>(navController, 1) { navBackStackEntry ->
                val controllerIndex =
                    navBackStackEntry.toRoute<SettingsRoutes.ControllerInputSettingsScreenRoute>().index
                ControllerInputSettingsScreen(
                    navigateBack = { navController.popBackStack() },
                    controllerIndex = controllerIndex,
                )
            }

            railComposable<SettingsRoutes.HotkeySettingsScreenRoute>(navController, 1) {
                HotkeySettingsScreen(
                    navigateBack = { navController.popBackStack() }
                )
            }

            railComposable<SettingsRoutes.InputOverlaySettingsScreenRoute>(navController, 1) {
                InputOverlaySettingsScreen(
                    navigateBack = { navController.popBackStack() }
                )
            }

            railComposable<SettingsRoutes.DeviceInputSettingsScreenRoute>(navController, 1) {
                DeviceInputSettingsScreen(
                    navigateBack = { navController.popBackStack() }
                )
            }

            railComposable<SettingsRoutes.InputSettingsScreenRoute>(navController, 1, isRoot = true) {
                InputSettingsScreen(
                    navigateBack = { navController.popBackStack() },
                    goToHotkeySettings = {
                        navController.navigate(SettingsRoutes.HotkeySettingsScreenRoute)
                    },
                    goToInputOverlaySettings = {
                        navController.navigate(SettingsRoutes.InputOverlaySettingsScreenRoute)
                    },
                    goToControllerSettings = { controllerIndex ->
                        navController.navigate(
                            SettingsRoutes.ControllerInputSettingsScreenRoute(
                                controllerIndex
                            )
                        )
                    },
                    goToHostInputSettings = {
                        navController.navigate(SettingsRoutes.DeviceInputSettingsScreenRoute)
                    },
                )
            }
        }
        navigation<SettingsRoutes.GeneralSettings>(startDestination = SettingsRoutes.GeneralSettingsScreenRoute) {
            railComposable<SettingsRoutes.GeneralSettingsScreenRoute>(navController, 0, isRoot = true) {
                GeneralSettingsScreen(
                    navigateBack = { navController.popBackStack() },
                    goToGamePathsSettings = { navController.navigate(SettingsRoutes.GamePathsScreenRoute) },
                    goToDataStorageSettings = { navController.navigate(SettingsRoutes.DataStorageSettingsScreenRoute) },
                )
            }
            railComposable<SettingsRoutes.GamePathsScreenRoute>(navController, 0) {
                GamePathsScreen(
                    navigateBack = { navController.popBackStack() },
                )
            }
            railComposable<SettingsRoutes.DataStorageSettingsScreenRoute>(navController, 0) {
                DataStorageSettingsScreen(
                    navigateBack = { navController.popBackStack() },
                )
            }
        }

        railComposable<SettingsRoutes.AccountSettingsScreenRoute>(navController, 6, isRoot = true) {
            AccountSettingsScreen(
                navigateBack = { navController.popBackStack() },
            )
        }
    }
}
