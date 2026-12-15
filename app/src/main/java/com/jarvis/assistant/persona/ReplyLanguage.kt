package com.jarvis.assistant.persona

import java.util.Locale

/**
 * The language Jarvis answers in. In French mode it listens and answers in French. Otherwise answers are always English: in Hindi mode only the
 * listening changes (Google's Hindi recognizer), never the reply. Models are told so explicitly, because a request,
 * a remembered note or the screen (Hindi video titles, say) containing Hindi otherwise makes them switch.
 */
object ReplyLanguage {

    /** One line for the model, given with every request. [speechLanguage] is "en", "hi" or "fr" (see Settings). */
    fun instruction(speechLanguage: String): String =
        if (speechLanguage == "fr") {
            "The user speaks French. Always answer in natural, short spoken French, even when the screen or earlier messages are in another language."
        } else if (speechLanguage == "hi") {
            "The user may speak Hindi or Hinglish. Understand it, but always answer in English, in Latin letters, " +
                "because your voice speaks English only."
        } else {
            "Always answer in English, even when the request, the screen or earlier messages contain Hindi or another language."
        }

    /**
     * The language Google's recognizer listens for. English is asked for by name: left unset, the recognizer uses the
     * phone's language, so a phone set to Hindi heard English commands as Hindi.
     */
    fun recognizerTag(speechLanguage: String, phone: Locale = Locale.getDefault()): String = when {
        speechLanguage == "hi" -> "hi-IN"
        speechLanguage == "fr" -> if (phone.language == "fr" && phone.country.isNotEmpty()) "fr-${phone.country}" else "fr-FR"
        else -> englishTag(phone)
    }

    /** The language Android's own voice reads replies in. */
    fun voiceTag(speechLanguage: String, phone: Locale = Locale.getDefault()): String =
        if (speechLanguage == "fr") recognizerTag("fr", phone) else englishTag(phone)

    /** English for the phone's region where that is a common variant (India, UK...), otherwise US English. */
    fun englishTag(phone: Locale = Locale.getDefault()): String = when {
        phone.language == "en" && phone.country.isNotEmpty() -> "en-${phone.country}"
        phone.country == "IN" -> "en-IN"
        else -> "en-US"
    }
}
