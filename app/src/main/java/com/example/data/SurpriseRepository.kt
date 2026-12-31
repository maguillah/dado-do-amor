package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

private val Context.dadoAmorDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "dado_do_amor_local"
)

class SurpriseRepository(private val context: Context) {

    private object Keys {
        // Config
        val WIFE_NAME = stringPreferencesKey("cfg_wife_name")
        val COUPLE_PHOTO_PATH = stringPreferencesKey("cfg_couple_photo_path")
        val FINAL_DECLARATION = stringPreferencesKey("cfg_final_declaration")
        val S1_QUESTION = stringPreferencesKey("cfg_s1_question")
        val S1_CORRECT = stringPreferencesKey("cfg_s1_correct")
        val S1_WRONG1 = stringPreferencesKey("cfg_s1_wrong1")
        val S1_WRONG2 = stringPreferencesKey("cfg_s1_wrong2")
        val S1_WRONG3 = stringPreferencesKey("cfg_s1_wrong3")
        val S1_HINT = stringPreferencesKey("cfg_s1_hint")
        val S1_SUCCESS = stringPreferencesKey("cfg_s1_success")
        val S2_PROMPT = stringPreferencesKey("cfg_s2_prompt")
        val S2_HINT = stringPreferencesKey("cfg_s2_hint")
        val S2_SUCCESS = stringPreferencesKey("cfg_s2_success")
        val S2_NEXT_CLUE = stringPreferencesKey("cfg_s2_next_clue")
        val S3_PROMPT = stringPreferencesKey("cfg_s3_prompt")
        val S3_CORRECT = stringPreferencesKey("cfg_s3_correct")
        val S3_FUNNY1 = stringPreferencesKey("cfg_s3_funny1")
        val S3_FUNNY2 = stringPreferencesKey("cfg_s3_funny2")
        val S3_FUNNY3 = stringPreferencesKey("cfg_s3_funny3")
        val S3_HINT = stringPreferencesKey("cfg_s3_hint")
        val S3_SUCCESS = stringPreferencesKey("cfg_s3_success")
        val S4_INSTRUCTION = stringPreferencesKey("cfg_s4_instruction")
        val S4_SUBTITLE = stringPreferencesKey("cfg_s4_subtitle")
        val S4_SUCCESS = stringPreferencesKey("cfg_s4_success")
        val S5_RIDDLE = stringPreferencesKey("cfg_s5_riddle")
        val S5_ANSWER = stringPreferencesKey("cfg_s5_answer")
        val S5_HINT = stringPreferencesKey("cfg_s5_hint")
        val S5_SUCCESS = stringPreferencesKey("cfg_s5_success")
        val S6_PROMPT = stringPreferencesKey("cfg_s6_prompt")

        // Progress
        val STAGE = stringPreferencesKey("prog_stage")
        val CURRENT_SIDE = intPreferencesKey("prog_current_side")
        val LIT_SIDES = stringSetPreferencesKey("prog_lit_sides")
        val HAS_READ_CURRENT = booleanPreferencesKey("prog_has_read_current")
        val HAS_EVER_COMPLETED = booleanPreferencesKey("prog_has_ever_completed")
        val MUSIC_ENABLED = booleanPreferencesKey("prog_music_enabled")
    }

    private val defaults = SurpriseConfig()

    val configFlow: Flow<SurpriseConfig> = context.dadoAmorDataStore.data.map { p ->
        val rawPath = p[Keys.COUPLE_PHOTO_PATH]
        val validPath = rawPath?.takeIf { it.isNotBlank() && File(it).exists() }
        SurpriseConfig(
            wifeName = p[Keys.WIFE_NAME] ?: defaults.wifeName,
            couplePhotoPath = validPath,
            finalDeclaration = p[Keys.FINAL_DECLARATION] ?: defaults.finalDeclaration,
            side1Question = p[Keys.S1_QUESTION] ?: defaults.side1Question,
            side1CorrectDate = p[Keys.S1_CORRECT] ?: defaults.side1CorrectDate,
            side1WrongDate1 = p[Keys.S1_WRONG1] ?: defaults.side1WrongDate1,
            side1WrongDate2 = p[Keys.S1_WRONG2] ?: defaults.side1WrongDate2,
            side1WrongDate3 = p[Keys.S1_WRONG3] ?: defaults.side1WrongDate3,
            side1Hint = p[Keys.S1_HINT] ?: defaults.side1Hint,
            side1SuccessMessage = p[Keys.S1_SUCCESS] ?: defaults.side1SuccessMessage,
            side2Prompt = p[Keys.S2_PROMPT] ?: defaults.side2Prompt,
            side2Hint = p[Keys.S2_HINT] ?: defaults.side2Hint,
            side2SuccessMessage = p[Keys.S2_SUCCESS] ?: defaults.side2SuccessMessage,
            side2NextClue = p[Keys.S2_NEXT_CLUE] ?: defaults.side2NextClue,
            side3Prompt = p[Keys.S3_PROMPT] ?: defaults.side3Prompt,
            side3CorrectAnswer = p[Keys.S3_CORRECT] ?: defaults.side3CorrectAnswer,
            side3FunnyOption1 = p[Keys.S3_FUNNY1] ?: defaults.side3FunnyOption1,
            side3FunnyOption2 = p[Keys.S3_FUNNY2] ?: defaults.side3FunnyOption2,
            side3FunnyOption3 = p[Keys.S3_FUNNY3] ?: defaults.side3FunnyOption3,
            side3Hint = p[Keys.S3_HINT] ?: defaults.side3Hint,
            side3SuccessMessage = p[Keys.S3_SUCCESS] ?: defaults.side3SuccessMessage,
            side4Instruction = p[Keys.S4_INSTRUCTION] ?: defaults.side4Instruction,
            side4Subtitle = p[Keys.S4_SUBTITLE] ?: defaults.side4Subtitle,
            side4SuccessMessage = p[Keys.S4_SUCCESS] ?: defaults.side4SuccessMessage,
            side5Riddle = p[Keys.S5_RIDDLE] ?: defaults.side5Riddle,
            side5Answer = p[Keys.S5_ANSWER] ?: defaults.side5Answer,
            side5Hint = p[Keys.S5_HINT] ?: defaults.side5Hint,
            side5SuccessMessage = p[Keys.S5_SUCCESS] ?: defaults.side5SuccessMessage,
            side6Prompt = p[Keys.S6_PROMPT] ?: defaults.side6Prompt
        )
    }

    val progressFlow: Flow<GameProgress> = context.dadoAmorDataStore.data.map { p ->
        val rawStage = p[Keys.STAGE]
        val parsedStage = runCatching {
            if (rawStage != null) GameStage.valueOf(rawStage) else GameStage.WELCOME
        }.getOrDefault(GameStage.WELCOME)
        // Se fechou bem no meio da rolagem ou explosão, retoma de forma limpa e coerente
        val resumedStage = when (parsedStage) {
            GameStage.ROLLING_TO_SIDE -> GameStage.READING_SIDE
            GameStage.EXPLODING_FINAL -> GameStage.COMPLETED_REVEAL
            else -> parsedStage
        }
        val lit = (p[Keys.LIT_SIDES] ?: emptySet())
            .mapNotNull { it.toIntOrNull() }
            .filter { it in 1..6 }
            .toSet()

        GameProgress(
            stage = resumedStage,
            currentSide = (p[Keys.CURRENT_SIDE] ?: 1).coerceIn(1, 6),
            litSides = lit,
            hasReadCurrentSide = p[Keys.HAS_READ_CURRENT] ?: false,
            hasEverCompleted = p[Keys.HAS_EVER_COMPLETED] ?: false,
            musicEnabled = p[Keys.MUSIC_ENABLED] ?: true
        )
    }

    suspend fun saveConfig(config: SurpriseConfig) {
        context.dadoAmorDataStore.edit { p ->
            p[Keys.WIFE_NAME] = config.wifeName
            if (config.couplePhotoPath.isNullOrBlank()) {
                p.remove(Keys.COUPLE_PHOTO_PATH)
            } else {
                p[Keys.COUPLE_PHOTO_PATH] = config.couplePhotoPath
            }
            p[Keys.FINAL_DECLARATION] = config.finalDeclaration
            p[Keys.S1_QUESTION] = config.side1Question
            p[Keys.S1_CORRECT] = config.side1CorrectDate
            p[Keys.S1_WRONG1] = config.side1WrongDate1
            p[Keys.S1_WRONG2] = config.side1WrongDate2
            p[Keys.S1_WRONG3] = config.side1WrongDate3
            p[Keys.S1_HINT] = config.side1Hint
            p[Keys.S1_SUCCESS] = config.side1SuccessMessage
            p[Keys.S2_PROMPT] = config.side2Prompt
            p[Keys.S2_HINT] = config.side2Hint
            p[Keys.S2_SUCCESS] = config.side2SuccessMessage
            p[Keys.S2_NEXT_CLUE] = config.side2NextClue
            p[Keys.S3_PROMPT] = config.side3Prompt
            p[Keys.S3_CORRECT] = config.side3CorrectAnswer
            p[Keys.S3_FUNNY1] = config.side3FunnyOption1
            p[Keys.S3_FUNNY2] = config.side3FunnyOption2
            p[Keys.S3_FUNNY3] = config.side3FunnyOption3
            p[Keys.S3_HINT] = config.side3Hint
            p[Keys.S3_SUCCESS] = config.side3SuccessMessage
            p[Keys.S4_INSTRUCTION] = config.side4Instruction
            p[Keys.S4_SUBTITLE] = config.side4Subtitle
            p[Keys.S4_SUCCESS] = config.side4SuccessMessage
            p[Keys.S5_RIDDLE] = config.side5Riddle
            p[Keys.S5_ANSWER] = config.side5Answer
            p[Keys.S5_HINT] = config.side5Hint
            p[Keys.S5_SUCCESS] = config.side5SuccessMessage
            p[Keys.S6_PROMPT] = config.side6Prompt
        }
    }

    suspend fun saveProgress(progress: GameProgress) {
        context.dadoAmorDataStore.edit { p ->
            p[Keys.STAGE] = progress.stage.name
            p[Keys.CURRENT_SIDE] = progress.currentSide.coerceIn(1, 6)
            p[Keys.LIT_SIDES] = progress.litSides.map { it.toString() }.toSet()
            p[Keys.HAS_READ_CURRENT] = progress.hasReadCurrentSide
            p[Keys.HAS_EVER_COMPLETED] = progress.hasEverCompleted
            p[Keys.MUSIC_ENABLED] = progress.musicEnabled
        }
    }

    suspend fun resetProgressOnly(keepMusic: Boolean, keepEverCompleted: Boolean = false) {
        context.dadoAmorDataStore.edit { p ->
            p[Keys.STAGE] = GameStage.WELCOME.name
            p[Keys.CURRENT_SIDE] = 1
            p[Keys.LIT_SIDES] = emptySet()
            p[Keys.HAS_READ_CURRENT] = false
            p[Keys.HAS_EVER_COMPLETED] = keepEverCompleted
            p[Keys.MUSIC_ENABLED] = keepMusic
        }
    }

    suspend fun wipeEverything() {
        withContext(Dispatchers.IO) {
            deleteSavedPhotoFile()
        }
        context.dadoAmorDataStore.edit { p ->
            p.clear()
        }
    }

    /**
     * Copia a foto escolhida pelo Photo Picker (sem precisar de permissão de armazenamento)
     * para o armazenamento interno do próprio aplicativo, corrigindo orientação EXIF e
     * redimensionando para manter carregamento rápido e leve.
     */
    suspend fun saveCouplePhotoFromUri(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, boundsOpts) }

            val maxDim = 1440
            var inSample = 1
            while (boundsOpts.outWidth / inSample > maxDim || boundsOpts.outHeight / inSample > maxDim) {
                inSample *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = inSample }
            val decoded = resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: return@withContext null

            val rotation = resolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f

            val finalBitmap = if (rotation != 0f) {
                val matrix = Matrix().apply { postRotate(rotation) }
                val rotated = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
                if (rotated != decoded) decoded.recycle()
                rotated
            } else {
                decoded
            }

            val targetDir = File(context.filesDir, "couple_media").apply { mkdirs() }
            // Usa timestamp para garantir atualização imediata no Coil
            targetDir.listFiles()?.forEach { it.delete() }
            val outFile = File(targetDir, "couple_${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { fos ->
                finalBitmap.compress(Bitmap.CompressFormat.JPEG, 88, fos)
            }
            if (!finalBitmap.isRecycled) finalBitmap.recycle()
            outFile.absolutePath
        }.getOrNull()
    }

    fun deleteSavedPhotoFile() {
        val targetDir = File(context.filesDir, "couple_media")
        if (targetDir.exists()) {
            targetDir.listFiles()?.forEach { it.delete() }
        }
    }
}
