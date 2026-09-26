package com.wsr.comparelistarray

import kotlinx.benchmark.Benchmark
import kotlinx.benchmark.Scope
import kotlinx.benchmark.State

// M行N列の行列として扱う（M = N なら正方行列）
private const val MAT_M = 128
private const val MAT_N = 128

// 2. 転置（M x N の行列 → N x M に変換する）

@State(Scope.Benchmark)
class TransposeBenchmark {
    private val size = MAT_M * MAT_N
    private val floatArray = randomFloatArrayPrimitive(size)
    private val array = randomFloatArray(size)
    private val list = randomFloatList(size)

    @Benchmark
    fun floatArray(): FloatArray =
        FloatArray(floatArray.size) { idx -> floatArray[(idx % MAT_M) * MAT_N + (idx / MAT_M)] }

    @Benchmark
    fun array(): Array<Float> = Array(array.size) { idx -> array[(idx % MAT_M) * MAT_N + (idx / MAT_M)] }

    @Benchmark
    fun list(): List<Float> = List(list.size) { idx -> list[(idx % MAT_M) * MAT_N + (idx / MAT_M)] }
}
