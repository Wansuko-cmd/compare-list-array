package com.wsr.comparelistarray

import kotlin.random.Random

fun randomFloatArrayPrimitive(size: Int, seed: Int = 42): FloatArray {
    val random = Random(seed)
    return FloatArray(size) { random.nextFloat() }
}

fun randomFloatArray(size: Int, seed: Int = 42): Array<Float> {
    val random = Random(seed)
    return Array(size) { random.nextFloat() }
}

fun randomFloatList(size: Int, seed: Int = 42): List<Float> {
    val random = Random(seed)
    return List(size) { random.nextFloat() }
}
