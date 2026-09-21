package com.wsr.comparelistarray

import kotlinx.benchmark.Benchmark
import kotlinx.benchmark.Scope
import kotlinx.benchmark.State

private const val FLAT_SIZE = 100_000

// 3. 配列コピー

@State(Scope.Benchmark)
class CopyBenchmark {
    private val list = randomFloatList(FLAT_SIZE)
    private val array = randomFloatArray(FLAT_SIZE)
    private val floatArray = randomFloatArrayPrimitive(FLAT_SIZE)

    @Benchmark
    fun list(): List<Float> = ArrayList(list)

    @Benchmark
    fun array(): Array<Float> = array.copyOf()

    @Benchmark
    fun floatArray(): FloatArray = floatArray.copyOf()
}
