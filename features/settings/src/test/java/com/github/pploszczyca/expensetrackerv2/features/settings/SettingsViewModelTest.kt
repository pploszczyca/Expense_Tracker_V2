package com.github.pploszczyca.expensetrackerv2.features.settings

import app.cash.turbine.test
import com.github.pploszczyca.expensetrackerv2.common_test.UnconfinedDispatcherProvider
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.AppColorPalette
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.AppThemeMode
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.ThemeConfig
import com.github.pploszczyca.expensetrackerv2.common_ui.theme.ThemePreferencesRepository
import com.github.pploszczyca.expensetrackerv2.navigation.contract.NavigationRouter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow

class SettingsViewModelTest : FunSpec({

    fun createSubject(
        themeFlow: MutableStateFlow<ThemeConfig> = MutableStateFlow(ThemeConfig()),
        navigationRouter: NavigationRouter = mockk(relaxed = true),
    ): Triple<SettingsViewModel, ThemePreferencesRepository, NavigationRouter> {
        val repository = mockk<ThemePreferencesRepository> {
            every { themeConfig } returns themeFlow
            every { setThemeMode(any()) } just runs
            every { setColorPalette(any()) } just runs
        }
        val viewModel = SettingsViewModel(
            themePreferencesRepository = repository,
            navigationRouter = navigationRouter,
            dispatcherProvider = UnconfinedDispatcherProvider,
        )
        return Triple(viewModel, repository, navigationRouter)
    }

    test("exposes current theme config from repository") {
        val initialConfig = ThemeConfig(
            mode = AppThemeMode.DARK,
            palette = AppColorPalette.FINTECH_SLATE,
        )
        val (viewModel, _, _) = createSubject(MutableStateFlow(initialConfig))

        viewModel.themeConfig.value shouldBe initialConfig
    }

    test("reactively emits updated theme config when repository flow updates") {
        val initialConfig = ThemeConfig(
            mode = AppThemeMode.SYSTEM,
            palette = AppColorPalette.WARM_PAPER,
        )
        val updatedConfig = ThemeConfig(
            mode = AppThemeMode.DARK,
            palette = AppColorPalette.FINTECH_SLATE,
        )
        val themeFlow = MutableStateFlow(initialConfig)
        val (viewModel, _, _) = createSubject(themeFlow)

        viewModel.themeConfig.test {
            awaitItem() shouldBe initialConfig

            themeFlow.value = updatedConfig

            awaitItem() shouldBe updatedConfig
        }
    }

    test("forwards theme mode selection to repository") {
        val (viewModel, repository, _) = createSubject()

        viewModel.onThemeModeSelected(AppThemeMode.DARK)

        verify(exactly = 1) { repository.setThemeMode(AppThemeMode.DARK) }
    }

    test("forwards color palette selection to repository") {
        val (viewModel, repository, _) = createSubject()

        viewModel.onColorPaletteSelected(AppColorPalette.DYNAMIC)

        verify(exactly = 1) { repository.setColorPalette(AppColorPalette.DYNAMIC) }
    }

    test("navigates to categories screen when categories row clicked") {
        val (viewModel, _, navigationRouter) = createSubject()

        viewModel.onCategoriesClicked()

        coVerify(exactly = 1) { navigationRouter.goToCategorySettings() }
    }

    test("navigates back when back button clicked") {
        val (viewModel, _, navigationRouter) = createSubject()

        viewModel.onBackClicked()

        coVerify(exactly = 1) { navigationRouter.goBack() }
    }
})
