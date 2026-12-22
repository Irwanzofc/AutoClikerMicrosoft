package com.nokeep.autoclicker

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Button
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class AutoClickerService : AccessibilityService() {

    companion object {
        @Volatile var aktif = false
        fun hentikan() { aktif = false }
        val AKUN = listOf(
            "andhikaadhiirwansyah@gmail.com",
    "kawaianime2021@gmail.com",
    "andhikaaichanid@gmail.com",
    "andikacoolbetcuyy@gmail.com",
    "mizukikira36@gmail.com",
    "amanogawasera@outlook.com",
    "irohahoshino26@gmail.com",
    "amekoiro248@gmail.com",
    "irohadayo40@gmail.com",
    "yukisorami27@gmail.com",
    "soranoosoraaa@gmail.com",
    "hyumeka55@gmail.com",
    "hananoiroha38@gmail.com",
    "yumenoiroha27@gmail.com",
    "soranomadoka@gmail.com",
    "soranomitsuki62@gmail.com",
    "kisarasora238@gmail.com",
    "marukasora@gmail.com",
    "kawaisoramaria@gmail.com",
    "soranoayane@gmail.com",
    "hikarihina18@gmail.com",
    "mikotoray43@gmail.com",
    "sayurisora953@gmail.com",
    "mochachoco260@gmail.com",
    "mimihoney2026@outlook.com",
    "minayuki21@outlook.com",
    "hanatanimiku@outlook.com",
    "miyazakimomo@outlook.com",
    "shirakawasora@outlook.com",
    "asahinahina@outlook.com",
    "clarissora68@gmail.com",
    "soraclaris57@gmail.com",
    "hellosoraclaris@gmail.com",
    "holosora59@gmail.com",
    "harukaze60@outlook.com",
    "fuyuyuki61@outlook.com",
    "momohana62@outlook.com",
    "kumoneko63@outlook.com",
    "harunosora64@outlook.com"
        )
    }

    private var overlay: Button? = null
    private val sudahDikerjakan = mutableSetOf<String>()
    private val judulDilihat = mutableSetOf<String>()

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onServiceConnected() {
        super.onServiceConnected()
        aktif = true
        pasangOverlay()
        Thread { jalankan() }.start()
    }

    private fun pasangOverlay() {
        val wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val b = Button(this)
        b.text = "STOP"
        b.setBackgroundColor(0xCCD32F2F.toInt())
        b.setTextColor(0xFFFFFFFF.toInt())
        b.setOnClickListener { aktif = false; lepasOverlay() }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.END
        params.x = 24; params.y = 200
        wm.addView(b, params)
        overlay = b
    }

    private fun lepasOverlay() {
        overlay?.let { (getSystemService(WINDOW_SERVICE) as WindowManager).removeView(it) }
        overlay = null
    }

    // ---------- util ----------

    private fun tangkapLayar(): Bitmap {
        val latch = CountDownLatch(1)
        var hasil: Bitmap? = null
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            takeScreenshot(android.view.Display.DEFAULT_DISPLAY,
                mainExecutor,
                object : AccessibilityService.TakeScreenshotCallback {
                    override fun onSuccess(screenshot: AccessibilityService.ScreenshotResult) {
                        hasil = Bitmap.wrapHardwareBuffer(screenshot.hardwareBuffer, null)
                            .copy(Bitmap.Config.ARGB_8888, false)
                        latch.countDown()
                    }
                    override fun onFailure(errorCode: Int) { latch.countDown() }
                })
            latch.await(3, TimeUnit.SECONDS)
        }
        return hasil ?: Bitmap.createBitmap(1080, 2432, Bitmap.Config.ARGB_8888)
    }

    private fun cariTpl(nama: String, ambang: Double = 0.85): TemplateMatcher.Hasil? {
        val bmp = assets.open("templates/$nama.png").use {
            android.graphics.BitmapFactory.decodeStream(it)
        }
        return TemplateMatcher.cari(tangkapLayar(), bmp, ambang)
    }

    private fun klik(x: Int, y: Int) {
        val path = Path().apply { moveTo(x.toFloat(), y.toFloat()) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 80))
            .build()
        dispatchGesture(gesture, null, null)
        Thread.sleep(700)
    }

    private fun klikTpl(nama: String, ambang: Double = 0.85): Boolean {
        val h = cariTpl(nama, ambang) ?: return false
        klik(h.x + 40, h.y + 40)
        return true
    }

    private fun geser(panah: Int) {
        val x = 540
        val path = Path().apply {
            moveTo(x.toFloat(), 1800f)
            lineTo(x.toFloat(), (1800 - panah).toFloat())
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 300))
            .build()
        dispatchGesture(gesture, null, null)
        Thread.sleep(800)
    }

    private fun bacaJudul(): List<String> {
        val latch = CountDownLatch(1)
        var teks = ""
        val img = InputImage.fromBitmap(tangkapLayar(), 0)
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            .process(img)
            .addOnSuccessListener { teks = it.text; latch.countDown() }
            .addOnFailureListener { latch.countDown() }
        latch.await(3, TimeUnit.SECONDS)
        return teks.lines().map { it.trim() }.filter { it.length > 8 }
    }

    // ---------- alur utama ----------

    private fun jalankan() {
        while (aktif) {
            klikTpl("signin.png")
            Thread.sleep(1500)

            klikTpl("rewards.png")
            Thread.sleep(1500)

            var daily = cariTpl("daily_set.png")
            var geserDaily = 0
            while (daily == null && aktif && geserDaily < 6) {
                geser(600); geserDaily++
                daily = cariTpl("daily_set.png")
            }
            if (daily != null) {
                var play = cariTpl("play.png")
                var jumlah = 0
                while (play != null && aktif && jumlah < 3) {
                    klik(play.x + 40, play.y + 40)
                    Thread.sleep(1200)
                    klikTpl("kembali.png")
                    Thread.sleep(1000)
                    play = cariTpl("play.png")
                    jumlah++
                }
            }

            var read = cariTpl("read_earn.png")
            var geserRead = 0
            while (read == null && aktif && geserRead < 6) {
                geser(600); geserRead++
                read = cariTpl("read_earn.png")
            }
            if (read != null) {
                klik(read.x + 40, read.y + 40)
                Thread.sleep(1500)
                var i = 0
                while (i < 12 && aktif) {
                    val judul = bacaJudul()
                    val baru = judul.firstOrNull { j ->
                        j.length >= 20 && judulDilihat.none { d -> d.take(20) == j.take(20) }
                    }
                    if (baru == null) { geser(700); continue }
                    judulDilihat.add(baru.take(20))
                    val kartu = cariTpl("read_earn.png")
                    if (kartu != null) {
                        klik(kartu.x + 40, kartu.y + 40)
                        Thread.sleep(1000)
                        geser(500)
                        Thread.sleep(2000)
                        klikTpl("kembali.png")
                        Thread.sleep(1000)
                        i++
                    } else {
                        geser(700)
                    }
                }
                klikTpl("kembali.png")
                Thread.sleep(1000)
            }

            klikTpl("home.png")
            Thread.sleep(1200)
            klikTpl("profil.png")
            Thread.sleep(1500)
            klikTpl("akun_mulai.png")
            Thread.sleep(1200)

            val email = cariAkunBelum()
            if (email == null) break
            sudahDikerjakan.add(email)
        }
        aktif = false
        lepasOverlay()
    }

    private fun cariAkunBelum(): String? {
        var geser = 0
        while (geser < 8) {
            val judul = bacaJudul()
            for (j in judul) {
                for (a in AKUN) {
                    if (j.contains(a, true) && !sudahDikerjakan.contains(a)) {
                        val h = cariTpl("akun_mulai.png")
                        if (h != null) { klik(h.x + 40, h.y + 40); return a }
                    }
                }
            }
            geser(700); geser++
        }
        return null
    }
}
