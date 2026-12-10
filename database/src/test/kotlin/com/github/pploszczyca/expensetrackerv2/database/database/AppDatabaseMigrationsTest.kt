package com.github.pploszczyca.expensetrackerv2.database.database

import androidx.sqlite.db.SupportSQLiteDatabase
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk
import io.mockk.verify

class AppDatabaseMigrationsTest : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerLeaf

    Given("MIGRATION_1_2") {
        val migration = AppDatabase.MIGRATION_1_2

        Then("it migrates from version 1 to 2") {
            migration.startVersion shouldBe 1
            migration.endVersion shouldBe 2
        }

        When("migrate is executed on SupportSQLiteDatabase") {
            val db: SupportSQLiteDatabase = mockk(relaxed = true)
            migration.migrate(db)

            Then("it creates all four indices on expense table") {
                verify(exactly = 1) {
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_expense_date` ON `expense` (`date`)")
                }
                verify(exactly = 1) {
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_expense_category_id` ON `expense` (`category_id`)")
                }
                verify(exactly = 1) {
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_expense_title` ON `expense` (`title`)")
                }
                verify(exactly = 1) {
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_expense_place` ON `expense` (`place`)")
                }
            }
        }
    }
})
