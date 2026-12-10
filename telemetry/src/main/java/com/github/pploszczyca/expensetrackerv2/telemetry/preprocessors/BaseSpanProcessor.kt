package com.github.pploszczyca.expensetrackerv2.telemetry.preprocessors

import io.opentelemetry.context.Context
import io.opentelemetry.sdk.trace.ReadWriteSpan
import io.opentelemetry.sdk.trace.ReadableSpan
import io.opentelemetry.sdk.trace.SpanProcessor
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.max
import kotlin.time.Duration.Companion.nanoseconds

internal class BaseSpanProcessor(
    private val log: (String) -> Unit,
) : SpanProcessor {

    private val spansAmount = AtomicInteger(0)

    private fun indentFor(depth: Int): String = "  ".repeat(max(depth - 1, 0))

    override fun onStart(parentContext: Context, span: ReadWriteSpan) {
        val depth = spansAmount.incrementAndGet()
        log("${indentFor(depth)}Span STARTED: ${span.name}, trace id: ${span.spanContext.traceId}")
    }

    override fun isStartRequired(): Boolean = true

    override fun onEnd(span: ReadableSpan) {
        val depth = spansAmount.getAndUpdate { max(it - 1, 0) }
        val spanData = span.toSpanData()
        val duration = (spanData.endEpochNanos - spanData.startEpochNanos).nanoseconds
        log("${indentFor(depth)}Span ENDED: ${span.name} trace id: ${span.spanContext.traceId} [Duration: $duration]")
        spanData.attributes.forEach { attributeKey, value -> log("Attribute: $attributeKey -> $value") }
    }

    override fun isEndRequired(): Boolean = true
}