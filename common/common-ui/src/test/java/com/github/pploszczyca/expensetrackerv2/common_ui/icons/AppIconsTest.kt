package com.github.pploszczyca.expensetrackerv2.common_ui.icons

import androidx.compose.ui.unit.dp
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe

class AppIconsTest : BehaviorSpec({

    Given("AppIcons custom vector set") {
        val standardIcons = listOf(
            AppIcons.BarChart,
            AppIcons.CalendarToday,
            AppIcons.Category,
            AppIcons.Payments,
            AppIcons.Title,
            AppIcons.Today,
        )
        val autoMirroredIcons = listOf(
            AppIcons.Message,
            AppIcons.ReceiptLong,
        )

        When("inspecting standard icons") {
            Then("each icon uses 24dp bounds, non-empty vector paths, and autoMirror = false") {
                standardIcons.forEach { icon ->
                    icon.defaultWidth shouldBe 24.dp
                    icon.defaultHeight shouldBe 24.dp
                    icon.viewportWidth shouldBe 24.0f
                    icon.viewportHeight shouldBe 24.0f
                    icon.autoMirror shouldBe false
                    icon.root.toList().shouldNotBeEmpty()
                }
            }
        }

        When("inspecting auto-mirrored icons") {
            Then("Message and ReceiptLong use 24dp bounds, non-empty vector paths, and autoMirror = true") {
                autoMirroredIcons.forEach { icon ->
                    icon.defaultWidth shouldBe 24.dp
                    icon.defaultHeight shouldBe 24.dp
                    icon.viewportWidth shouldBe 24.0f
                    icon.viewportHeight shouldBe 24.0f
                    icon.autoMirror shouldBe true
                    icon.root.toList().shouldNotBeEmpty()
                }
            }
        }
    }
})
