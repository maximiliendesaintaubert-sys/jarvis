package com.jarvis.assistant.french

import com.jarvis.assistant.ai.AiMode
import com.jarvis.assistant.french.FrenchText.Phrase
import com.jarvis.assistant.router.FastCommand
import com.jarvis.assistant.router.MediaAction
import com.jarvis.assistant.router.MemoryIntent
import com.jarvis.assistant.router.QueryKind
import com.jarvis.assistant.router.VolumeChange
import com.jarvis.assistant.tasks.TaskControl

/**
 * Simple phone commands said in French, run at once without a language model. Only complete, well-known sentences match;
 * everything else goes to phone control, which understands free speech.
 */
object FrenchCommands {
    sealed interface Parsed {
        data class Command(val command: FastCommand) : Parsed
        /** French, but it needs phone control (several steps, a switch to flip): no simple command may take it. */
        data object NeedsModel : Parsed
    }

    private const val MAX_WORDS = 14
    private const val OPEN = "(?:ouvre|ouvres|ouvrir|lance|lancer|demarre|demarrer|va sur|va dans|aller dans|affiche|montre|montre moi)"
    private const val ART = "(?:l |la |le |les |un |une |des |mon |ma |mes )?"
    private const val PUT = "(?:mets|met|mettre|regle|regler|monte|monter|baisse|baisser|passe|passer|fixe)"

    /** Verbs that begin a step. Two of them joined by "et", "puis" or a comma make a request with several steps. */
    private val STEP_VERBS = setOf(
        "ouvre", "ouvrir", "lance", "lancer", "demarre", "va", "affiche", "montre", "cherche", "chercher", "recherche", "trouve",
        "mets", "met", "mettre", "joue", "regarde", "appuie", "clique", "touche", "selectionne", "choisis", "tape", "ecris", "saisis",
        "envoie", "envoyer", "appelle", "appeler", "telephone", "reponds", "active", "activer", "desactive", "desactiver", "allume",
        "eteins", "coupe", "monte", "baisse", "augmente", "diminue", "regle", "ferme", "quitte", "supprime", "supprimer", "ajoute",
        "cree", "programme", "fais", "prends", "lis", "dis", "copie", "colle", "partage", "telecharge", "installe", "desinstalle",
        "descends", "remonte", "reviens", "retourne", "verrouille", "enregistre", "change", "modifie", "reveille", "note",
    )
    private val CONNECTOR = Regex("""(?: (?:et puis|et ensuite|et apres|puis|ensuite|et) | , (?:et |puis |ensuite )?)""")

    private fun rx(p: String) = Regex("^(?:$p)$")

    private val BACK = rx("retour|retour arriere|reviens|reviens en arriere|retourne en arriere|revenir en arriere|page precedente|ecran precedent")
    private val HOME = rx("""(?:va |retourne |retour |reviens |aller )?(?:a |sur |au )?(?:l )?(?:ecran d accueil|accueil)""")
    private val RECENTS = rx("""(?:$OPEN )?(?:les )?(?:applications|applis|apps) recentes""")
    private val NOTIFS = rx("""(?:$OPEN )?(?:les |mes )?notifications""")
    private val QUICK = rx("""(?:$OPEN )?(?:les )?(?:reglages|parametres) rapides""")
    private val SHOT = rx("""(?:fais |prends |prendre |faire )?(?:une |un )?(?:capture d ecran|capture ecran|screenshot)""")
    private val LOCK = rx("""(?:verrouille|verrouiller) (?:le |l |mon )?(?:telephone|tel|portable|ecran)""")
    private val DOWN = rx("""(?:descends|fais defiler|defile)(?: vers le bas| plus bas| la page| un peu| encore)*""")
    private val UP = rx("""(?:remonte|fais defiler vers le haut|defile vers le haut|monte la page)(?: vers le haut| plus haut| la page| un peu| encore)*""")

    private const val SOUND = "(?:volume|son)"
    private val VOL_SET = rx("""(?:$PUT )?(?:le )?$SOUND (?:du telephone |des medias )?(?:a|sur) (\d{1,3})(?: ?%| pour cent| pourcent)?""")
    private val VOL_MAX = rx("""(?:$PUT )?(?:le )?$SOUND (?:au maximum|au max|a fond)""")
    private val VOL_MIN = rx("""(?:$PUT )?(?:le )?$SOUND au (?:minimum|mini)""")
    private val VOL_UP = rx("""(?:monte|monter|augmente|augmenter|hausse)(?: un peu)? (?:le )?$SOUND(?: un peu| encore)?|plus fort|un peu plus fort""")
    private val VOL_DOWN = rx("""(?:baisse|baisser|diminue|diminuer|reduis)(?: un peu)? (?:le )?$SOUND(?: un peu| encore)?|moins fort|un peu moins fort""")
    private val MUTE = rx("""(?:coupe|couper|enleve) (?:le )?$SOUND""")
    private val UNMUTE = rx("""(?:remets|remettre|reactive|retablis|active) (?:le )?$SOUND""")

    private const val TORCH = "(?:lampe torche|lampe de poche|lampe|torche|flash)"
    private val TORCH_ON = rx("""(?:allume|allumer|active|activer|mets) (?:la |le |ma )?$TORCH""")
    private val TORCH_OFF = rx("""(?:eteins|eteindre|coupe|desactive|desactiver) (?:la |le |ma )?$TORCH""")

    private const val MUSIC = "(?:musique|chanson|lecture|morceau)"
    private val PAUSE = rx("""(?:mets |met )?(?:la |le )?(?:$MUSIC )?(?:en |sur )?pause|(?:arrete|coupe|stoppe) (?:la |le )?$MUSIC""")
    private val PLAY = rx("""(?:reprends|relance|remets|lance|mets) (?:de la |la |le )?$MUSIC""")
    private val NEXT = rx("""(?:mets |passe a )?(?:la |le |au )?(?:musique|chanson|piste|morceau|titre) suivante?""")
    private val PREV = rx("""(?:mets |reviens a )?(?:la |le |au )?(?:musique|chanson|piste|morceau|titre) precedente?""")

    private val TIME = rx("quelle heure est il|quelle heure il est|il est quelle heure|donne moi l heure|quelle heure|l heure")
    private val DATE = rx("(?:quel jour (?:on est|sommes nous|est on|est ce|est il)|on est quel jour|quelle est la date|on est le combien|quelle date (?:on est|sommes nous))(?: aujourd hui)?")
    private val BATTERY = rx("(?:il (?:me )?reste )?combien (?:il (?:me )?reste )?(?:de |d )?batterie(?: (?:il )?(?:me )?reste(?: t il)?)?|il (?:me )?reste combien de batterie|(?:quel est le )?niveau de (?:la )?batterie|(?:quel est l )?etat de la batterie")

    private val TIMER_WORD = Regex("""\b(?:minuteur|minuterie|timer|compte a rebours)\b""")
    private val ALARM_START = Regex("""^(?:(?:mets|met|mettre|programme|programmer|regle|cree|ajoute|lance) (?:moi )?(?:un |une |le |l |mon )?(?:reveil|alarme)|reveille moi)\b""")
    private val TIMER_START = Regex("""^(?:mets|met|mettre|lance|lancer|programme|demarre|cree|regle|fais)\b|^(?:minuteur|minuterie)\b""")
    private val REMOVE = Regex("""^(?:annule|arrete|supprime|enleve|coupe|stoppe)\b""")
    private val OTHER_DAY = Regex("""\b(?:demain|lundi|mardi|mercredi|jeudi|vendredi|samedi|dimanche|semaine|jours?|week end)\b""")
    private val DURATION = Regex("""\b(\d+|une?) ?(heures?|h|minutes?|min|mn|secondes?|sec|s)\b""")
    private val CLOCK = Regex("""\b(\d{1,2}) ?(?:h|heures?|:)(?: ?(\d{1,2}))?\b(?: (et demie?|et quart|moins le quart))?""")

    private val CALL = Regex("""^(?:appelle|appeler|telephone a|telephoner a|passe un appel a|passe un coup de fil a) (?:le (?=[\d+]))?(.+)$""")
    private val NOT_A_NAME = setOf("moi", "le", "la", "les", "lui", "quelqu", "un", "une", "ca", "au", "du")

    private val PAGES = linkedMapOf(
        "wifi" to "wifi", "wi fi" to "wifi", "bluetooth" to "bluetooth", "batterie" to "battery", "affichage" to "display",
        "ecran" to "display", "luminosite" to "display", "son" to "sound", "localisation" to "location", "position" to "location",
        "gps" to "location", "mode avion" to "airplane", "partage de connexion" to "hotspot", "point d acces" to "hotspot",
        "donnees mobiles" to "data", "applications" to "apps", "applis" to "apps", "stockage" to "storage",
        "accessibilite" to "accessibility", "developpeur" to "developer", "developpeurs" to "developer",
        "notifications" to "notification", "date" to "date", "langue" to "language",
    )
    private val SETTINGS = Regex("""^(?:$OPEN )?(?:les |mes )?(?:parametres|reglages|options) (?:du |de la |de l |des |de |d |pour )?(.+)$""")
    private val CAMERA = rx("""$OPEN (?:la |l )?(?:camera|appareil photo)""")

    private val YT = Regex("""^(?:$OPEN youtube et )?(?:mets|met|joue|lance|regarde)(?: moi)? (.+?) sur youtube$|^$OPEN youtube et (?:mets|met|joue|lance)(?: moi)? (.+)$""")
    private val SEARCH = Regex("""^(?:cherche|chercher|recherche|fais une recherche sur)(?: moi)? (.+?)(?: sur (google|internet|le web|youtube))?$""")
    /** "cherche X dans mes messages", "cherche X sur Leboncoin": a search inside an app, for phone control. */
    private val IN_APP = Regex("""\b(?:dans|sur) (?:mes|mon|ma|l|la|le|les )?.+$""")

    private val TYPE = Regex("""^(?:tape|saisis) (.+)$""")
    private val TAP = Regex("""^(?:appuie|appuyer|clique|cliquer|tape|touche) sur (?:le bouton |l |la |le )?(.{1,40})$""")
    private val TAP_VAGUE = setOf("ca", "ici", "l ecran", "ecran", "bouton")

    private val APP = Regex("""^$OPEN (?:l application |l appli |l app |l |la |le |les |mon |ma |mes )?(.+?)$""")
    private val APP_NAMES = mapOf(
        "parametres" to "settings", "reglages" to "settings", "telephone" to "phone", "appareil photo" to "camera",
        "sms" to "messages", "horloge" to "clock", "agenda" to "calendar", "calendrier" to "calendar", "galerie" to "gallery",
        "fichiers" to "files", "navigateur" to "browser", "mails" to "mail", "boite mail" to "mail", "calculatrice" to "calculator",
        "calculette" to "calculator",
    )
    private val ON_SCREEN = setOf("premier", "premiere", "deuxieme", "second", "seconde", "troisieme", "dernier", "derniere", "suivant",
        "suivante", "video", "videos", "lien", "resultat", "message", "conversation", "page", "onglet", "article", "ce", "cette", "ca")

    private val LANGUAGE = rx("""(?:mode|parle|parle en|passe en|reponds en|mets toi en) (francais|anglais)""")
    private val MODE = rx("""(?:passe en |active le |mets le )?mode (hors ligne|en ligne|automatique)""")

    /** Null when [raw] is not a French command this knows about. */
    fun parse(raw: String): Parsed? {
        val p = FrenchText.phrase(raw)
        val t = p.plain
        if (t.isEmpty()) return null
        YT.matchEntire(t)?.let { m ->
            val g = m.groups[1] ?: m.groups[2]!!
            if (stepCount(g.value) == 1) return cmd(FastCommand.PlayYouTube(p.original(g.range)))
        }
        if (stepCount(t) > 1) return Parsed.NeedsModel
        if (p.size > MAX_WORDS) return null
        simple(t)?.let { return cmd(it) }
        clock(t)?.let { return it }
        return named(p)
    }

    private fun cmd(c: FastCommand) = Parsed.Command(c)

    /** How many parts of [t] start with an action. "cherche tom et jerry" is one. */
    internal fun stepCount(t: String): Int {
        val parts = t.split(CONNECTOR).map { it.trim() }.filter { it.isNotEmpty() }
        if (parts.size < 2 || parts.first().substringBefore(' ') !in STEP_VERBS) return 1
        return 1 + parts.drop(1).count { it.substringBefore(' ') in STEP_VERBS }
    }

    private fun simple(t: String): FastCommand? {
        VOL_SET.matchEntire(t)?.let { return FastCommand.Volume(VolumeChange.SET, it.groupValues[1].toInt().coerceIn(0, 100)) }
        LANGUAGE.matchEntire(t)?.let { return FastCommand.SetLanguage(if (it.groupValues[1] == "francais") "fr" else "en") }
        MODE.matchEntire(t)?.let {
            return FastCommand.SetMode(when (it.groupValues[1]) { "hors ligne" -> AiMode.OFFLINE; "en ligne" -> AiMode.ONLINE; else -> AiMode.AUTO })
        }
        return when {
            BACK.matches(t) -> FastCommand.Press("back")
            HOME.matches(t) -> FastCommand.Press("home")
            RECENTS.matches(t) -> FastCommand.Press("recents")
            NOTIFS.matches(t) -> FastCommand.Press("notifications")
            QUICK.matches(t) -> FastCommand.Press("quick_settings")
            SHOT.matches(t) -> FastCommand.Screenshot
            LOCK.matches(t) -> FastCommand.LockScreen
            UP.matches(t) -> FastCommand.Scroll("up")
            DOWN.matches(t) -> FastCommand.Scroll("down")
            VOL_MAX.matches(t) -> FastCommand.Volume(VolumeChange.SET, 100)
            VOL_MIN.matches(t) -> FastCommand.Volume(VolumeChange.SET, 0)
            VOL_UP.matches(t) -> FastCommand.Volume(VolumeChange.UP)
            VOL_DOWN.matches(t) -> FastCommand.Volume(VolumeChange.DOWN)
            MUTE.matches(t) -> FastCommand.Volume(VolumeChange.MUTE)
            UNMUTE.matches(t) -> FastCommand.Volume(VolumeChange.UNMUTE)
            TORCH_ON.matches(t) -> FastCommand.Flashlight(true)
            TORCH_OFF.matches(t) -> FastCommand.Flashlight(false)
            PAUSE.matches(t) -> FastCommand.Media(MediaAction.PAUSE)
            PLAY.matches(t) -> FastCommand.Media(MediaAction.PLAY)
            NEXT.matches(t) -> FastCommand.Media(MediaAction.NEXT)
            PREV.matches(t) -> FastCommand.Media(MediaAction.PREVIOUS)
            TIME.matches(t) -> FastCommand.Ask(QueryKind.TIME)
            DATE.matches(t) -> FastCommand.Ask(QueryKind.DATE)
            BATTERY.matches(t) -> FastCommand.Ask(QueryKind.BATTERY)
            CAMERA.matches(t) -> FastCommand.OpenCamera
            else -> null
        }
    }

    /** Timers and alarms. A request for another day is left to phone control: the quick alarm always means the next such hour. */
    private fun clock(t: String): Parsed? {
        if (TIMER_WORD.containsMatchIn(t)) {
            if (REMOVE.containsMatchIn(t)) return Parsed.NeedsModel
            if (!TIMER_START.containsMatchIn(t)) return null // "timer" is also an English word
            val s = seconds(t)
            return if (s > 0) cmd(FastCommand.SetTimer(s)) else Parsed.NeedsModel
        }
        if (!ALARM_START.containsMatchIn(t)) return null
        if (OTHER_DAY.containsMatchIn(t)) return Parsed.NeedsModel
        if (Regex("""\bdans\b""").containsMatchIn(t)) {
            val s = seconds(t)
            return if (s > 0) cmd(FastCommand.SetTimer(s)) else Parsed.NeedsModel
        }
        if (Regex("""\bmidi\b""").containsMatchIn(t) && !CLOCK.containsMatchIn(t)) return if (t.endsWith("midi")) cmd(FastCommand.SetAlarm(12, 0)) else Parsed.NeedsModel
        if (t.endsWith("minuit")) return cmd(FastCommand.SetAlarm(0, 0))
        val m = CLOCK.find(t) ?: return Parsed.NeedsModel
        var hour = m.groupValues[1].toInt()
        var minute = m.groupValues[2].toIntOrNull() ?: 0
        when {
            m.groupValues[3].startsWith("et demi") -> minute = 30
            m.groupValues[3] == "et quart" -> minute = 15
            m.groupValues[3] == "moins le quart" -> { minute = 45; hour -= 1 }
        }
        if (hour in 1..11 && Regex("""\b(?:du soir|de l apres midi)\b""").containsMatchIn(t)) hour += 12
        if (hour == -1) hour = 23
        return if (hour in 0..23 && minute in 0..59) cmd(FastCommand.SetAlarm(hour, minute)) else Parsed.NeedsModel
    }

    private fun seconds(text: String): Int {
        val t = text.replace("une demi heure", "30 minutes").replace("trois quarts d heure", "45 minutes").replace("un quart d heure", "15 minutes")
        var total = 0L
        for (m in DURATION.findAll(t)) {
            val n = m.groupValues[1].toLongOrNull() ?: 1L
            total += n * when (m.groupValues[2].first()) { 'h' -> 3600; 'm' -> 60; else -> 1 }
        }
        if (Regex("""\bheures? et demie\b""").containsMatchIn(t)) total += 1800
        if (Regex("""\bminutes? et demie\b""").containsMatchIn(t)) total += 30
        // "1 heure 30": the bare number after the hours is minutes.
        Regex("""\b(?:h|heures?) ?(\d{1,2})$""").find(t)?.let { total += it.groupValues[1].toLong() * 60 }
        return total.coerceAtMost(24L * 3600).toInt()
    }

    /** Commands that carry a name or some text, given back with its accents. */
    private fun named(p: Phrase): Parsed? {
        val t = p.plain
        CALL.matchEntire(t)?.let { m ->
            val digits = m.groupValues[1].filter { it.isDigit() || it == '+' }
            if (digits.count { it.isDigit() } >= 6 && m.groupValues[1].none { it.isLetter() }) return cmd(FastCommand.Dial(digits))
            val name = p.original(m.groups[1]!!.range).removePrefix("mon ").removePrefix("ma ")
            val ws = name.split(' ')
            if (ws.size > 3 || FrenchText.stripAccents(ws.first()) in NOT_A_NAME || name.any { it.isDigit() }) return Parsed.NeedsModel
            return cmd(FastCommand.CallContact(name))
        }
        SETTINGS.matchEntire(t)?.let { m ->
            return PAGES[m.groupValues[1]]?.let { cmd(FastCommand.OpenSettings(it)) } ?: Parsed.NeedsModel
        }
        SEARCH.matchEntire(t)?.let { m ->
            val site = m.groupValues[2]
            if (site.isEmpty() && IN_APP.containsMatchIn(m.groupValues[1])) return Parsed.NeedsModel
            val q = p.original(m.groups[1]!!.range)
            return if (q.split(' ').size > 10) Parsed.NeedsModel else cmd(FastCommand.WebSearch(q, if (site == "youtube") "youtube" else "google"))
        }
        TAP.matchEntire(t)?.let { m ->
            if (m.groupValues[1] in TAP_VAGUE) return Parsed.NeedsModel
            // The label on the screen is usually written the way it is said, hyphens and apostrophes aside.
            return cmd(FastCommand.TapText(p.original(m.groups[1]!!.range)))
        }
        TYPE.matchEntire(t)?.let { m -> return cmd(FastCommand.TypeText(p.original(m.groups[1]!!.range))) }
        APP.matchEntire(t)?.let { m ->
            val name = m.groupValues[1]
            val ws = name.split(' ')
            if (ws.size > 4 || ws.any { it in ON_SCREEN } || " et " in name) return Parsed.NeedsModel
            return cmd(FastCommand.OpenApp(APP_NAMES[name] ?: p.original(m.groups[1]!!.range)))
        }
        // "active le wifi", "ecris a Paul", "supprime...": plainly a request to act, and not a simple one.
        return if (t.substringBefore(' ') in STEP_VERBS && t.contains(' ')) Parsed.NeedsModel else null
    }

    // ---- Stopping, tasks, questions, memory ----

    private val STOP = setOf("stop", "arrete", "arrete toi", "arrete ca", "annule", "annule ca", "laisse tomber", "tais toi", "silence",
        "chut", "ca suffit", "c est bon arrete", "attends", "non arrete", "stop arrete", "oublie", "oublie ca", "rien", "non rien")

    fun isStop(raw: String): Boolean = FrenchText.phrase(raw).plain in STOP

    private val CANCEL_THEN = Regex("""^(?:annule|arrete|stop|laisse tomber|oublie ca)(?: ca| tout)?(?: ,)? (?:et |puis |plutot )(.+)$""")
    private val CANCEL_TASK = rx("""(?:annule|arrete) (?:tout|la tache|cette tache|la demande|ce que tu fais)""")
    private val STATUS = rx("(?:qu est ce que tu fais|tu fais quoi|que fais tu|tu en es ou|ou en es tu)")
    private val BACKGROUND = rx("(?:continue|mets ca|fais ca|fais le|laisse tourner) en arriere plan")

    fun control(raw: String): TaskControl? {
        val p = FrenchText.phrase(raw)
        val t = p.plain
        if (t in STOP || CANCEL_TASK.matches(t)) return TaskControl.Cancel(null)
        CANCEL_THEN.matchEntire(t)?.let { return TaskControl.Cancel(p.original(it.groups[1]!!.range)) }
        if (STATUS.matches(t)) return TaskControl.Status
        if (BACKGROUND.matches(t)) return TaskControl.Background(null)
        return null
    }

    private val ASKING = setOf("qui", "que", "quoi", "quel", "quelle", "quels", "quelles", "pourquoi", "comment", "quand", "ou",
        "combien", "est", "c", "qu", "explique", "raconte", "calcule", "traduis", "resume", "bonjour", "salut", "bonsoir", "merci", "definis")
    private val ON_PHONE = setOf("ecran", "notification", "message", "sms", "appli", "app", "application", "parametre", "reglage", "appel",
        "contact", "mail", "photo", "galerie", "alarme", "reveil", "rappel", "calendrier", "agenda", "wifi", "bluetooth", "musique",
        "telephone", "volume", "luminosite", "lampe", "batterie", "stockage", "whatsapp", "telegram", "instagram", "facebook", "youtube",
        "gmail", "spotify", "chrome", "maps", "video", "telechargement",
        // Looked up on the phone rather than guessed.
        "meteo", "actualite", "info", "trafic", "bourse", "prix", "horaire", "temps")

    /** A plain question or small talk that needs nothing done on the phone. */
    fun isConversation(raw: String): Boolean {
        val words = FrenchText.phrase(raw).plain.split(' ')
        return words.first() in ASKING && words.none { it in ON_PHONE || (it.endsWith("s") && it.dropLast(1) in ON_PHONE) }
    }

    private val REMEMBER = Regex("""^(?:souviens toi|rappelle toi|retiens|memorise|n oublie pas) (?:que |qu |bien que )?(.{3,})$""")
    private val LIST = rx("(?:qu est ce que tu sais de moi|que sais tu de moi|qu as tu retenu|tu te souviens de quoi)")
    private val TEACH = Regex("""^quand je (?:dis|te dis) (.+?) (?:ouvre|lance) (?:l application |l |la |le )?(.+)$""")

    fun memory(raw: String): MemoryIntent? {
        val p = FrenchText.phrase(raw)
        val t = p.plain
        if (LIST.matches(t)) return MemoryIntent.ListAll
        TEACH.matchEntire(t.replace(" , ", " "))?.let { m ->
            val (said, app) = m.destructured
            if (said.split(' ').size <= 4 && app.split(' ').size <= 4) return MemoryIntent.TeachApp(said, app)
        }
        REMEMBER.matchEntire(t)?.let { m -> return MemoryIntent.Remember(p.original(m.groups[1]!!.range).replace(" , ", ", ").take(200), false) }
        return null
    }
}
