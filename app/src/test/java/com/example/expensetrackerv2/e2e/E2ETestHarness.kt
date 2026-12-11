package com.example.expensetrackerv2.e2e

import androidx.test.core.app.ApplicationProvider
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/** Resets and closes the in-memory Room database around each E2E test. */
class TestDatabaseRule : TestWatcher() {
    override fun starting(description: Description) {
        TestRepositoriesModule.reset(ApplicationProvider.getApplicationContext())
    }

    override fun finished(description: Description) {
        TestRepositoriesModule.close()
    }
}
