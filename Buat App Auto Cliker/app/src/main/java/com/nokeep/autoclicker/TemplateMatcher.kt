package com.nokeep.autoclicker

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.sqrt

object TemplateMatcher {

    data class Hasil(val x: Int, val y: Int, val skor: Double)

    fun gray(b: Bitmap): IntArray {
        val out = IntArray(b.width * b.height)
        val px = IntArray(b.width * b.height)
        b.getPixels(px, 0, b.width, 0, 0, b.width, b.height)
        for (i in px.indices) {
            val p = px[i]
            out[i] = (Color.red(p) * 299 + Color.green(p) * 587 + Color.blue(p) * 114) / 1000
        }
        return out
    }

    fun cari(layar: Bitmap, tpl: Bitmap, ambang: Double = 0.85): Hasil? {
        val lw = layar.width; val lh = layar.height
        val tw = tpl.width; val th = tpl.height
        if (tw > lw || th > lh) return null
        val L = gray(layar); val T = gray(tpl)
        var best = Hasil(-1, -1, -1.0)
        var y = 0
        while (y <= lh - th) {
            var x = 0
            while (x <= lw - tw) {
                val skor = ncc(L, lw, x, y, T, tw, th)
                if (skor > best.skor) best = Hasil(x, y, skor)
                x += 4
            }
            y += 4
        }
        return if (best.skor >= ambang) best else null
    }

    private fun ncc(L: IntArray, lw: Int, ox: Int, oy: Int, T: IntArray, tw: Int, th: Int): Double {
        var sumT = 0.0; var sumT2 = 0.0
        for (v in T) { sumT += v; sumT2 += v.toDouble() * v }
        val n = tw * th
        val meanT = sumT / n
        var sumL = 0.0; var sumL2 = 0.0; var sumLT = 0.0
        for (ty in 0 until th) {
            val row = (oy + ty) * lw + ox
            for (tx in 0 until tw) {
                val l = L[row + tx].toDouble()
                sumL += l; sumL2 += l * l; sumLT += l * T[ty * tw + tx]
            }
        }
        val meanL = sumL / n
        val num = sumLT - n * meanL * meanT
        val den = sqrt((sumL2 - n * meanL * meanL) * (sumT2 - n * meanT * meanT))
        return if (den < 1e-6) 0.0 else num / den
    }
}
