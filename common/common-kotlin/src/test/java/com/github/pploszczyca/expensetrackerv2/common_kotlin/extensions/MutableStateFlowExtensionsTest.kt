package com.github.pploszczyca.expensetrackerv2.common_kotlin.extensions

import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class MutableStateFlowExtensionsTest : BehaviorSpec({

    Given("A MutableStateFlow initialized to 0") {
        val stateFlow = MutableStateFlow(0)

        When("updateTransform increments the value concurrently across 8 threads 1000 times each") {
            val threadCount = 8
            val iterationsPerThread = 1000
            val executor = Executors.newFixedThreadPool(threadCount)
            val startGate = CountDownLatch(1)
            val doneGate = CountDownLatch(threadCount)

            try {
                repeat(threadCount) {
                    executor.submit {
                        startGate.await()
                        try {
                            repeat(iterationsPerThread) {
                                stateFlow.updateTransform { this + 1 }
                            }
                        } finally {
                            doneGate.countDown()
                        }
                    }
                }

                startGate.countDown()
                val completed = doneGate.await(10, TimeUnit.SECONDS)

                Then("all updates should complete without lost updates") {
                    completed shouldBe true
                    stateFlow.value shouldBe threadCount * iterationsPerThread
                }
            } finally {
                executor.shutdownNow()
            }
        }
    }
})
