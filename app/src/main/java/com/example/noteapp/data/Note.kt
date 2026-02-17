package com.example.noteapp.data

data class Note(
    val id: Long = 0,
    val title: String,
    val content: String,
    val emotion: Int, // 0=neutral, 1=happy, 2=sad, 3=angry, 4=anxious
    val timestamp: Long = System.currentTimeMillis()
) {
    companion object {
        const val EMOTION_NEUTRAL = 0
        const val EMOTION_HAPPY = 1
        const val EMOTION_SAD = 2
        const val EMOTION_ANGRY = 3
        const val EMOTION_ANXIOUS = 4

        fun getEmotionEmoji(emotion: Int): String {
            return when (emotion) {
                EMOTION_HAPPY -> "😊"
                EMOTION_SAD -> "😢"
                EMOTION_ANGRY -> "😠"
                EMOTION_ANXIOUS -> "😰"
                else -> "😐"
            }
        }
    }
}
