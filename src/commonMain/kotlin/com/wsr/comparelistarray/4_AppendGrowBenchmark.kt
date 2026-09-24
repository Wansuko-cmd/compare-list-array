package com.wsr.comparelistarray

import kotlinx.benchmark.Benchmark
import kotlinx.benchmark.Scope
import kotlinx.benchmark.State

private const val APPEND_N = 2_000

// 4. 動的な追加（サイズが未知のまま先頭から積み上げていく想定）

@State(Scope.Benchmark)
class AppendGrowBenchmark {
    @Benchmark
    fun list(): List<Float> {
        val list = mutableListOf<Float>()
        for (i in 0 until APPEND_N) list.add(i.toFloat())
        return list
    }

    @Benchmark
    fun array(): Array<Float> {
        var array = emptyArray<Float>()
        for (i in 0 until APPEND_N) array += i.toFloat()
        return array
    }

    @Benchmark
    fun floatArray(): FloatArray {
        var array = FloatArray(0)
        for (i in 0 until APPEND_N) array += i.toFloat()
        return array
    }
}
