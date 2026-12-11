package com.github.pploszczyca.expensetrackerv2.common_test

import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec

abstract class CustomBehaviorSpec(
    body: BehaviorSpec.() -> Unit = {}
) : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerLeaf
    body()
})