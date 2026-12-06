package com.example.ui.components

import android.content.Context
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import androidx.annotation.RawRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.LessonModule
import com.example.habits.HabitStore
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.InkMuted
import com.example.ui.theme.LocalWoodlandColors
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.ParchmentTonal
import java.util.Locale

enum class AudioSection {
  PART_1_STORY,
  PART_2_REAL,
}

@Stable
class LessonAudioController(context: Context) {
  private val appContext = context.applicationContext
  private val mainHandler = Handler(Looper.getMainLooper())

  // --- TTS fallback state ---
  var isReady by mutableStateOf(false)
    private set

  var isUnavailable by mutableStateOf(false)
    private set

  var activeSection by mutableStateOf<AudioSection?>(null)
    private set

  var speechRate by mutableFloatStateOf(1.0f)
    private set

  var currentChunkIndex by mutableIntStateOf(0)
    private set

  var totalChunks by mutableIntStateOf(0)
    private set

  var availableVoicesCount by mutableIntStateOf(0)
    private set

  var selectedVoiceIndex by mutableIntStateOf(0)
    private set

  // --- Podcast MediaPlayer state ---
  var loadedPodcastModuleId by mutableStateOf<Int?>(null)
    private set

  var isPodcastPlaying by mutableStateOf(false)
    private set

  var podcastPositionMs by mutableIntStateOf(0)
    private set

  var podcastDurationMs by mutableIntStateOf(0)
    private set

  var podcastError by mutableStateOf(false)
    private set

  private var mediaPlayer: MediaPlayer? = null
  private var italianVoices: List<Voice> = emptyList()
  private var currentChunks: List<String> = emptyList()
  private val utterancePrefix: String = "pg"
  private var sessionId: Int = 0

  private val progressTicker =
    object : Runnable {
      override fun run() {
        val player = mediaPlayer
        if (player != null && isPodcastPlaying) {
          runCatching {
            podcastPositionMs = player.currentPosition.coerceAtLeast(0)
            if (podcastDurationMs <= 0) {
              podcastDurationMs = player.duration.coerceAtLeast(0)
            }
          }
          mainHandler.postDelayed(this, 250L)
        }
      }
    }

  private val tts: TextToSpeech =
    TextToSpeech(appContext) { status ->
      mainHandler.post {
        if (status == TextToSpeech.SUCCESS) {
          val result = setItalianLocale()
          if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            isReady = false
            isUnavailable = true
          } else {
            loadBestItalianVoices()
            isReady = true
            isUnavailable = false
          }
        } else {
          isReady = false
          isUnavailable = true
        }
      }
    }

  init {
    tts.setOnUtteranceProgressListener(
      object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) {
          val parsed = parseUtterance(utteranceId) ?: return
          mainHandler.post {
            if (parsed.first == sessionId) {
              currentChunkIndex = parsed.second
            }
          }
        }

        override fun onDone(utteranceId: String?) {
          val parsed = parseUtterance(utteranceId) ?: return
          mainHandler.post {
            if (parsed.first == sessionId && parsed.second >= totalChunks - 1) {
              activeSection = null
              currentChunkIndex = 0
              totalChunks = 0
            }
          }
        }

        @Deprecated("Deprecated in Java")
        override fun onError(utteranceId: String?) {
          val parsed = parseUtterance(utteranceId) ?: return
          mainHandler.post {
            if (parsed.first == sessionId) {
              activeSection = null
              currentChunkIndex = 0
              totalChunks = 0
            }
          }
        }
      }
    )
  }

  private fun setItalianLocale(): Int {
    val primary = tts.setLanguage(Locale.ITALIAN)
    return if (primary == TextToSpeech.LANG_MISSING_DATA || primary == TextToSpeech.LANG_NOT_SUPPORTED) {
      tts.setLanguage(Locale("it", "IT"))
    } else {
      primary
    }
  }

  private fun loadBestItalianVoices() {
    val candidates =
      runCatching {
        tts.voices
          .orEmpty()
          .filter {
            it.locale.language.equals("it", ignoreCase = true) &&
              !it.features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
          }
          .sortedWith(
            compareByDescending<Voice> { it.quality }
              .thenBy { it.isNetworkConnectionRequired }
              .thenBy { it.name }
          )
          .take(6)
      }.getOrDefault(emptyList())

    italianVoices = candidates
    availableVoicesCount = candidates.size
    selectedVoiceIndex = 0
    if (candidates.isNotEmpty()) {
      runCatching { tts.voice = candidates.first() }
    }
  }

  private fun parseUtterance(utteranceId: String?): Pair<Int, Int>? {
    if (utteranceId == null) return null
    val parts = utteranceId.split("_")
    if (parts.size != 3 || parts[0] != utterancePrefix) return null
    val sId = parts[1].toIntOrNull() ?: return null
    val idx = parts[2].toIntOrNull() ?: return null
    return sId to idx
  }

  // --- Podcast controls ---

  fun preparePodcastIfAvailable(module: LessonModule) {
    val resId = module.podcastAudioResId
    if (resId == null) {
      if (loadedPodcastModuleId != null) releasePodcastPlayer()
      return
    }
    if (loadedPodcastModuleId == module.id && mediaPlayer != null) return
    loadPodcastResource(module.id, resId)
  }

  private fun loadPodcastResource(moduleId: Int, @RawRes resId: Int): Boolean {
    releasePodcastPlayer()
    podcastError = false
    val created = runCatching { MediaPlayer.create(appContext, resId) }.getOrNull()
    if (created == null) {
      podcastError = true
      return false
    }
    created.setOnCompletionListener {
      mainHandler.removeCallbacks(progressTicker)
      isPodcastPlaying = false
      podcastPositionMs = 0
      runCatching { created.seekTo(0) }
    }
    created.setOnErrorListener { _, _, _ ->
      mainHandler.removeCallbacks(progressTicker)
      isPodcastPlaying = false
      podcastError = true
      true
    }
    mediaPlayer = created
    loadedPodcastModuleId = moduleId
    podcastDurationMs = runCatching { created.duration.coerceAtLeast(0) }.getOrDefault(0)
    podcastPositionMs = 0
    return true
  }

  fun togglePodcast(module: LessonModule) {
    val resId = module.podcastAudioResId ?: return
    stopTtsOnly()

    if (loadedPodcastModuleId != module.id || mediaPlayer == null) {
      if (!loadPodcastResource(module.id, resId)) return
    }

    val player = mediaPlayer ?: return
    if (isPodcastPlaying) {
      runCatching {
        if (player.isPlaying) player.pause()
        podcastPositionMs = player.currentPosition.coerceAtLeast(0)
      }
      isPodcastPlaying = false
      mainHandler.removeCallbacks(progressTicker)
    } else {
      runCatching {
        applyPodcastSpeed(player, speechRate)
        player.start()
      }.onSuccess {
        isPodcastPlaying = true
        mainHandler.removeCallbacks(progressTicker)
        mainHandler.post(progressTicker)
        HabitStore.getInstance(appContext).recordPodcastActivity()
      }.onFailure {
        podcastError = true
      }
    }
  }

  fun seekPodcastTo(positionMs: Int) {
    val player = mediaPlayer ?: return
    val clamped = positionMs.coerceIn(0, podcastDurationMs.coerceAtLeast(0))
    runCatching { player.seekTo(clamped) }
    podcastPositionMs = clamped
  }

  fun seekPodcastBy(deltaMs: Int) {
    val player = mediaPlayer ?: return
    val current = runCatching { player.currentPosition }.getOrDefault(podcastPositionMs)
    seekPodcastTo(current + deltaMs)
  }

  private fun applyPodcastSpeed(player: MediaPlayer, speed: Float) {
    runCatching {
      val params: PlaybackParams = player.playbackParams
      params.speed = speed
      player.playbackParams = params
    }
  }

  private fun releasePodcastPlayer() {
    mainHandler.removeCallbacks(progressTicker)
    runCatching {
      mediaPlayer?.let {
        if (it.isPlaying) it.stop()
        it.release()
      }
    }
    mediaPlayer = null
    loadedPodcastModuleId = null
    isPodcastPlaying = false
    podcastPositionMs = 0
    podcastDurationMs = 0
    podcastError = false
  }

  // --- TTS controls ---

  fun toggleSection(section: AudioSection, module: LessonModule) {
    if (activeSection == section) {
      stopTtsOnly()
    } else {
      playSection(section, module)
    }
  }

  fun playSection(section: AudioSection, module: LessonModule) {
    if (!isReady) return
    releasePodcastPlayer()
    val rawText =
      when (section) {
        AudioSection.PART_1_STORY ->
          "Modulo ${module.number}: ${module.fullTitle}. Parte prima: la spiegazione con scoiattoli e ghiande.\n\n${module.squirrelStory}"
        AudioSection.PART_2_REAL ->
          "Parte seconda: come funziona nell'economia reale.\n\n" +
            "1. I meccanismi reali.\n${module.realMechanisms}\n\n" +
            "2. Le prove e i fondamenti.\n${module.evidenceAndFoundations}\n\n" +
            "3. L'impatto concreto.\n${module.concreteImpact}\n\n" +
            "Regola d'oro: ${module.goldenRule}"
      }
    val chunks = buildSpeechChunks(rawText)
    if (chunks.isEmpty()) return

    activeSection = section
    startChunks(chunks, startFrom = 0)
  }

  fun cycleSpeed(includeFastPodcast: Boolean = false) {
    val next =
      if (includeFastPodcast) {
        when {
          speechRate < 0.95f -> 1.0f
          speechRate < 1.15f -> 1.25f
          speechRate < 1.38f -> 1.5f
          else -> 0.9f
        }
      } else {
        when {
          speechRate < 0.95f -> 1.0f
          speechRate < 1.15f -> 1.25f
          else -> 0.9f
        }
      }
    speechRate = next

    val player = mediaPlayer
    if (player != null && isPodcastPlaying) {
      applyPodcastSpeed(player, next)
    }
    if (activeSection != null && currentChunks.isNotEmpty()) {
      startChunks(currentChunks, startFrom = currentChunkIndex.coerceIn(0, currentChunks.lastIndex))
    }
  }

  fun cycleVoice() {
    if (italianVoices.size <= 1) return
    val nextIdx = (selectedVoiceIndex + 1) % italianVoices.size
    selectedVoiceIndex = nextIdx
    runCatching { tts.voice = italianVoices[nextIdx] }
    if (activeSection != null && currentChunks.isNotEmpty()) {
      startChunks(currentChunks, startFrom = currentChunkIndex.coerceIn(0, currentChunks.lastIndex))
    }
  }

  private fun startChunks(chunks: List<String>, startFrom: Int) {
    tts.stop()
    sessionId += 1
    currentChunks = chunks
    totalChunks = chunks.size
    currentChunkIndex = startFrom
    tts.setSpeechRate(speechRate)
    tts.setPitch(1.03f)

    chunks.forEachIndexed { idx, chunk ->
      if (idx >= startFrom) {
        val queueMode = if (idx == startFrom) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
        tts.speak(chunk, queueMode, null, "${utterancePrefix}_${sessionId}_$idx")
        if (idx < chunks.lastIndex) {
          tts.playSilentUtterance(240L, TextToSpeech.QUEUE_ADD, "silence_${sessionId}_$idx")
        }
      }
    }
  }

  private fun stopTtsOnly() {
    sessionId += 1
    tts.stop()
    activeSection = null
    currentChunkIndex = 0
    totalChunks = 0
    currentChunks = emptyList()
  }

  fun stop() {
    stopTtsOnly()
    releasePodcastPlayer()
  }

  fun release() {
    stop()
    tts.shutdown()
  }
}

internal fun formatAudioTime(millis: Int): String {
  val totalSeconds = (millis.coerceAtLeast(0)) / 1000
  val minutes = totalSeconds / 60
  val seconds = totalSeconds % 60
  return "%02d:%02d".format(minutes, seconds)
}

internal fun sanitizeTextForSpeech(raw: String): String =
  raw
    .replace("**", "")
    .replace("*", "")
    .replace("•", ", ")
    .replace("–", ", ")
    .replace("—", ", ")
    .replace("Y = C + I + G + NX", "Y uguale C più I più G più NX")
    .replace("NX = Export − Import", "NX uguale Export meno Import")
    .replace("log(V_t) = log(V_0) + t · log(1 + r)", "logaritmo di V con t uguale logaritmo di V con zero più t per logaritmo di uno più r")
    .replace("V_t = C · (1 + r · t)", "V con t uguale C per uno più r per t")
    .replace("V_t = C · (1 + r)^t", "V con t uguale C per uno più r elevato a t")
    .replace("r_reale = (1 + r) / (1 + π) − 1", "tasso reale uguale uno più r diviso uno più inflazione, meno uno")
    .replace("CAGR = (V_finale / V_iniziale)^(1 / anni) − 1", "CAGR uguale valore finale diviso valore iniziale, elevato a uno diviso anni, meno uno")
    .replace("log₁₀", "logaritmo in base 10")
    .replace(" × ", " per ")
    .replace(" · ", " per ")
    .replace("&", " e ")
    .trim()

internal fun buildSpeechChunks(raw: String): List<String> {
  val sanitized = sanitizeTextForSpeech(raw)
  val rawParagraphs = sanitized.split("\n\n").map { it.trim() }.filter { it.isNotEmpty() }
  val chunks = mutableListOf<String>()
  for (para in rawParagraphs) {
    if (para.length <= 450) {
      chunks.add(para.replace("\n", ". "))
    } else {
      val sentences = para.replace("\n", ". ").split(Regex("(?<=[.!?])\\s+"))
      var current = StringBuilder()
      for (sentence in sentences) {
        if (current.length + sentence.length > 420 && current.isNotEmpty()) {
          chunks.add(current.toString().trim())
          current = StringBuilder()
        }
        if (current.isNotEmpty()) current.append(' ')
        current.append(sentence)
      }
      if (current.isNotEmpty()) chunks.add(current.toString().trim())
    }
  }
  return chunks
}

@Composable
fun rememberLessonAudioController(): LessonAudioController {
  val context = LocalContext.current
  val controller = remember(context) { LessonAudioController(context) }
  DisposableEffect(controller) {
    onDispose { controller.release() }
  }
  return controller
}

@Composable
fun LessonAudioPlayerBar(
  controller: LessonAudioController,
  module: LessonModule,
  modifier: Modifier = Modifier,
) {
  if (module.podcastAudioResId != null) {
    PodcastPlayerCard(
      controller = controller,
      module = module,
      modifier = modifier,
    )
  } else {
    TtsFallbackPlayerCard(
      controller = controller,
      module = module,
      modifier = modifier,
    )
  }
}

@Composable
private fun PodcastPlayerCard(
  controller: LessonAudioController,
  module: LessonModule,
  modifier: Modifier = Modifier,
) {
  val woodland = LocalWoodlandColors.current
  val isLoadedForModule = controller.loadedPodcastModuleId == module.id
  val isPlaying = isLoadedForModule && controller.isPodcastPlaying
  val durationMs = if (isLoadedForModule) controller.podcastDurationMs else 0
  val positionMs = if (isLoadedForModule) controller.podcastPositionMs else 0

  var isScrubbing by remember(module.id) { mutableStateOf(false) }
  var scrubPositionMs by remember(module.id) { mutableFloatStateOf(0f) }

  val displayedPosMs = if (isScrubbing) scrubPositionMs.toInt() else positionMs
  val speedLabel =
    when {
      controller.speechRate < 0.95f -> "0.9x"
      controller.speechRate > 1.38f -> "1.5x"
      controller.speechRate > 1.15f -> "1.25x"
      else -> "1.0x"
    }

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = if (isPlaying) 1.5.dp else 1.dp,
        color = if (isPlaying) ForestGreen else woodland.cardBorder,
      ),
    modifier = modifier.fillMaxWidth().testTag("lesson_podcast_bar"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = if (isPlaying) Icons.Filled.GraphicEq else Icons.Filled.Headphones,
            contentDescription = "Episodio podcast",
            tint = ForestGreen,
            modifier = Modifier.size(20.dp),
          )
          Column {
            Text(
              text = "PODCAST DEL MODULO ${"%02d".format(module.number)}",
              style = MaterialTheme.typography.labelSmall,
              color = ForestGreen,
            )
            Text(
              text =
                when {
                  controller.podcastError -> "Impossibile riprodurre la traccia audio"
                  isPlaying -> "In riproduzione · ${module.shortTitle}"
                  else -> "Episodio audio offline pronto"
                },
              style = MaterialTheme.typography.bodySmall,
              color = InkMuted,
            )
          }
        }

        OutlinedButton(
          onClick = { controller.cycleSpeed(includeFastPodcast = true) },
          shape = RoundedCornerShape(999.dp),
          border = BorderStroke(1.dp, woodland.cardBorder),
          modifier = Modifier.height(48.dp).testTag("podcast_speed_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Speed,
            contentDescription = "Velocità riproduzione",
            tint = BarkBrown,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = speedLabel,
            style = MonoMetricMedium,
            color = BarkBrown,
          )
        }
      }

      if (durationMs > 0) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Slider(
            value = displayedPosMs.toFloat().coerceIn(0f, durationMs.toFloat()),
            onValueChange = { next ->
              isScrubbing = true
              scrubPositionMs = next
            },
            onValueChangeFinished = {
              controller.seekPodcastTo(scrubPositionMs.toInt())
              isScrubbing = false
            },
            valueRange = 0f..durationMs.toFloat(),
            colors =
              SliderDefaults.colors(
                thumbColor = ForestGreen,
                activeTrackColor = ForestGreen,
                inactiveTrackColor = ParchmentTonal,
              ),
            modifier = Modifier.fillMaxWidth().testTag("podcast_timeline_slider"),
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = formatAudioTime(displayedPosMs),
              style = MonoMetricMedium,
              color = InkMuted,
            )
            Text(
              text = formatAudioTime(durationMs),
              style = MonoMetricMedium,
              color = InkMuted,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedButton(
          onClick = { controller.seekPodcastBy(-15_000) },
          enabled = isLoadedForModule && durationMs > 0,
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, woodland.cardBorder),
          contentPadding = PaddingValues(horizontal = 10.dp),
          modifier = Modifier.weight(0.9f).height(48.dp).testTag("podcast_rewind_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.FastRewind,
            contentDescription = "Indietro 15 secondi",
            tint = BarkBrown,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text("-15s", style = MonoMetricMedium, color = BarkBrown)
        }

        Button(
          onClick = { controller.togglePodcast(module) },
          shape = RoundedCornerShape(14.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = ForestGreen,
              contentColor = Color.White,
            ),
          modifier = Modifier.weight(1.4f).height(48.dp).testTag("podcast_play_pause_button"),
        ) {
          Icon(
            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
            contentDescription = if (isPlaying) "Pausa" else "Riproduci podcast",
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (isPlaying) "Pausa" else "Ascolta",
            style = MaterialTheme.typography.labelLarge,
          )
        }

        OutlinedButton(
          onClick = { controller.seekPodcastBy(15_000) },
          enabled = isLoadedForModule && durationMs > 0,
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, woodland.cardBorder),
          contentPadding = PaddingValues(horizontal = 10.dp),
          modifier = Modifier.weight(0.9f).height(48.dp).testTag("podcast_forward_button"),
        ) {
          Text("+15s", style = MonoMetricMedium, color = BarkBrown)
          Spacer(modifier = Modifier.width(4.dp))
          Icon(
            imageVector = Icons.Filled.FastForward,
            contentDescription = "Avanti 15 secondi",
            tint = BarkBrown,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun TtsFallbackPlayerCard(
  controller: LessonAudioController,
  module: LessonModule,
  modifier: Modifier = Modifier,
) {
  val woodland = LocalWoodlandColors.current
  val isPlayingPart1 = controller.activeSection == AudioSection.PART_1_STORY
  val isPlayingPart2 = controller.activeSection == AudioSection.PART_2_REAL
  val speedLabel =
    when {
      controller.speechRate < 0.95f -> "0.9x"
      controller.speechRate > 1.15f -> "1.25x"
      else -> "1.0x"
    }

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = if (controller.activeSection != null) 1.5.dp else 1.dp,
        color = if (controller.activeSection != null) ForestGreen else woodland.cardBorder,
      ),
    modifier = modifier.fillMaxWidth().testTag("lesson_audio_bar"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = if (controller.activeSection != null) Icons.Filled.GraphicEq else Icons.Filled.VolumeUp,
            contentDescription = "Ascolta la lezione",
            tint = ForestGreen,
            modifier = Modifier.size(20.dp),
          )
          Column {
            Text(
              text = "ASCOLTA LA LEZIONE",
              style = MaterialTheme.typography.labelSmall,
              color = ForestGreen,
            )
            Text(
              text =
                when {
                  controller.isUnavailable -> "Voce italiana non disponibile su questo dispositivo"
                  !controller.isReady -> "Preparazione voce in corso..."
                  controller.activeSection == AudioSection.PART_1_STORY -> "In ascolto: Parte 1 · Storia"
                  controller.activeSection == AudioSection.PART_2_REAL -> "In ascolto: Parte 2 · Economia reale"
                  else -> "Ascolto offline (voce di sistema)"
                },
              style = MaterialTheme.typography.bodySmall,
              color = InkMuted,
            )
          }
        }

        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (controller.availableVoicesCount > 1) {
            OutlinedButton(
              onClick = { controller.cycleVoice() },
              shape = RoundedCornerShape(999.dp),
              border = BorderStroke(1.dp, woodland.cardBorder),
              modifier = Modifier.height(48.dp).testTag("audio_voice_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.RecordVoiceOver,
                contentDescription = "Cambia voce",
                tint = BarkBrown,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "V${controller.selectedVoiceIndex + 1}",
                style = MonoMetricMedium,
                color = BarkBrown,
              )
            }
          }

          OutlinedButton(
            onClick = { controller.cycleSpeed(includeFastPodcast = false) },
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, woodland.cardBorder),
            modifier = Modifier.height(48.dp).testTag("audio_speed_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Speed,
              contentDescription = "Velocità voce",
              tint = BarkBrown,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = speedLabel,
              style = MonoMetricMedium,
              color = BarkBrown,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilledTonalButton(
          onClick = { controller.toggleSection(AudioSection.PART_1_STORY, module) },
          enabled = controller.isReady,
          shape = RoundedCornerShape(14.dp),
          colors =
            ButtonDefaults.filledTonalButtonColors(
              containerColor = if (isPlayingPart1) ForestGreen else woodland.metaphorBackground,
              contentColor = if (isPlayingPart1) Color.White else BarkBrown,
            ),
          modifier = Modifier.weight(1f).height(48.dp).testTag("audio_play_part1"),
        ) {
          Icon(
            imageVector = if (isPlayingPart1) Icons.Filled.Stop else Icons.Filled.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = if (isPlayingPart1) "Ferma Storia" else "Storia (P.1)",
            style = MaterialTheme.typography.labelLarge,
          )
        }

        FilledTonalButton(
          onClick = { controller.toggleSection(AudioSection.PART_2_REAL, module) },
          enabled = controller.isReady,
          shape = RoundedCornerShape(14.dp),
          colors =
            ButtonDefaults.filledTonalButtonColors(
              containerColor = if (isPlayingPart2) ForestGreen else ParchmentTonal,
              contentColor = if (isPlayingPart2) Color.White else BarkBrown,
            ),
          modifier = Modifier.weight(1f).height(48.dp).testTag("audio_play_part2"),
        ) {
          Icon(
            imageVector = if (isPlayingPart2) Icons.Filled.Stop else Icons.Filled.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = if (isPlayingPart2) "Ferma Reale" else "Reale (P.2)",
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }

      AnimatedVisibility(visible = controller.activeSection != null && controller.totalChunks > 0) {
        val progress =
          ((controller.currentChunkIndex + 1).toFloat() / controller.totalChunks.coerceAtLeast(1)).coerceIn(0f, 1f)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
            color = ForestGreen,
            trackColor = ParchmentTonal,
          )
          Text(
            text = "Passaggio ${controller.currentChunkIndex + 1} di ${controller.totalChunks}",
            style = MaterialTheme.typography.labelSmall,
            color = InkMuted,
          )
        }
      }
    }
  }
}
