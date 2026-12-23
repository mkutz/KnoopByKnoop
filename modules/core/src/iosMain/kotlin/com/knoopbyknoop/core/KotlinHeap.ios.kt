package com.knoopbyknoop.core

import kotlin.native.runtime.GC
import kotlin.native.runtime.NativeRuntimeApi

/**
 * Lets the Kotlin heap fill to 80% before a collection instead of the default 50%, see
 * `map-planning` "Memory use": by default the heap may grow to twice what is left after a
 * collection, and reading hiking took it from ~170 to ~265 MB, handed back to the system only over
 * the next 20 s (iPhone 18 Pro simulator, 2026-12-23); with 80% it peaked at ~165 MB. Called once
 * at the app's start.
 */
@OptIn(NativeRuntimeApi::class)
fun keepKotlinHeapTight() {
  GC.targetHeapUtilization = 0.8
}
