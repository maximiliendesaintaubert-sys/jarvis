package com.jarvis.assistant.french

/**
 * Says Jarvis's own fixed sentences in French. Answers from a model are already in French and pass through unchanged, and so
 * does any sentence missing from this list (it is then heard in English rather than not at all).
 */
object FrenchSpeech {
    private val EXACT = mapOf(
        "Yes?" to "Oui ?", "Okay" to "D'accord", "Cancelled." to "C'est annulé.", "Cancelled" to "Annulé",
        "Sorry, I didn't catch that." to "Désolé, je n'ai pas compris.", "Didn't catch that" to "Je n'ai pas compris",
        "Please unlock your phone to continue." to "Déverrouille ton téléphone pour continuer.",
        "Unlock to view Jarvis" to "Déverrouille pour voir Jarvis",
        "Listening…" to "J'écoute…", "One moment." to "Un instant.", "Let me check." to "Je regarde.",
        "Working on it." to "Je m'en occupe.", "Give me a second." to "Une seconde.",
        "Task stopped." to "Tâche arrêtée.", "Okay, I stopped." to "D'accord, j'arrête.", "Done." to "C'est fait.",
        "Something went wrong." to "Il y a eu un problème.", "Sorry, that didn't work." to "Désolé, ça n'a pas marché.",
        "Android didn't allow that." to "Android ne l'a pas autorisé.",
        "There's nothing running." to "Rien n'est en cours.", "Nothing to cancel" to "Rien à annuler", "Nothing is running." to "Rien n'est en cours.",
        "Nothing is running right now." to "Rien n'est en cours.", "That was already finished." to "C'était déjà terminé.",
        "I stopped the rest, but part of it was already done and I can't undo that." to "J'ai arrêté la suite, mais une partie était déjà faite et je ne peux pas l'annuler.",
        "Part of the earlier task was already done, and I can't undo that." to "Une partie de la tâche précédente était déjà faite, et je ne peux pas l'annuler.",
        "Okay, I'll keep working on it in the background." to "D'accord, je continue en arrière-plan.",
        "That task is using the screen, so it can't run in the background. Say cancel to stop it." to "Cette tâche utilise l'écran, elle ne peut pas passer en arrière-plan. Dis « annule » pour l'arrêter.",
        "I'm still finishing the previous task. Please try again in a moment." to "Je termine la tâche précédente. Réessaie dans un instant.",
        "I ran out of steps before finishing. The task may be partly done." to "Je n'ai pas pu aller au bout. La tâche est peut-être faite en partie.",
        "I couldn't finish that." to "Je n'ai pas pu terminer.",
        "No AI model is set up yet." to "Aucun modèle d'IA n'est configuré.",
        "No AI model is set up yet. Add one on the Models page in the Jarvis app." to "Aucun modèle d'IA n'est configuré. Ajoute-en un dans la page Modèles de Jarvis.",
        "I can't control the phone yet. Please turn on phone control in the Jarvis app." to "Je ne peux pas encore contrôler le téléphone. Active le contrôle du téléphone dans l'appli Jarvis.",
        "Please turn on phone control in the Jarvis app first." to "Active d'abord le contrôle du téléphone dans l'appli Jarvis.",
        "Please review and complete that action on your phone." to "Vérifie et termine cette action toi-même sur le téléphone.",
        "Offline mode is active." to "Le mode hors ligne est actif.",
        "Unlock Jarvis and type your command, or install offline English recognition." to "Déverrouille le téléphone et passe en ligne : la reconnaissance en français a besoin de Google.",
        "Android is blocking the microphone. Open Jarvis once, then try again." to "Android bloque le micro. Ouvre Jarvis une fois, puis réessaie.",
        "Microphone busy. Reconnecting…" to "Micro occupé. Je réessaie…",
        "Ready. Tap the mic to talk." to "Prêt. Touche le micro pour parler.",
        // Direct actions
        "Going back." to "Retour.", "Home." to "Accueil.", "Recent apps." to "Applications récentes.", "Notifications." to "Notifications.",
        "Quick settings." to "Réglages rapides.", "I couldn't do that." to "Je n'ai pas pu le faire.", "I couldn't scroll." to "Je n'ai pas pu faire défiler.",
        "Scrolled down." to "Voilà.", "Scrolled up." to "Voilà.", "Scrolled left." to "Voilà.", "Scrolled right." to "Voilà.",
        "Muted." to "Son coupé.", "Flashlight on." to "Lampe allumée.", "Flashlight off." to "Lampe éteinte.",
        "I couldn't turn the flashlight on." to "Je n'ai pas pu allumer la lampe.", "I couldn't turn the flashlight off." to "Je n'ai pas pu éteindre la lampe.",
        "This phone has no flashlight I can use." to "Je ne trouve pas de lampe sur ce téléphone.",
        "Paused." to "En pause.", "Playing." to "C'est parti.", "Next track." to "Titre suivant.", "Previous track." to "Titre précédent.",
        "Nothing is playing right now." to "Rien n'est en lecture.",
        "I sent pause, but music is still playing." to "J'ai demandé la pause, mais la musique continue.",
        "I sent play, but nothing started. Open your music app first." to "Rien ne s'est lancé. Ouvre d'abord ton appli de musique.",
        "Opening the camera." to "J'ouvre l'appareil photo.", "I couldn't open the camera." to "Je n'ai pas pu ouvrir l'appareil photo.",
        "Taking a screenshot." to "Je fais une capture.", "I couldn't take a screenshot." to "Je n'ai pas pu faire la capture.",
        "Locking the screen." to "Je verrouille l'écran.", "I couldn't lock the screen." to "Je n'ai pas pu verrouiller l'écran.",
        "Typed it." to "C'est écrit.", "No text field is focused." to "Aucun champ de texte n'est sélectionné.",
        "Choose the control on your phone." to "Je ne trouve pas ce bouton, touche-le toi-même.", "Tapped by you." to "C'est fait.",
        "The dialer is open with that number. Tap call to place it." to "Le numéro est composé. Appuie sur appeler pour lancer l'appel.",
        "I couldn't open the dialer." to "Je n'ai pas pu ouvrir le téléphone.", "Okay, I won't call." to "D'accord, je n'appelle pas.",
        "Okay, I won't open it." to "D'accord, je ne l'ouvre pas.",
        "I'm not sure which one you meant, so I haven't called anyone." to "Je ne sais pas de qui tu parles, donc je n'ai appelé personne.",
        "I couldn't start the search." to "Je n'ai pas pu lancer la recherche.", "Web search requires an online mode." to "La recherche web a besoin du mode en ligne.",
        "YouTube search requires an online mode." to "La recherche YouTube a besoin du mode en ligne.",
        "I couldn't open settings." to "Je n'ai pas pu ouvrir les paramètres.",
        "I couldn't find a clock app to set the alarm." to "Je ne trouve pas d'appli horloge pour le réveil.",
        "I couldn't find a clock app to start the timer." to "Je ne trouve pas d'appli horloge pour le minuteur.",
        "I couldn't open YouTube." to "Je n'ai pas pu ouvrir YouTube.", "I couldn't open YouTube's search." to "Je n'ai pas pu ouvrir la recherche YouTube.",
        "I found a video but couldn't tap it." to "J'ai trouvé une vidéo, mais je n'ai pas pu la lancer.",
        "Automatic mode. I'll pick the local or cloud model for each request." to "Mode automatique.",
        "Online mode. I'll prefer your cloud models." to "Mode en ligne.", "Offline mode. Only the local model will answer." to "Mode hors ligne. Seul le modèle du téléphone répondra.",
        "Okay. English with offline recognition." to "D'accord, je passe en anglais.",
        // Memory
        "Okay, I'll remember that." to "D'accord, je m'en souviendrai.", "Okay, I'll keep that in mind." to "D'accord, j'en tiendrai compte.",
        "I couldn't save that." to "Je n'ai pas pu l'enregistrer.", "I haven't saved anything yet." to "Je n'ai encore rien enregistré.",
        "I don't have anything saved about that." to "Je n'ai rien enregistré là-dessus.", "My memory isn't available right now." to "Ma mémoire n'est pas disponible pour le moment.",
        "I won't store that, because it looks like a password or a private number." to "Je ne l'enregistre pas : ça ressemble à un mot de passe ou à un numéro privé.",
        // Greetings
        "Good morning, sir." to "Bonjour monsieur.", "Good afternoon, sir." to "Bonjour monsieur.", "Good evening, sir." to "Bonsoir monsieur.",
        "Hello sir, good morning. What's the task for today?" to "Bonjour monsieur. Que puis-je faire pour vous ?",
        "Hello sir, good afternoon. What's the task for today?" to "Bonjour monsieur. Que puis-je faire pour vous ?",
        "Hello sir, good evening. What's the task for today?" to "Bonsoir monsieur. Que puis-je faire pour vous ?",
    )

    private val PAGES = mapOf("Wifi" to "du Wi-Fi", "Bluetooth" to "Bluetooth", "Battery" to "de la batterie", "Display" to "d'affichage",
        "Sound" to "du son", "Location" to "de localisation", "Airplane" to "du mode avion", "Hotspot" to "du partage de connexion",
        "Data" to "des données mobiles", "Apps" to "des applications", "Storage" to "du stockage", "Accessibility" to "d'accessibilité",
        "Developer" to "pour développeurs", "Notification" to "des notifications", "Date" to "de la date", "Language" to "de langue")

    private class Rule(pattern: String, val say: (List<String>) -> String) { val regex = Regex(pattern, RegexOption.DOT_MATCHES_ALL) }

    private val RULES = listOf(
        Rule("""Opened (.+)\.""") { "J'ai ouvert ${it[1]}." },
        Rule("""Opening (.+) settings\.""") { "J'ouvre les paramètres ${PAGES[it[1]] ?: it[1]}." },
        Rule("""Opening (.+)…""") { "J'ouvre ${it[1]}…" },
        Rule("""I couldn't open (.+)\.""") { "Je n'ai pas pu ouvrir ${it[1]}." },
        Rule("""I asked Android to open (.+), but I couldn't confirm it came to the front\.""") { "J'ai demandé l'ouverture de ${it[1]}, mais je ne la vois pas à l'écran." },
        Rule("""I tried to open (.+)\. Turn on phone control in Jarvis so I can open apps reliably\.""") { "J'ai essayé d'ouvrir ${it[1]}. Active le contrôle du téléphone dans Jarvis pour que ça marche à coup sûr." },
        Rule("""(.+) isn't installed on this phone\.""") { "${it[1]} n'est pas installé sur ce téléphone." },
        Rule("""Which one: (.+)\? Please say the full name\.""") { "Laquelle : ${or(it[1])} ? Dis le nom complet." },
        Rule("""Which one: (.+)\?""") { "Lequel : ${or(it[1])} ?" },
        Rule("""Did you mean (.+)\?""") { "Tu parles de ${it[1]} ?" },
        Rule("""Volume is (\d+) percent\.""") { "Volume à ${it[1]} %." },
        Rule("""Battery is at (\d+) percent( and charging)?\.""") { "Batterie à ${it[1]} %${if (it[2].isEmpty()) "" else ", en charge"}." },
        Rule("""It's (\d+):(\d+) ?([AaPp])\.?[Mm]\.?\.""") { "Il est ${clock(it[1], it[2], it[3])}." },
        Rule("""Today is (.+)\.""") { "On est le ${it[1].replace(",", "")}." },
        Rule("""I've asked your clock app to set an alarm for (\d+):(\d+) ([AP])M\.""") { "Réveil demandé pour ${clock(it[1], it[2], it[3])}." },
        Rule("""I've asked your clock app to start a (\d+) (hour|minute|second) timer\.""") {
            val unit = mapOf("hour" to "heure", "minute" to "minute", "second" to "seconde").getValue(it[2])
            "Minuteur de ${it[1]} $unit${if (it[1].toInt() > 1) "s" else ""} demandé."
        },
        Rule("""Searching (YouTube|Google) for (.+)\.""") { "Je cherche ${it[2]} sur ${it[1]}." },
        Rule("""Android doesn't let apps switch (.+) directly, so I opened its settings\.""") { "Android ne me laisse pas changer ce réglage directement, j'ai ouvert les paramètres ${PAGES[it[1]] ?: it[1]}." },
        Rule("""Call (.+), (\w+) at (.+)\?""") { "J'appelle ${it[1]} au ${it[3]} ?" },
        Rule("""Calling (.+)\.""") { "J'appelle ${it[1]}." },
        Rule("""I couldn't find anyone called (.+) in your contacts\.""") { "Je ne trouve pas ${it[1]} dans tes contacts." },
        Rule("""(.+) has no phone number saved\.""") { "${it[1]} n'a pas de numéro enregistré." },
        Rule("""I need permission to read your contacts before I can call (.+)\. I've opened the permission screen\.""") { "Il me faut l'accès à tes contacts pour appeler ${it[1]}. J'ai ouvert l'écran d'autorisation." },
        Rule("""I opened the dialer with (.+)'s number\. Tap call to place it\.""") { "Le numéro de ${it[1]} est composé. Appuie sur appeler." },
        Rule("""I'm not allowed to place calls yet, so I opened the dialer with (.+)'s number\. Tap call\.""") { "Je n'ai pas encore le droit d'appeler. Le numéro de ${it[1]} est composé, appuie sur appeler." },
        Rule("""I couldn't start the call to (.+)\.""") { "Je n'ai pas pu appeler ${it[1]}." },
        Rule("""I've asked Android to call (.+)\. I can't confirm that it connected\.""") { "J'ai lancé l'appel à ${it[1]}, sans pouvoir vérifier qu'il aboutit." },
        Rule("""I asked Android to call (.+), but the call didn't start\.""") { "J'ai demandé l'appel à ${it[1]}, mais il n'a pas démarré." },
        Rule("""Playing (.+)\.""") { "Je lance ${it[1]}." },
        Rule("""I opened (.+), but I can't confirm that it's playing\. It may be loading or showing an ad\.""") { "J'ai ouvert ${it[1]}, mais je ne sais pas si la lecture a démarré. Il y a peut-être une pub." },
        Rule("""YouTube is showing results for (.+), but I couldn't pick a video myself\. It's on the screen\.""") { "Les résultats pour ${it[1]} sont à l'écran, choisis la vidéo." },
        Rule("""I asked YouTube to search for (.+), but I couldn't confirm that it opened\.""") { "J'ai demandé ${it[1]} à YouTube, mais je ne le vois pas à l'écran." },
        Rule("""Tapped \[\d+]\.""") { "C'est fait." },
        Rule("""Tap on \[\d+] failed\.""") { "L'appui n'a pas marché." },
        Rule("""Got it\. When you say "(.+)", I'll open (.+)\.""") { "Compris. Quand tu diras « ${it[1]} », j'ouvrirai ${it[2]}." },
        Rule("""I couldn't find an app called (.+), so I didn't save that\.""") { "Je ne trouve pas d'appli ${it[1]}, je n'ai rien enregistré." },
        Rule("""Okay, I forgot (\d+) things?\.""") { "D'accord, c'est oublié." },
        Rule("""I remember (\d+) things?\. The latest: (.+)\. Open Memories in Jarvis to see or change them\.""") { "J'ai retenu ${it[1]} chose${if (it[1].toInt() > 1) "s" else ""}. Les dernières : ${it[2]}." },
        Rule("""I couldn't reach any of your AI models\. ?(.*)""") { "Je n'arrive à joindre aucun de tes modèles d'IA. ${it[1]}".trim() },
        Rule("""None of your models can be used in (\w+) mode\.""") { "Aucun de tes modèles n'est utilisable dans ce mode." },
        Rule("""Something went wrong: (.+)""") { "Il y a eu un problème : ${it[1]}" },
        Rule("""Finished: (.+)""") { "Terminé : ${translate(it[1])}" },
        Rule("""I'm working on "(.+)" (?:now|in the background)\.""") { "Je suis sur « ${it[1]} »." },
        // Status line
        Rule("""Working on: (.+)""") { "En cours : ${it[1]}" },
        Rule("""Asking: (.+)""") { "Question : ${translate(it[1])}" },
        Rule("""Thinking with (.+?)(?: \(step (\d+)\))?…""") { "Je réfléchis avec ${it[1]}${if (it[2].isEmpty()) "" else " (étape ${it[2]})"}…" },
        Rule("""Say "(.+)"""") { "Dis « ${it[1]} »" },
        Rule("""Ready\. Download the wake word in Settings to use "(.+)"\.""") { "Prêt. Télécharge le mot d'activation dans les réglages pour utiliser « ${it[1]} »." },
        Rule("""Tap…|Type text…|Typing…|Scroll…|Swipe…|Press key…|Wait…|Tap point…|Long press…""") { "J'agis sur l'écran…" },
        Rule("""Looking at the screen…""") { "Je regarde l'écran…" },
        Rule("""Asking you a question…""") { "J'ai une question…" },
    )

    private fun or(options: String) = options.replace(" or ", " ou ")

    private fun clock(hour: String, minute: String, half: String): String {
        val h = hour.toInt() % 12 + if (half.equals("p", ignoreCase = true)) 12 else 0
        return if (minute.toInt() == 0) "$h heures" else "$h heures ${minute.toInt()}"
    }

    fun translate(text: String): String {
        EXACT[text]?.let { return it }
        for (r in RULES) r.regex.matchEntire(text)?.let { return r.say(it.groupValues) }
        return text
    }

    /** [text] for the chosen listening language: French only in French mode. */
    fun forLanguage(text: String, speechLanguage: String) = if (speechLanguage == "fr") translate(text) else text
}
