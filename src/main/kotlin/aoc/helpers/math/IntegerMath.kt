package aoc.helpers.math

import java.math.BigInteger

fun Int.positiveMod(modulus: Int): Int {
    require(modulus > 0) { "Modulus must be positive." }
    return Math.floorMod(this, modulus)
}

fun Long.positiveMod(modulus: Long): Long {
    require(modulus > 0) { "Modulus must be positive." }
    return Math.floorMod(this, modulus)
}

/** Nonnegative gcd; gcd(0, 0) = 0. Throws if the result cannot fit in Long. */
fun gcd(a: Long, b: Long): Long =
    BigInteger.valueOf(a).gcd(BigInteger.valueOf(b)).longValueExact()

/** Nonnegative lcm, zero if either input is zero; checked for Long overflow. */
fun lcm(a: Long, b: Long): Long {
    if (a == 0L || b == 0L) return 0
    val left = BigInteger.valueOf(a)
    val right = BigInteger.valueOf(b)
    return left.divide(left.gcd(right)).multiply(right).abs().longValueExact()
}
