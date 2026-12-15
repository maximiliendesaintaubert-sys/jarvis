package com.jarvis.assistant.agent

import com.jarvis.assistant.french.FrenchText

/** Known navigation labels and explicit spoken affirmations for app-generated confirmation prompts. */
object SensitiveActions {
    const val MANUAL = "Please review and complete that action on your phone."
    private val navigationLabels = setOf("search", "back", "home", "menu", "close", "next page", "previous page",
        "खोजें", "वापस", "मेन्यू", "rechercher", "recherche", "retour", "accueil", "fermer")

    fun canNavigate(label: String, editable: Boolean): Boolean =
        (editable && !needsConfirmation(label)) || label.trim().lowercase() in navigationLabels

    /** SEND needs a yes when "Ask before calls and messages" is on. CRITICAL always needs "I confirm", whatever the settings. */
    enum class Risk { NONE, SEND, CRITICAL }

    // Labels are compared without accents or capitals, and only from their first word: "Supprimer" but not "Messages supprimés".
    private const val END = """(?=$|[^\p{L}])"""
    private val SEND = Regex(
        """^(?:send|call|dial|post|tweet|publish|share|reply|submit|""" +
            """envoyer|appeler|rappeler|composer|appel (?:video|vocal|audio)|publier|poster|repondre|partager|tweeter|soumettre|transmettre)$END""",
    )
    private val CRITICAL = Regex(
        """^(?:pay|buy|purchase|order now|place order|checkout|confirm (?:payment|purchase|order)|transfer|delete|erase|""" +
            """clear (?:data|all|storage)|uninstall|factory reset|reset|force stop|install|allow|sign out|log out|disable|""" +
            """payer|acheter|commander|passer (?:la |ma )?commande|valider (?:la |ma |le |l )?(?:commande|paiement|achat|virement)|""" +
            """confirmer (?:la |ma |le |l )?(?:commande|paiement|achat|virement)|virement|effectuer (?:le |un )?(?:virement|paiement)|""" +
            """transferer|supprimer|effacer|vider|desinstaller|reinitialiser|reinitialisation|formater|retablir|forcer l arret|""" +
            """installer|autoriser|se deconnecter|deconnexion|desactiver)$END""",
    )

    fun risk(label: String): Risk {
        val l = FrenchText.normalize(label)
        return when {
            CRITICAL.containsMatchIn(l) -> Risk.CRITICAL
            SEND.containsMatchIn(l) -> Risk.SEND
            else -> Risk.NONE
        }
    }

    private val affirmative = setOf("yes", "yeah", "yep", "yup", "sure", "ok", "okay", "confirm", "confirmed",
        "go ahead", "yes go ahead", "yeah go ahead", "do it", "send it", "ok send it", "haan", "han", "ha",
        "theek hai", "thik hai", "kar do", "bhej do", "हाँ", "हां", "ठीक है", "कर दो", "भेज दो", "हां कर दो")
    private val affirmativeFr = setOf("oui", "ouais", "oui oui", "oui vas y", "vas y", "ok vas y", "d accord", "oui d accord", "oui ok",
        "je confirme", "oui je confirme", "confirme", "confirmer", "oui confirme", "oui envoie", "envoie", "envoie le", "oui envoie le",
        "oui c est bon", "c est bon", "oui s il te plait", "oui merci", "bien sur", "oui bien sur", "appelle", "oui appelle", "oui ouvre")
    private val explicit = setOf("je confirme", "oui je confirme", "confirme", "confirmer", "oui confirme", "oui confirmer", "ok je confirme",
        "confirm", "confirmed", "i confirm", "yes confirm", "yes confirmed", "yes i confirm")

    /** True for a search box (by its id, hint or label), where Enter only searches. */
    fun isSearchField(node: android.view.accessibility.AccessibilityNodeInfo): Boolean {
        val hint = if (android.os.Build.VERSION.SDK_INT >= 26) node.hintText?.toString().orEmpty() else ""
        val words = listOf(node.viewIdResourceName.orEmpty(), hint, node.contentDescription?.toString().orEmpty())
        return words.any { looksLikeSearch(it) }
    }

    /** "search_edit_text", "Search YouTube", "खोजें": the field searches. */
    fun looksLikeSearch(text: String): Boolean = SEARCH.containsMatchIn(text)
    private val SEARCH = Regex("""search|query|find|खोज|recherch|cherche""", RegexOption.IGNORE_CASE)

    /** True if tapping a control with this label sends, places or deletes something. */
    fun needsConfirmation(label: String): Boolean = risk(label) != Risk.NONE

    /** True only for a clear yes. Anything unclear, or containing a no, counts as "not confirmed". */
    fun isYes(answer: String?): Boolean {
        val plain = answer?.trim()?.trimEnd('.', '!', '?')?.lowercase()?.replace(Regex("\\s+"), " ") ?: return false
        return plain in affirmative || FrenchText.normalize(answer) in affirmativeFr
    }

    /** True only for "I confirm" / "oui, je confirme". A plain yes is not enough for a [Risk.CRITICAL] action. */
    fun isExplicitYes(answer: String?): Boolean = answer != null && FrenchText.normalize(answer) in explicit

    /** The question asked by the app itself, never worded by the model, before a [Risk.CRITICAL] tap. */
    fun criticalQuestion(label: String, appName: String?, speechLanguage: String): String {
        val what = label.trim().take(60)
        return if (speechLanguage == "fr") "Action sensible : je vais appuyer sur « $what »${appName?.let { " dans $it" }.orEmpty()}. Dis « oui, je confirme » pour continuer."
        else "Sensitive action: I'm about to tap \"$what\"${appName?.let { " in $it" }.orEmpty()}. Say \"yes, I confirm\" to continue."
    }
}
