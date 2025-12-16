package id.akaruuu.storybook_kids

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class HomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val btnStart = findViewById<Button>(R.id.btnStart)
        val btnShare = findViewById<Button>(R.id.btnShare)
        val btnRate = findViewById<Button>(R.id.btnRate)

        // 1. Tombol Mulai Baca
        btnStart.setOnClickListener {
            val intent = Intent(this, LibraryActivity::class.java)
            startActivity(intent)
        }

        // 2. Tombol Share Apps
        btnShare.setOnClickListener {
            shareApp()
        }

        // 3. Tombol Review / Rate Apps
        btnRate.setOnClickListener {
            rateApp()
        }
    }

    private fun shareApp() {
        try {
            val shareIntent = Intent(Intent.ACTION_SEND)
            shareIntent.type = "text/plain"
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Aplikasi Dunia Cerita")
            var shareMessage = "\nAyo baca cerita seru buat anak di aplikasi Dunia Cerita!\n\n"
            // Mengambil ID aplikasi secara otomatis
            shareMessage = shareMessage + "https://play.google.com/store/apps/details?id=" + BuildConfig.APPLICATION_ID + "\n"
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage)
            startActivity(Intent.createChooser(shareIntent, "Bagikan ke:"))
        } catch (e: Exception) {
            Toast.makeText(this, "Gagal membagikan aplikasi", Toast.LENGTH_SHORT).show()
        }
    }

    private fun rateApp() {
        val uri: Uri = Uri.parse("market://details?id=$packageName")
        val goToMarket = Intent(Intent.ACTION_VIEW, uri)

        // Menambahkan flag agar saat kembali, user tidak terjebak di Play Store
        goToMarket.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY or
                Intent.FLAG_ACTIVITY_NEW_DOCUMENT or
                Intent.FLAG_ACTIVITY_MULTIPLE_TASK)

        try {
            startActivity(goToMarket)
        } catch (e: ActivityNotFoundException) {
            // Jika Play Store tidak terinstall, buka lewat browser
            startActivity(Intent(Intent.ACTION_VIEW,
                Uri.parse("http://play.google.com/store/apps/details?id=$packageName")))
        }
    }
}