package com.example.piano

// Importaciones necesarias para audio, interfaz y ciclo de vida
import android.media.SoundPool
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// Clase principal de la aplicación
// Hereda de AppCompatActivity para manejar el ciclo de vida y UI
class MainActivity : AppCompatActivity() {

    // SoundPool permite reproducir sonidos cortos con baja latencia (ideal para piano)
    private lateinit var soundPool: SoundPool

    // Mapa que relaciona el nombre de la nota ("do", "re#", etc.)
    // con el ID del sonido cargado en memoria
    private val soundMap = mutableMapOf<String, Int>()

    // Referencias a componentes del XML
    private lateinit var edtNotas: EditText      // Campo para escribir notas
    private lateinit var btnPlayTexto: Button    // Botón para reproducir texto
    private lateinit var btnRecord: Button       // Botón para grabar
    private lateinit var btnPlay: Button         // Botón para reproducir grabación

    // Variables para control de grabación
    private var isRecording = false               // Indica si se está grabando
    private var startTime = 0L                    // Tiempo inicial de grabación

    // Lista que almacena pares (nota, tiempo en ms)
    // Sirve para reproducir la grabación con el mismo ritmo
    private val recordedNotes = mutableListOf<Pair<String, Long>>()

    // Metodo que se ejecuta al iniciar la actividad
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Habilita el uso de toda la pantalla (edge to edge)
        enableEdgeToEdge()

        // Carga el diseño XML
        setContentView(R.layout.activity_main)

        // Ajusta márgenes para no tapar contenido con barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Enlace entre variables Kotlin y elementos del XML
        edtNotas = findViewById(R.id.edtNotas)
        btnPlayTexto = findViewById(R.id.btnPlayTexto)
        btnRecord = findViewById(R.id.btnRecord)
        btnPlay = findViewById(R.id.btnPlay)

        // Inicializa el sistema de audio
        initSoundPool()

        // Inicializa los eventos de los botones
        initButtons()
    }

    // ===================== AUDIO =====================
    // Inicializa SoundPool y carga todas las notas musicales
    private fun initSoundPool() {

        // Se configura SoundPool con máximo 10 sonidos simultáneos
        soundPool = SoundPool.Builder()
            .setMaxStreams(10)
            .build()

        // NOTAS NATURALES
        // IMPORTANTE: no se usa do.wav porque "do" es palabra reservada en Java/Kotlin
        // Por eso se usa do_n.wav como nombre del recurso
        soundMap["do"] = soundPool.load(this, R.raw.do_n, 1)
        soundMap["re"] = soundPool.load(this, R.raw.re, 1)
        soundMap["mi"] = soundPool.load(this, R.raw.mi, 1)
        soundMap["fa"] = soundPool.load(this, R.raw.fa, 1)
        soundMap["sol"] = soundPool.load(this, R.raw.sol, 1)
        soundMap["la"] = soundPool.load(this, R.raw.la, 1)
        soundMap["si"] = soundPool.load(this, R.raw.si, 1)

        // NOTAS SOSTENIDAS
        soundMap["do#"] = soundPool.load(this, R.raw.do_s, 1)
        soundMap["re#"] = soundPool.load(this, R.raw.re_s, 1)
        soundMap["fa#"] = soundPool.load(this, R.raw.fa_s, 1)
        soundMap["sol#"] = soundPool.load(this, R.raw.sol_s, 1)
        soundMap["la#"] = soundPool.load(this, R.raw.la_s, 1)

        // NOTAS BEMOLES
        soundMap["reb"] = soundPool.load(this, R.raw.reb, 1)
        soundMap["mib"] = soundPool.load(this, R.raw.mib, 1)
        soundMap["solb"] = soundPool.load(this, R.raw.solb, 1)
        soundMap["lab"] = soundPool.load(this, R.raw.lab, 1)
        soundMap["sib"] = soundPool.load(this, R.raw.sib, 1)
    }

    // Reproduce una nota buscando su ID en el mapa
    private fun playNote(note: String) {
        soundMap[note.lowercase()]?.let {
            // leftVolume, rightVolume, priority, loop, rate
            soundPool.play(it, 1f, 1f, 1, 0, 1f)
        }
    }

    // ===================== CLICK TECLAS =====================
    // Metodo llamado desde el XML cuando se presiona una tecla del piano
    fun onKeyClick(view: View) {

        // Obtiene el texto del botón (ej: DO, RE, MI)
        val note = (view as Button).text.toString().lowercase()

        // Reproduce la nota presionada
        playNote(note)

        // Si está grabando, guarda la nota y el tiempo
        if (isRecording) {
            val time = System.currentTimeMillis() - startTime
            recordedNotes.add(note to time)
        }
    }

    // ===================== BOTONES =====================
    // Configura los eventos de los botones principales
    private fun initButtons() {

        // BOTÓN: Reproducir texto escrito
        btnPlayTexto.setOnClickListener {

            // Obtiene el texto ingresado
            val texto = edtNotas.text.toString().trim()
            if (texto.isEmpty()) return@setOnClickListener

            // Divide las notas por espacios
            val notas = texto.split("\\s+".toRegex())
            var delay = 0L

            // Reproduce cada nota con un pequeño retardo
            for (nota in notas) {
                Handler(Looper.getMainLooper()).postDelayed({
                    playNote(nota)
                }, delay)
                delay += 600 // Tiempo entre notas
            }
        }

        // BOTÓN: Grabar
        btnRecord.setOnClickListener {
            recordedNotes.clear()                // Borra grabaciones previas
            startTime = System.currentTimeMillis() // Marca inicio
            isRecording = true                   // Activa grabación
        }

        // BOTÓN: Reproducir grabación
        btnPlay.setOnClickListener {
            isRecording = false                  // Detiene grabación

            // Reproduce las notas respetando el tiempo original
            for (note in recordedNotes) {
                Handler(Looper.getMainLooper()).postDelayed({
                    playNote(note.first)
                }, note.second)
            }
        }
    }

    // Se ejecuta cuando la actividad se destruye
    override fun onDestroy() {
        super.onDestroy()

        // Libera recursos de audio para evitar fugas de memoria
        soundPool.release()
    }
}
