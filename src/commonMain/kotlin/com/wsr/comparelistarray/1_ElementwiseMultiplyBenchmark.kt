package com.wsr.comparelistarray

import kotlinx.benchmark.Benchmark
import kotlinx.benchmark.Scope
import kotlinx.benchmark.State

private const val FLAT_SIZE = 100_000
private const val SEED = 42

// 1. 要素ごとの掛け算

@State(Scope.Benchmark)
class ElementwiseMultiplyBenchmark {
    private val listA = randomFloatList(FLAT_SIZE, seed = SEED)
    private val listB = randomFloatList(FLAT_SIZE, seed = SEED + 1)
    private val arrayA = randomFloatArray(FLAT_SIZE, seed = SEED)
    private val arrayB = randomFloatArray(FLAT_SIZE, seed = SEED + 1)
    private val floatArrayA = randomFloatArrayPrimitive(FLAT_SIZE, seed = SEED)
    private val floatArrayB = randomFloatArrayPrimitive(FLAT_SIZE, seed = SEED + 1)

    @Benchmark
    fun list(): List<Float> = List(listA.size) { listA[it] * listB[it] }

    @Benchmark
    fun array(): Array<Float> = Array(arrayA.size) { arrayA[it] * arrayB[it] }

    @Benchmark
    fun floatArray(): FloatArray = FloatArray(floatArrayA.size) { floatArrayA[it] * floatArrayB[it] }
}
