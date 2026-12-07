package com.flora.app

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.View
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.flora.app.databinding.ActivityDiagnosisBinding
import com.flora.app.util.Config
import com.flora.app.util.HttpException
import com.flora.app.util.PlantNet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max

class DiagnosisActivity : AppCompatActivity() {
    private lateinit var b: ActivityDiagnosisBinding

    // L'appareil photo du système est utilisé : aucune permission CAMERA nécessaire.
    private val camera = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) analyse(bmp)
    }
    private val gallery = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
            contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }?.let { analyse(it) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityDiagnosisBinding.inflate(layoutInflater)
        setContentView(b.root)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        b.tvResult.text = "Prenez ou choisissez une photo de feuille ou de fleur pour identifier votre plante."
        b.btnCamera.setOnClickListener { camera.launch(null) }
        b.btnGallery.setOnClickListener { gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
    }

    private fun analyse(src: Bitmap) {
        val ratio = 1024f / max(src.width, src.height)
        val bmp = if (ratio < 1f) Bitmap.createScaledBitmap(src, (src.width * ratio).toInt(), (src.height * ratio).toInt(), true) else src
        b.ivPhoto.setImageBitmap(bmp)
        if (Config.PLANTNET_API_KEY.isBlank()) {
            b.tvResult.text = "⚙️ Ajoutez votre clé API Pl@ntNet dans util/Config.kt pour activer l'identification."
            return
        }
        val jpeg = ByteArrayOutputStream().also { bmp.compress(Bitmap.CompressFormat.JPEG, 85, it) }.toByteArray()
        b.progress.visibility = View.VISIBLE
        b.tvResult.text = "Analyse en cours..."
        lifecycleScope.launch {
            val text = try {
                withContext(Dispatchers.IO) { PlantNet.identify(jpeg) }
            } catch (e: HttpException) {
                if (e.code == 404) "Aucune plante reconnue. Essayez une photo plus nette." else "Erreur du service (${e.code})."
            } catch (e: Exception) {
                "Erreur réseau. Vérifiez votre connexion internet."
            }
            b.progress.visibility = View.GONE
            b.tvResult.text = text
        }
    }
}
