package com.example.expensetrackerv2.e2e

import androidx.test.core.app.ApplicationProvider
import com.github.pploszczyca.expensetrackerv2.telemetry.di.TelemetryDI
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import java.util.concurrent.atomic.AtomicBoolean

/** Initializes global OpenTelemetry once per JVM process for Robolectric tests. */
object TestTelemetryInitializer {
    private val initialized = AtomicBoolean(false)

    fun ensureInitialized() {
        if (initialized.compareAndSet(false, true)) {
            TelemetryDI.init(log = {})
        }
    }
}

/** Resets and closes the in-memory Room database around each E2E test. */
class TestDatabaseRule : TestWatcher() {
    override fun starting(description: Description) {
        TestTelemetryInitializer.ensureInitialized()
        TestRepositoriesModule.reset(ApplicationProvider.getApplicationContext())
    }

    override fun finished(description: Description) {
        TestRepositoriesModule.close()
    }
}
