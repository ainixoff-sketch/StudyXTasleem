package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.QuizQuestion
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

sealed interface AiExplainState {
    data object Idle : AiExplainState
    data object Loading : AiExplainState
    data class Streaming(val text: String) : AiExplainState
    data class Success(val text: String) : AiExplainState
    data class Error(val message: String) : AiExplainState
}

sealed interface AiQuizState {
    data object Idle : AiQuizState
    data object Loading : AiQuizState
    data class Success(val topic: String, val questions: List<QuizQuestion>) : AiQuizState
    data class Error(val message: String) : AiQuizState
}

class AiTutorViewModel : ViewModel() {

    private val tutorModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            systemInstruction = content {
                text(
                    "You are Tasleem AI Tutor, a clear, encouraging STEM & multi-class study mentor. " +
                        "Give structured, step-by-step explanations with key formulas and a quick exam tip. " +
                        "Keep explanations concise, accurate, and tailored to the student's selected class level."
                )
            }
        )
    }

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "prompt" to Schema.string(description = "Clear multiple-choice study question"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Exactly 4 concise answer options"
                        ),
                        "correctIndex" to Schema.integer(description = "0-based index (0..3) of the correct option"),
                        "explanation" to Schema.string(description = "Short explanation of why the answer is correct")
                    )
                ),
                description = "List of 3 practice multiple-choice questions"
            )
        )
    )

    private val quizModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = quizSchema
            }
        )
    }

    private val _explainState = MutableStateFlow<AiExplainState>(AiExplainState.Idle)
    val explainState: StateFlow<AiExplainState> = _explainState.asStateFlow()

    private val _quizState = MutableStateFlow<AiQuizState>(AiQuizState.Idle)
    val quizState: StateFlow<AiQuizState> = _quizState.asStateFlow()

    fun askTutor(classLevel: String, subject: String, question: String) {
        val cleanQuestion = question.trim()
        if (cleanQuestion.isEmpty()) {
            _explainState.value = AiExplainState.Error("Please enter a study question or topic.")
            return
        }

        viewModelScope.launch {
            _explainState.value = AiExplainState.Loading
            val accumulated = StringBuilder()
            val prompt = "Class Level: $classLevel\nSubject: $subject\nStudent Question: $cleanQuestion"
            try {
                withTimeout(TIMEOUT_MS) {
                    tutorModel.generateContentStream(prompt).collect { chunk ->
                        val part = chunk.text.orEmpty()
                        if (part.isNotEmpty()) {
                            accumulated.append(part)
                            _explainState.value = AiExplainState.Streaming(accumulated.toString())
                        }
                    }
                }
                if (accumulated.isNotBlank()) {
                    _explainState.value = AiExplainState.Success(accumulated.toString())
                } else {
                    _explainState.value = AiExplainState.Error("Gemini returned an empty response. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Tutor stream timed out", e)
                _explainState.value = AiExplainState.Error("Request timed out after 60 seconds. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI tutor generation failed", e)
                _explainState.value = AiExplainState.Error(
                    e.localizedMessage ?: "Failed to reach Gemini AI. Check connection and try again."
                )
            }
        }
    }

    fun generatePracticeQuiz(classLevel: String, subject: String, topic: String) {
        val cleanTopic = topic.trim()
        if (cleanTopic.isEmpty()) {
            _quizState.value = AiQuizState.Error("Please enter a topic for quiz generation.")
            return
        }

        viewModelScope.launch {
            _quizState.value = AiQuizState.Loading
            val prompt = "Generate exactly 3 multiple-choice questions with 4 options each for " +
                "$classLevel $subject on the topic: $cleanTopic."
            try {
                val response = withTimeout(TIMEOUT_MS) {
                    quizModel.generateContent(prompt)
                }
                val jsonText = response.text ?: throw IllegalStateException("Model returned empty JSON.")
                val root = JSONObject(jsonText)
                val qArray = root.getJSONArray("questions")
                val parsed = buildList {
                    for (i in 0 until qArray.length()) {
                        val item = qArray.getJSONObject(i)
                        val optsJson = item.getJSONArray("options")
                        val options = (0 until optsJson.length()).map { optsJson.getString(it) }
                        if (options.isNotEmpty()) {
                            val rawIdx = item.optInt("correctIndex", 0)
                            add(
                                QuizQuestion(
                                    prompt = item.getString("prompt"),
                                    options = options,
                                    correctIndex = rawIdx.coerceIn(0, options.lastIndex),
                                    explanation = item.optString("explanation", "")
                                )
                            )
                        }
                    }
                }
                if (parsed.isEmpty()) {
                    _quizState.value = AiQuizState.Error("No quiz questions were generated. Try another topic.")
                } else {
                    _quizState.value = AiQuizState.Success(cleanTopic, parsed)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Quiz generation timed out", e)
                _quizState.value = AiQuizState.Error("Quiz generation timed out after 60 seconds.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI quiz generation failed", e)
                _quizState.value = AiQuizState.Error(
                    e.localizedMessage ?: "Failed to generate quiz."
                )
            }
        }
    }

    private companion object {
        const val TAG = "AiTutorViewModel"
        const val MODEL_NAME = "gemini-3.8-flash"
        const val TIMEOUT_MS = 60_000L
    }
}
