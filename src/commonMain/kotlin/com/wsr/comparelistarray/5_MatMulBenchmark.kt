package com.wsr.comparelistarray

import kotlinx.benchmark.Benchmark
import kotlinx.benchmark.Scope
import kotlinx.benchmark.State

// A: M行K列, B: K行N列, 結果: M行N列（M = K = N なら正方行列同士）
private const val MAT_M = 128
private const val MAT_K = 128
private const val MAT_N = 128
private const val SEED = 42

// 5. 行列積（M x K の行列と K x N の行列の積）

@State(Scope.Benchmark)
class MatMulBenchmark {
    private val floatArrayA = randomFloatArrayPrimitive(MAT_M * MAT_K, seed = SEED)
    private val floatArrayB = randomFloatArrayPrimitive(MAT_K * MAT_N, seed = SEED + 1)
    private val arrayA = randomFloatArray(MAT_M * MAT_K, seed = SEED)
    private val arrayB = randomFloatArray(MAT_K * MAT_N, seed = SEED + 1)
    private val listA = randomFloatList(MAT_M * MAT_K, seed = SEED)
    private val listB = randomFloatList(MAT_K * MAT_N, seed = SEED + 1)

    @Benchmark
    fun floatArray(): FloatArray {
        val result = FloatArray(MAT_M * MAT_N)
        for (i in 0 until MAT_M) {
            for (k in 0 until MAT_K) {
                val aik = floatArrayA[i * MAT_K + k]
                for (j in 0 until MAT_N) {
                    result[i * MAT_N + j] += aik * floatArrayB[k * MAT_N + j]
                }
            }
        }
        return result
    }

    @Benchmark
    fun array(): Array<Float> {
        val result = Array(MAT_M * MAT_N) { 0f }
        for (i in 0 until MAT_M) {
            for (k in 0 until MAT_K) {
                val aik = arrayA[i * MAT_K + k]
                for (j in 0 until MAT_N) {
                    result[i * MAT_N + j] = result[i * MAT_N + j] + aik * arrayB[k * MAT_N + j]
                }
            }
        }
        return result
    }

    @Benchmark
    fun list(): List<Float> {
        val result = MutableList(MAT_M * MAT_N) { 0f }
        for (i in 0 until MAT_M) {
            for (k in 0 until MAT_K) {
                val aik = listA[i * MAT_K + k]
                for (j in 0 until MAT_N) {
                    result[i * MAT_N + j] = result[i * MAT_N + j] + aik * listB[k * MAT_N + j]
                }
            }
        }
        return result
    }
}
