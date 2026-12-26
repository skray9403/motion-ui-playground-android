package com.motionui.playground.engine

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sqrt

data class SpringSample(
    val tMs: Float,
    val value: Float,
    val velocity: Float
)

data class SpringMetrics(
    val dampingRatio: Float,
    val regime: String,
    val settleMs: Int,
    val overshootPct: Int
)

object SpringMath {
    fun sampleCurve(
        stiffness: Float,
        dampingRatio: Float,
        mass: Float = 1f,
        durationMs: Int = 800,
        steps: Int = 90
    ): Pair<List<SpringSample>, SpringMetrics> {
        val k = stiffness.coerceIn(60f, 1200f)
        val m = mass.coerceIn(0.4f, 3.0f)
        val zeta = dampingRatio.coerceIn(0.25f, 1.4f)
        val c = 2f * zeta * sqrt(k * m)

        val dt = (durationMs / 1000f) / steps
        var x = 0f
        var v = 0f
        val samples = ArrayList<SpringSample>(steps + 1)
        var maxVal = 0f
        var settleMs = durationMs

        for (i in 0..steps) {
            val tMs = i * dt * 1000f
            samples.add(SpringSample(tMs, x, v))
            if (x > maxVal) maxVal = x
            if (i > 4 && abs(1f - x) < 0.01f && abs(v) < 0.08f && settleMs == durationMs) {
                settleMs = tMs.toInt()
            }

            // RK4 integration for x'' = (k*(1 - x) - c*v) / m
            fun acc(pos: Float, vel: Float): Float = (k * (1f - pos) - c * vel) / m

            val k1x = v
            val k1v = acc(x, v)

            val k2x = v + 0.5f * dt * k1v
            val k2v = acc(x + 0.5f * dt * k1x, v + 0.5f * dt * k1v)

            val k3x = v + 0.5f * dt * k2v
            val k3v = acc(x + 0.5f * dt * k2x, v + 0.5f * dt * k2v)

            val k4x = v + dt * k3v
            val k4v = acc(x + dt * k3x, v + dt * k3v)

            x += (dt / 6f) * (k1x + 2f * k2x + 2f * k3x + k4x)
            v += (dt / 6f) * (k1v + 2f * k2v + 2f * k3v + k4v)
        }

        val regime = when {
            zeta < 0.96f -> "Underdamped (Bouncy)"
            zeta <= 1.04f -> "Critically Damped"
            else -> "Overdamped (Smooth)"
        }
        val overshootPct = max(0, ((maxVal - 1f) * 100f).toInt())

        return samples to SpringMetrics(
            dampingRatio = zeta,
            regime = regime,
            settleMs = settleMs,
            overshootPct = overshootPct
        )
    }
}
