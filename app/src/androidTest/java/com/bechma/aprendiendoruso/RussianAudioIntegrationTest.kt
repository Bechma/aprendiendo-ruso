package com.bechma.aprendiendoruso

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.bechma.aprendiendoruso.audio.OfflineSttStatus
import com.bechma.aprendiendoruso.audio.RussianAudioEngine
import com.bechma.aprendiendoruso.domain.CyrillicTextEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/**
 * Pruebas instrumentadas reales de TTS y STT ruso (ru-RU) en el emulador/dispositivo Android:
 * - Verifica inicialización de TextToSpeech con voces rusas instaladas y síntesis real de audio WAV.
 * - Alimenta el audio ruso sintetizado al SpeechRecognizer real mediante EXTRA_AUDIO_SOURCE (API 33+)
 *   a través de RussianAudioEngine y comprueba la transcripción cirílica end-to-end.
 */
@RunWith(AndroidJUnit4::class)
class RussianAudioIntegrationTest {

    companion object {
        private const val TAG = "RussianAudioTest"
    }

    @Test
    fun russianAudioEngineSynthesizesTtsAndRecognizesSttEndToEnd() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals(
            "El permiso RECORD_AUDIO debe estar concedido para probar STT (grantDebugSecureSettings lo otorga automáticamente).",
            PackageManager.PERMISSION_GRANTED,
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
        )

        val mainHandler = Handler(Looper.getMainLooper())
        val engineRef = AtomicReference<RussianAudioEngine>()
        val createdLatch = CountDownLatch(1)
        mainHandler.post {
            engineRef.set(RussianAudioEngine(context))
            createdLatch.countDown()
        }
        assertTrue("No se pudo crear RussianAudioEngine", createdLatch.await(5, TimeUnit.SECONDS))
        val engine = engineRef.get()

        try {
            // 1. Esperar a que TextToSpeech se inicialice con voz rusa
            waitUntil(timeoutMs = 15_000L) {
                engine.state.value.ttsReady && engine.state.value.russianVoiceAvailable
            }
            val readyState = engine.state.value
            Log.i(
                TAG,
                "TTS listo: voices=${readyState.availableRussianVoices.size} active=${readyState.activeVoiceName} " +
                    "sttAvailable=${readyState.speechRecognizerAvailable} onDevice=${readyState.onDeviceRecognizerAvailable} " +
                    "offlineStatus=${readyState.offlineRussianSttStatus}"
            )
            assertTrue("TTS no reportó voces rusas instaladas", readyState.availableRussianVoices.isNotEmpty())
            assertTrue("SpeechRecognizer no está disponible en este emulador", readyState.speechRecognizerAvailable)
            // Verificar nombres legibles/humanos (sin códigos técnicos opacos DFC/RUC/RUD/RUE/RUF/LOCAL)
            assertTrue(
                "Las etiquetas de voz no deberían mostrar códigos opacos ni LOCAL",
                readyState.availableRussianVoices.none { v ->
                    listOf("(DFC", "(RUC", "(RUD", "(RUE", "(RUF", "(LOCAL").any { v.displayLabel.contains(it) }
                }
            )
            assertTrue(
                "Las voces rusas de Google TTS deben mostrar nombres identificables",
                readyState.availableRussianVoices.any { it.displayLabel.startsWith("Anna (") || it.displayLabel.startsWith("Dmitri (") }
            )

            // Comprobar preferencia de volver a la nube (preferCloudStt) y preview por voz
            val sampleVoice = readyState.availableRussianVoices.first().voiceName
            engine.previewVoice(sampleVoice)
            engine.setPreferCloudStt(true)
            assertTrue("preferCloudStt debe activarse", engine.state.value.preferCloudStt)
            engine.setPreferCloudStt(false)
            assertTrue("preferCloudStt debe desactivarse", !engine.state.value.preferCloudStt)

            // 2. Sintetizar audio ruso real a WAV usando RussianAudioEngine
            val phrase = "Привет, как дела"
            val wavFile = File(context.cacheDir, "engine_russian_tts_test.wav")
            if (wavFile.exists()) wavFile.delete()

            val synthLatch = CountDownLatch(1)
            val synthOk = AtomicReference(false)
            engine.synthesizeRussianToFile(phrase, wavFile, slow = false) { ok ->
                synthOk.set(ok)
                synthLatch.countDown()
            }
            assertTrue("Timeout sintetizando TTS ruso", synthLatch.await(15, TimeUnit.SECONDS))
            assertTrue("Falló la síntesis TTS rusa a archivo WAV", synthOk.get())
            assertTrue(
                "El WAV sintetizado está vacío (${wavFile.length()} bytes)",
                wavFile.exists() && wavFile.length() > 4096
            )

            val wavInfo = parseWav(wavFile.readBytes())
            Log.i(
                TAG,
                "WAV sintetizado: bytes=${wavFile.length()} rate=${wavInfo.sampleRate} ch=${wavInfo.channels} pcm=${wavInfo.pcm.size}"
            )

            // 3. Probar SpeechRecognizer real end-to-end mediante EXTRA_AUDIO_SOURCE (API 33+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val pcm16kMono = convertTo16kMonoPcm16(wavInfo)

                val onlineHypotheses = recognizePcmViaEngine(engine, pcm16kMono, preferOffline = false)
                Log.i(TAG, "STT online/default hypotheses=$onlineHypotheses stateMsg=${engine.state.value.statusMessageEs}")
                assertTrue(
                    "STT online/default no devolvió hipótesis rusas (msg=${engine.state.value.statusMessageEs})",
                    onlineHypotheses.isNotEmpty()
                )
                val onlineEval = CyrillicTextEvaluator.evaluateSpokenHypotheses(onlineHypotheses, phrase)
                Log.i(
                    TAG,
                    "Evaluación STT online: match=${onlineEval.isMatch} similarity=${onlineEval.similarityPercent}% " +
                        "input='${onlineEval.normalizedInput}' expected='${onlineEval.normalizedExpected}'"
                )
                assertTrue(
                    "La transcripción STT online $onlineHypotheses no coincidió con '$phrase' (${onlineEval.similarityPercent}%)",
                    onlineEval.isMatch
                )

                // Comprobar estado offline STT y, si el paquete ru-RU está instalado, verificar también STT 100% offline
                waitUntil(timeoutMs = 5_000L) {
                    engine.state.value.offlineRussianSttStatus != OfflineSttStatus.UNKNOWN
                }
                val offlineStatus = engine.state.value.offlineRussianSttStatus
                Log.i(TAG, "Estado final STT offline ru-RU: $offlineStatus")
                if (offlineStatus == OfflineSttStatus.INSTALLED) {
                    val offlineHypotheses = recognizePcmViaEngine(engine, pcm16kMono, preferOffline = true)
                    Log.i(TAG, "STT offline hypotheses=$offlineHypotheses stateMsg=${engine.state.value.statusMessageEs}")
                    assertTrue(
                        "STT offline ru-RU no devolvió hipótesis (msg=${engine.state.value.statusMessageEs})",
                        offlineHypotheses.isNotEmpty()
                    )
                    val offlineEval = CyrillicTextEvaluator.evaluateSpokenHypotheses(offlineHypotheses, phrase)
                    Log.i(
                        TAG,
                        "Evaluación STT offline: match=${offlineEval.isMatch} similarity=${offlineEval.similarityPercent}% " +
                            "input='${offlineEval.normalizedInput}' expected='${offlineEval.normalizedExpected}'"
                    )
                    assertTrue(
                        "La transcripción STT offline $offlineHypotheses no coincidió con '$phrase' (${offlineEval.similarityPercent}%)",
                        offlineEval.isMatch
                    )
                }
            }
        } finally {
            val releaseLatch = CountDownLatch(1)
            mainHandler.post {
                engine.release()
                releaseLatch.countDown()
            }
            releaseLatch.await(5, TimeUnit.SECONDS)
        }
    }

    private fun recognizePcmViaEngine(
        engine: RussianAudioEngine,
        pcm16kMono: ByteArray,
        preferOffline: Boolean
    ): List<String> {
        val pipe = ParcelFileDescriptor.createPipe()
        val readFd = pipe[0]
        val writeFd = pipe[1]

        val writerThread = Thread {
            try {
                ParcelFileDescriptor.AutoCloseOutputStream(writeFd).use { out ->
                    val chunkSize = 3200 // 100 ms a 16 kHz 16-bit mono
                    repeat(4) {
                        out.write(ByteArray(chunkSize))
                        out.flush()
                        Thread.sleep(50)
                    }
                    var offset = 0
                    while (offset < pcm16kMono.size) {
                        val len = minOf(chunkSize, pcm16kMono.size - offset)
                        out.write(pcm16kMono, offset, len)
                        out.flush()
                        offset += len
                        Thread.sleep(60)
                    }
                    repeat(15) {
                        out.write(ByteArray(chunkSize))
                        out.flush()
                        Thread.sleep(60)
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Escritura de pipe finalizada: ${e.message}")
            }
        }

        val sttLatch = CountDownLatch(1)
        val hypothesesRef = AtomicReference<List<String>>(emptyList())

        writerThread.start()
        engine.startListeningRussianWithAudioSource(
            audioSource = readFd,
            sampleRateHz = 16000,
            preferOffline = preferOffline
        ) { hypotheses ->
            Log.i(TAG, "RussianAudioEngine STT(preferOffline=$preferOffline) callback: $hypotheses")
            hypothesesRef.set(hypotheses)
            sttLatch.countDown()
        }

        sttLatch.await(25, TimeUnit.SECONDS)
        writerThread.interrupt()
        try {
            readFd.close()
        } catch (_: Exception) {
        }
        return hypothesesRef.get()
    }

    private fun waitUntil(timeoutMs: Long, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            if (condition()) return
            Thread.sleep(100)
        }
        assertTrue("Timeout esperando condición (${timeoutMs}ms)", condition())
    }

    private data class WavData(
        val sampleRate: Int,
        val channels: Int,
        val bitsPerSample: Int,
        val pcm: ByteArray
    )

    private fun parseWav(bytes: ByteArray): WavData {
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        var pos = 12
        var sampleRate = 24000
        var channels = 1
        var bitsPerSample = 16
        var pcm = ByteArray(0)

        while (pos + 8 <= bytes.size) {
            val chunkId = String(bytes, pos, 4, Charsets.US_ASCII)
            val chunkSize = buf.getInt(pos + 4)
            val dataStart = pos + 8
            if (chunkId == "fmt " && dataStart + 16 <= bytes.size) {
                channels = buf.getShort(dataStart + 2).toInt() and 0xFFFF
                sampleRate = buf.getInt(dataStart + 4)
                bitsPerSample = buf.getShort(dataStart + 14).toInt() and 0xFFFF
            } else if (chunkId == "data") {
                val end = minOf(bytes.size, dataStart + chunkSize)
                pcm = bytes.copyOfRange(dataStart, end)
                break
            }
            pos = dataStart + chunkSize + (chunkSize and 1)
        }
        return WavData(sampleRate, channels, bitsPerSample, pcm)
    }

    private fun convertTo16kMonoPcm16(wav: WavData): ByteArray {
        require(wav.bitsPerSample == 16) { "Expected 16-bit PCM, got ${wav.bitsPerSample}" }
        val inBuf = ByteBuffer.wrap(wav.pcm).order(ByteOrder.LITTLE_ENDIAN)
        val totalFrames = wav.pcm.size / (2 * wav.channels)
        val mono = ShortArray(totalFrames) { frame ->
            var sum = 0
            for (ch in 0 until wav.channels) {
                sum += inBuf.getShort((frame * wav.channels + ch) * 2).toInt()
            }
            (sum / wav.channels).toShort()
        }
        if (wav.sampleRate == 16000) {
            val out = ByteBuffer.allocate(mono.size * 2).order(ByteOrder.LITTLE_ENDIAN)
            mono.forEach { out.putShort(it) }
            return out.array()
        }
        val outFrames = ((totalFrames.toLong() * 16000L) / wav.sampleRate.toLong()).toInt()
        val out = ByteBuffer.allocate(outFrames * 2).order(ByteOrder.LITTLE_ENDIAN)
        val ratio = wav.sampleRate.toDouble() / 16000.0
        for (i in 0 until outFrames) {
            val srcPos = i * ratio
            val idx0 = srcPos.toInt().coerceIn(0, totalFrames - 1)
            val idx1 = (idx0 + 1).coerceIn(0, totalFrames - 1)
            val frac = srcPos - idx0
            val sample = (mono[idx0] * (1.0 - frac) + mono[idx1] * frac).toInt().coerceIn(-32768, 32767)
            out.putShort(sample.toShort())
        }
        return out.array()
    }
}
