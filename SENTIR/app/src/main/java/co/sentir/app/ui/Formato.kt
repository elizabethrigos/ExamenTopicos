package co.sentir.app.ui

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Utilidades de formato en español (Colombia). */
object Formato {
    private val es = Locale("es", "CO")
    private val fmtFechaCorta = DateTimeFormatter.ofPattern("d MMM", es)
    private val fmtFechaLarga = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", es)
    private val fmtHora = DateTimeFormatter.ofPattern("H:mm", es)
    private val fmtMesAnio = DateTimeFormatter.ofPattern("MMMM yyyy", es)
    private val fmtMes = DateTimeFormatter.ofPattern("MMMM", es)

    private fun parseFecha(texto: String): LocalDate? =
        runCatching { LocalDate.parse(texto.take(10)) }.getOrNull()

    private fun parseHora(texto: String): LocalTime? =
        runCatching { LocalTime.parse(texto) }.getOrNull()

    /** "6 oct" */
    fun fechaCorta(f: String): String = parseFecha(f)?.format(fmtFechaCorta)?.replace(".", "") ?: f

    /** "14:20" */
    fun hora(h: String): String = parseHora(h)?.format(fmtHora) ?: h.take(5)

    /** "6 oct · 14:20" */
    fun fechaHoraCorta(f: String, h: String) = "${fechaCorta(f)} · ${hora(h)}"

    /** "6 de octubre de 2026 · 14:20" */
    fun fechaHoraLarga(f: String, h: String): String =
        "${parseFecha(f)?.format(fmtFechaLarga) ?: f} · ${hora(h)}"

    /** "7 oct · 9:41" con la hora actual del teléfono. */
    fun ahora(): String {
        val n = LocalDateTime.now()
        return "${n.format(fmtFechaCorta).replace(".", "")} · ${n.format(fmtHora)}"
    }

    fun ahoraHora(): String = LocalTime.now().format(fmtHora)

    /** Parámetro "mes" de la API: "2026-10". */
    fun mesApi(m: YearMonth): String = m.toString()

    /** "Octubre 2026" */
    fun mesAnio(m: YearMonth): String = m.format(fmtMesAnio).replaceFirstChar { it.uppercase(es) }

    /** "Septiembre" */
    fun mes(m: YearMonth): String = m.format(fmtMes).replaceFirstChar { it.uppercase(es) }

    /** "octubre" */
    fun mesMinuscula(m: YearMonth): String = m.format(fmtMes)

    /** "120 kg", "8 ud." */
    fun cantidad(valor: Int, unidad: String) = "$valor $unidad"

    /** "+40 kg" / "−2 kg" */
    fun conSigno(valor: Int, unidad: String): String =
        if (valor >= 0) "+$valor $unidad" else "−${-valor} $unidad"

    /** "Unidad: kilogramos (kg)" */
    fun nombreUnidad(unidad: String): String {
        val nombre = when (unidad.lowercase(es).trim('.')) {
            "kg" -> "kilogramos"
            "g" -> "gramos"
            "l", "lt", "litro", "litros" -> "litros"
            "ml" -> "mililitros"
            "ud", "und", "unidad", "unidades" -> "unidades"
            "kits", "kit" -> "kits"
            "paquetes", "paq" -> "paquetes"
            else -> null
        }
        return if (nombre == null || nombre == unidad) unidad else "$nombre ($unidad)"
    }

    /** Organizacion comunitaria, familia, ... (enum de la API Entregas). */
    val tiposDestinatario = listOf(
        "organizacion_comunitaria" to "Organización comunitaria",
        "familia" to "Familia",
        "institucion" to "Institución",
        "persona_natural" to "Persona natural",
        "otro" to "Otro"
    )

    fun tipoDestinatario(clave: String) =
        tiposDestinatario.firstOrNull { it.first == clave }?.second ?: clave

    private val regexCorreo = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    fun correoValido(c: String) = regexCorreo.matches(c.trim())

    /** "Calle 12 # 8-45, barrio Santa Clara" → "Barrio Santa Clara" */
    fun barrio(direccion: String): String {
        val partes = direccion.split(",")
        return if (partes.size > 1) partes.last().trim().replaceFirstChar { it.uppercase(es) }
        else direccion
    }

    /** Departamentos de Colombia para el listado de centros. */
    val departamentos = listOf(
        "Amazonas", "Antioquia", "Arauca", "Atlántico", "Bogotá D.C.", "Bolívar", "Boyacá",
        "Caldas", "Caquetá", "Casanare", "Cauca", "Cesar", "Chocó", "Córdoba", "Cundinamarca",
        "Guainía", "Guaviare", "Huila", "La Guajira", "Magdalena", "Meta", "Nariño",
        "Norte de Santander", "Putumayo", "Quindío", "Risaralda", "San Andrés y Providencia",
        "Santander", "Sucre", "Tolima", "Valle del Cauca", "Vaupés", "Vichada"
    )
}
