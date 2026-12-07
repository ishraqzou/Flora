package com.flora.app.util

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.net.Uri
import android.widget.Toast
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

fun Context.toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

object Util {
    const val DAY = 86_400_000L

    val categories = listOf("Légumes", "Fleurs", "Plantes d'intérieur", "Aromatiques", "Arbres", "Succulentes")
    val reminderTypes = listOf("Arrosage", "Engrais", "Rempotage", "Taille", "Traitement")
    val frequencies = listOf(
        "Une seule fois" to 0, "Tous les jours" to 1, "Tous les 3 jours" to 3,
        "Chaque semaine" to 7, "Toutes les 2 semaines" to 14, "Chaque mois" to 30
    )

    private val fmtDate = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE)
    private val fmtDateTime = SimpleDateFormat("dd/MM/yyyy 'à' HH:mm", Locale.FRANCE)
    fun date(ms: Long): String = fmtDate.format(Date(ms))
    fun dateTime(ms: Long): String = fmtDateTime.format(Date(ms))

    fun freqLabel(days: Int) = frequencies.firstOrNull { it.second == days }?.first ?: "Tous les $days jours"

    fun careTips(category: String): List<String> = when (category) {
        "Légumes" -> listOf("Arrosez régulièrement, de préférence le matin.", "Apportez de l'engrais pendant la croissance.", "Surveillez pucerons et limaces.")
        "Fleurs" -> listOf("Retirez les fleurs fanées pour favoriser la floraison.", "Arrosez au pied, sans mouiller les fleurs.", "Un engrais floraison toutes les 2 semaines.")
        "Plantes d'intérieur" -> listOf("Placez-la près d'une fenêtre lumineuse, sans soleil direct fort.", "Arrosez quand le dessus du terreau est sec.", "Essuyez les feuilles pour enlever la poussière.")
        "Aromatiques" -> listOf("Beaucoup de soleil (6 h par jour).", "Pincez les tiges pour faire ramifier.", "Évitez l'excès d'eau.")
        "Arbres" -> listOf("Arrosage profond mais espacé.", "Paillez le pied pour garder l'humidité.", "Taillez en fin d'hiver.")
        "Succulentes" -> listOf("Arrosez très peu : laissez le sol sécher complètement.", "Un maximum de lumière.", "Utilisez un sol très drainant.")
        else -> listOf("Observez régulièrement les feuilles.", "Adaptez l'arrosage aux besoins de la plante.", "Vérifiez que le sol est adapté.")
    }

    fun careInfo(category: String): List<String> = when (category) {
        "Légumes" -> listOf("💧 Arrosage : Régulier, sol frais", "🍂 Saison : Printemps / été", "🌱 Sol : Riche et bien drainé", "🌞 Climat : Ensoleillé")
        "Succulentes" -> listOf("💧 Arrosage : Rare (sol sec)", "🍂 Saison : Toute l'année", "🌱 Sol : Sableux, très drainant", "🌞 Climat : Chaud et lumineux")
        "Plantes d'intérieur" -> listOf("💧 Arrosage : Selon le séchage du sol", "🍂 Saison : Toute l'année", "🌱 Sol : Terreau léger", "🌞 Climat : Lumière indirecte")
        else -> listOf("💧 Arrosage : Selon le séchage du sol", "🍂 Saison : Selon l'espèce", "🌱 Sol : Sol léger et bien drainé", "🌞 Climat : Climat tempéré")
    }

    fun weatherAdvice(temp: Double, humidity: Int, precip: Double, wind: Double, tMax: Double, tMin: Double): String {
        val l = mutableListOf<String>()
        if (precip > 1.0) l.add("🌧 Il pleut : inutile d'arroser les plantes en extérieur aujourd'hui.")
        if (tMax >= 32) l.add("🔥 Forte chaleur : arrosez tôt le matin ou le soir et protégez du soleil de midi.")
        else if (tMax >= 25) l.add("☀️ Temps chaud : surveillez l'humidité du sol, arrosez un peu plus souvent.")
        if (tMin <= 3) l.add("❄️ Risque de gel : rentrez ou protégez les plantes sensibles.")
        else if (tMin <= 10) l.add("🌡 Nuits fraîches : limitez l'arrosage et évitez l'engrais.")
        if (wind >= 30) l.add("💨 Vent fort : abritez les plantes fragiles et les pots légers.")
        if (humidity >= 80) l.add("💦 Air très humide : aérez bien et surveillez les champignons.")
        if (humidity <= 30) l.add("🏜 Air sec : brumisez les plantes d'intérieur tropicales.")
        if (l.isEmpty()) l.add("🌿 Conditions idéales : suivez simplement votre routine d'entretien habituelle.")
        return l.joinToString("\n\n")
    }

    fun weatherText(code: Int): String = when (code) {
        0 -> "☀️ Ciel dégagé"
        1, 2 -> "🌤 Partiellement nuageux"
        3 -> "☁️ Couvert"
        45, 48 -> "🌫 Brouillard"
        in 51..57 -> "🌦 Bruine"
        in 61..67, in 80..82 -> "🌧 Pluie"
        in 71..77, 85, 86 -> "❄️ Neige"
        95, 96, 99 -> "⛈ Orage"
        else -> "🌡 Variable"
    }

    /** Copie l'image choisie dans le stockage interne pour qu'elle reste accessible. */
    fun copyToInternal(ctx: Context, uri: Uri): String? = try {
        val f = File(ctx.filesDir, "img_${System.currentTimeMillis()}.jpg")
        ctx.contentResolver.openInputStream(uri)?.use { i -> f.outputStream().use { o -> i.copyTo(o) } }
        Uri.fromFile(f).toString()
    } catch (e: Exception) { null }

    fun pickDate(ctx: Context, cal: Calendar, done: () -> Unit) {
        DatePickerDialog(ctx, { _, y, m, d -> cal.set(y, m, d); done() },
            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }

    fun pickTime(ctx: Context, cal: Calendar, done: () -> Unit) {
        TimePickerDialog(ctx, { _, h, m -> cal.set(Calendar.HOUR_OF_DAY, h); cal.set(Calendar.MINUTE, m); cal.set(Calendar.SECOND, 0); done() },
            cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
    }
}
