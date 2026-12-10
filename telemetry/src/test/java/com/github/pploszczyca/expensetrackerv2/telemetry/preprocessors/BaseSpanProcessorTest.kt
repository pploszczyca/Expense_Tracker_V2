package com.github.pploszczyca.expensetrackerv2.telemetry.preprocessors

import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldStartWith
import io.mockk.every
import io.mockk.mockk
import io.opentelemetry.context.Context
import io.opentelemetry.sdk.trace.ReadWriteSpan
import io.opentelemetry.sdk.trace.ReadableSpan
import io.opentelemetry.sdk.trace.SdkTracerProvider
import io.opentelemetry.sdk.trace.SpanProcessor
import java.util.Collections
import java.util.concurrent.CountDownLatch
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class BaseSpanProcessorTest : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerLeaf

    Given("a BaseSpanProcessor") {
        val logs = Collections.synchronizedList(mutableListOf<String>())
        val processor = BaseSpanProcessor { logs.add(it) }
        val tracerProvider = SdkTracerProvider.builder()
            .addSpanProcessor(processor)
            .build()
        val tracer = tracerProvider.get("test")

        When("nested spans are started and ended") {
            val outer = tracer.spanBuilder("outer").startSpan()
            val inner = tracer.spanBuilder("inner").startSpan()
            inner.end()
            outer.end()

            Then("logs reflect nesting indentation") {
                logs.size shouldBe 4
                logs[0] shouldStartWith "Span STARTED: outer"
                logs[1] shouldStartWith "  Span STARTED: inner"
                logs[2] shouldStartWith "  Span ENDED: inner"
                logs[3] shouldStartWith "Span ENDED: outer"
            }
        }

        When("onEnd is called when no spans are active") {
            val noOpRecordingProcessor = object : SpanProcessor {
                override fun onStart(parentContext: Context, span: ReadWriteSpan) = Unit
                override fun isStartRequired(): Boolean = true
                override fun onEnd(span: ReadableSpan) = Unit
                override fun isEndRequired(): Boolean = false
            }
            val orphanTracer = SdkTracerProvider.builder()
                .addSpanProcessor(noOpRecordingProcessor)
                .build()
                .get("orphan")
            val orphanSpan = orphanTracer.spanBuilder("orphan").startSpan()
            orphanSpan.end()

            processor.onEnd(orphanSpan as ReadableSpan)
            logs.clear()

            val first = tracer.spanBuilder("first").startSpan()
            val second = tracer.spanBuilder("second").startSpan()
            second.end()
            first.end()

            Then("depth does not become negative and nesting indentation remains accurate") {
                logs.size shouldBe 4
                logs[0] shouldStartWith "Span STARTED: first"
                logs[1] shouldStartWith "  Span STARTED: second"
                logs[2] shouldStartWith "  Span ENDED: second"
                logs[3] shouldStartWith "Span ENDED: first"
            }
        }

        When("two spans are ended concurrently while active") {
            val first = tracer.spanBuilder("first").startSpan() as ReadableSpan
            val second = tracer.spanBuilder("second").startSpan() as ReadableSpan
            val barrier = CyclicBarrier(2)

            fun synchronizedSpan(delegate: ReadableSpan): ReadableSpan = mockk {
                every { name } returns delegate.name
                every { spanContext } returns delegate.spanContext
                every { toSpanData() } answers {
                    barrier.await(5, TimeUnit.SECONDS)
                    delegate.toSpanData()
                }
            }

            val firstWrapped = synchronizedSpan(first)
            val secondWrapped = synchronizedSpan(second)
            val executor = Executors.newFixedThreadPool(2)
            try {
                val firstDone = executor.submit { processor.onEnd(firstWrapped) }
                val secondDone = executor.submit { processor.onEnd(secondWrapped) }
                firstDone.get(5, TimeUnit.SECONDS)
                secondDone.get(5, TimeUnit.SECONDS)
            } finally {
                executor.shutdownNow()
            }

            val endedLogs = logs.filter { it.contains("Span ENDED:") }

            Then("the two Span ENDED logs have different indentation") {
                endedLogs.size shouldBe 2
                endedLogs.map { it.substringBefore("Span ENDED:") }.toSet() shouldBe setOf("  ", "")
            }
        }

        When("spans are started and ended concurrently across multiple threads") {
            val threadCount = 16
            val iterationsPerThread = 500
            val executor = Executors.newFixedThreadPool(threadCount)
            try {
                val startGate = CountDownLatch(1)
                val doneGate = CountDownLatch(threadCount)

                repeat(threadCount) { threadIndex ->
                    executor.submit {
                        try {
                            startGate.await()
                            repeat(iterationsPerThread) { iteration ->
                                val span = tracer.spanBuilder("concurrent-$threadIndex-$iteration").startSpan()
                                span.end()
                            }
                        } finally {
                            doneGate.countDown()
                        }
                    }
                }

                startGate.countDown()
                doneGate.await(10, TimeUnit.SECONDS) shouldBe true
                executor.shutdown()
                executor.awaitTermination(5, TimeUnit.SECONDS) shouldBe true
            } finally {
                executor.shutdownNow()
            }

            logs.clear()
            val fresh = tracer.spanBuilder("after-concurrent").startSpan()
            fresh.end()

            Then("a fresh span starts and ends with zero indentation") {
                logs.size shouldBe 2
                logs[0] shouldStartWith "Span STARTED: after-concurrent"
                logs[1] shouldStartWith "Span ENDED: after-concurrent"
            }
        }
    }
})
