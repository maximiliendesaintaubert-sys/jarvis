package com.jarvis.assistant.french

import com.jarvis.assistant.agent.ProtectedApps
import com.jarvis.assistant.agent.SensitiveActions
import com.jarvis.assistant.agent.SensitiveActions.Risk
import com.jarvis.assistant.contacts.ContactEntry
import com.jarvis.assistant.contacts.ContactMatcher
import com.jarvis.assistant.contacts.PhoneNumber
import com.jarvis.assistant.memory.SensitiveFilter
import com.jarvis.assistant.persona.ReplyLanguage
import com.jarvis.assistant.router.AppEntry
import com.jarvis.assistant.router.AppMatcher
import com.jarvis.assistant.router.FastCommand
import com.jarvis.assistant.router.FastCommandRouter
import com.jarvis.assistant.router.MediaAction
import com.jarvis.assistant.router.MemoryIntent
import com.jarvis.assistant.router.MemoryIntentParser
import com.jarvis.assistant.router.QueryKind
import com.jarvis.assistant.router.TaskRouting
import com.jarvis.assistant.router.VolumeChange
import com.jarvis.assistant.tasks.TaskControl
import com.jarvis.assistant.voice.VoiceInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class FrenchTest {
    private fun p(s: String) = FastCommandRouter.parse(s)

    @Test fun simpleCommands() {
        assertEquals(FastCommand.OpenApp("youtube"), p("Ouvre YouTube"))
        assertEquals(FastCommand.OpenApp("météo"), p("Jarvis, est-ce que tu peux ouvrir la météo s'il te plaît ?"))
        assertEquals(FastCommand.OpenApp("settings"), p("ouvre les paramètres"))
        assertEquals(FastCommand.Volume(VolumeChange.SET, 50), p("Mets le volume à 50 %"))
        assertEquals(FastCommand.Volume(VolumeChange.SET, 30), p("baisse le son à 30"))
        assertEquals(FastCommand.Volume(VolumeChange.SET, 100), p("mets le son à fond"))
        assertEquals(FastCommand.Volume(VolumeChange.UP), p("monte un peu le son"))
        assertEquals(FastCommand.Volume(VolumeChange.MUTE), p("coupe le son"))
        assertEquals(FastCommand.Flashlight(true), p("allume la lampe torche"))
        assertEquals(FastCommand.Flashlight(false), p("éteins la lampe"))
        assertEquals(FastCommand.Press("home"), p("retourne à l'accueil"))
        assertEquals(FastCommand.Press("back"), p("retour"))
        assertEquals(FastCommand.Screenshot, p("fais une capture d'écran"))
        assertEquals(FastCommand.LockScreen, p("verrouille le téléphone"))
        assertEquals(FastCommand.Media(MediaAction.PAUSE), p("mets la musique en pause"))
        assertEquals(FastCommand.Media(MediaAction.NEXT), p("chanson suivante"))
        assertEquals(FastCommand.Ask(QueryKind.TIME), p("Quelle heure est-il ?"))
        assertEquals(FastCommand.Ask(QueryKind.DATE), p("quel jour on est aujourd'hui"))
        assertEquals(FastCommand.Ask(QueryKind.BATTERY), p("il me reste combien de batterie"))
        assertEquals(FastCommand.OpenSettings("bluetooth"), p("ouvre les paramètres Bluetooth"))
        assertEquals(FastCommand.OpenSettings("battery"), p("va dans les réglages de la batterie"))
        assertEquals(FastCommand.OpenCamera, p("ouvre l'appareil photo"))
        assertEquals(FastCommand.SetLanguage("fr"), p("parle français"))
    }

    @Test fun alarmsAndTimers() {
        assertEquals(FastCommand.SetAlarm(7, 30), p("mets un réveil à 7h30"))
        assertEquals(FastCommand.SetAlarm(7, 30), p("Réveille-moi à 7 heures 30"))
        assertEquals(FastCommand.SetAlarm(19, 0), p("mets une alarme à 7 heures du soir"))
        assertEquals(FastCommand.SetAlarm(6, 45), p("mets le réveil à 7 heures moins le quart"))
        assertEquals(FastCommand.SetAlarm(12, 0), p("mets une alarme à midi"))
        assertEquals(FastCommand.SetTimer(600), p("lance un minuteur de 10 minutes"))
        assertEquals(FastCommand.SetTimer(5400), p("mets un minuteur d'une heure et demie"))
        assertEquals(FastCommand.SetTimer(5400), p("mets un minuteur de 1 heure 30"))
        assertEquals(FastCommand.SetTimer(1200), p("réveille-moi dans 20 minutes"))
        // Another day, or removing one: never turned into an alarm for today.
        for (s in listOf("réveille-moi demain à 7h", "mets un réveil lundi à 6h", "supprime le réveil de 7h", "annule l'alarme de 8h", "annule le timer de 10 minutes")) assertNull(s, p(s))
    }

    @Test fun namesKeepTheirAccents() {
        assertEquals(FastCommand.CallContact("mère"), p("Appelle ma mère"))
        assertEquals(FastCommand.CallContact("jean no"), p("appelle Jean-No"))
        assertEquals(FastCommand.Dial("0612345678"), p("appelle le 06 12 34 56 78"))
        assertEquals(FastCommand.WebSearch("crème brûlée", "google"), p("cherche crème brûlée sur Google"))
        assertEquals(FastCommand.PlayYouTube("stromaé"), p("mets Stromaé sur YouTube"))
        assertEquals(FastCommand.PlayYouTube("papaoutai"), p("ouvre YouTube et mets Papaoutai"))
        assertEquals(FastCommand.TapText("réglages avancés"), p("appuie sur Réglages avancés"))
    }

    @Test fun whatIsNotSimpleGoesToPhoneControl() {
        for (s in listOf("active le wifi", "désactive le Bluetooth", "ouvre WhatsApp et envoie un message à Paul", "baisse la luminosité à 30 %",
            "mets le volume à 50 puis ouvre Waze", "ouvre Chrome, cherche la météo", "cherche facture dans mes mails", "écris un message à Marie",
            "supprime la dernière photo", "mets le téléphone en silencieux")) {
            assertNull(s, p(s))
            assertFalse(s, TaskRouting.isConversation(s))
        }
        assertEquals(1, FrenchCommands.stepCount("cherche tom et jerry"))
    }

    @Test fun questionsGoToChat() {
        for (s in listOf("pourquoi le ciel est bleu ?", "Qui a peint la Joconde", "c'est quoi un onduleur", "Bonjour")) assertTrue(s, TaskRouting.isConversation(s))
        for (s in listOf("quelle est la météo", "qu'est-ce que dit mon dernier message", "quels sont mes rappels")) assertFalse(s, TaskRouting.isConversation(s))
    }

    @Test fun stoppingAndTasks() {
        for (s in listOf("Arrête", "stop", "annule ça", "laisse tomber", "tais-toi")) {
            assertTrue(s, VoiceInput.isStopCommand(s))
            assertEquals(s, TaskControl.Cancel(null), TaskControl.parse(s))
        }
        assertEquals(TaskControl.Cancel("ouvre météo"), TaskControl.parse("annule et ouvre Météo"))
        assertEquals(TaskControl.Status, TaskControl.parse("qu'est-ce que tu fais ?"))
        assertNull(TaskControl.parse("arrête la musique"))
        assertEquals(FastCommand.Media(MediaAction.PAUSE), p("arrête la musique"))
    }

    @Test fun memory() {
        assertEquals(MemoryIntent.Remember("je préfère les réponses courtes", false), MemoryIntentParser.parse("Souviens-toi que je préfère les réponses courtes"))
        assertEquals(MemoryIntent.TeachApp("la route", "waze"), MemoryIntentParser.parse("quand je dis la route, ouvre Waze"))
        assertTrue(SensitiveFilter.isSensitive("mon mot de passe est toto"))
        assertTrue(SensitiveFilter.isSensitive("mon code secret"))
        assertFalse(SensitiveFilter.isSensitive("je préfère la marche"))
    }

    @Test fun frenchButtonsAreGuarded() {
        for (l in listOf("Envoyer", "ENVOYER", "Appeler", "Répondre", "Publier", "Partager", "Appel vidéo")) assertEquals(l, Risk.SEND, SensitiveActions.risk(l))
        for (l in listOf("Payer", "Payer 12,50 €", "Acheter", "Passer la commande", "Supprimer", "Désinstaller", "Réinitialiser", "Effacer les données",
            "Forcer l'arrêt", "Autoriser", "Installer", "Se déconnecter", "Désactiver", "Delete", "Uninstall", "Allow", "Pay now")) assertEquals(l, Risk.CRITICAL, SensitiveActions.risk(l))
        for (l in listOf("", "Appels", "Messages", "Rechercher", "Paramètres", "Wi-Fi", "Luminosité", "Annuler", "Messages supprimés", "Installées", "Envoyés", "Paiement refusé"))
            assertEquals(l, Risk.NONE, SensitiveActions.risk(l))
    }

    @Test fun criticalActionsNeedMoreThanYes() {
        for (a in listOf("Oui", "oui vas-y", "d'accord", "envoie", "Oui, je confirme.")) assertTrue(a, SensitiveActions.isYes(a))
        for (a in listOf("non", "oui mais attends", "peut-être", "non je confirme pas", "euh", "je ne confirme pas")) {
            assertFalse(a, SensitiveActions.isYes(a)); assertFalse(a, SensitiveActions.isExplicitYes(a))
        }
        for (a in listOf("Oui, je confirme", "oui confirmé", "je confirme", "yes, I confirm")) assertTrue(a, SensitiveActions.isExplicitYes(a))
        for (a in listOf(null, "", "oui", "ok", "vas-y", "yes")) assertFalse(a.toString(), SensitiveActions.isExplicitYes(a))
    }

    @Test fun banksAreProtected() {
        for (a in listOf("fr.creditagricole.androidapp", "net.bnpparibas.mescomptes", "com.boursorama.android.clients", "com.revolut.revolut",
            "com.paypal.android.p2pmobile", "com.google.android.apps.walletnfcrel", "com.x8bit.bitwarden")) assertTrue(a, ProtectedApps.isProtected(a))
        for (a in listOf(null, "com.android.settings", "com.whatsapp", "com.google.android.youtube", "com.waze", "com.android.systemui", "com.miui.home"))
            assertFalse(a.toString(), ProtectedApps.isProtected(a))
    }

    @Test fun appsAndContactsMatchWithAccents() {
        val apps = listOf(AppEntry("Météo", "com.miui.weather2"), AppEntry("Sécurité", "com.miui.securitycenter"))
        assertEquals("com.miui.weather2", AppMatcher.match("météo", apps).app?.packageName)
        assertEquals("com.miui.weather2", AppMatcher.match("meteo", apps).app?.packageName)
        val people = listOf(ContactEntry(1, "Maman", listOf(PhoneNumber("1", "mobile"))), ContactEntry(2, "Jean-No", listOf(PhoneNumber("2", "mobile"))),
            ContactEntry(3, "Hélène Martin", listOf(PhoneNumber("3", "mobile"))))
        assertEquals(1L, ContactMatcher.find("mère", people).single?.id)
        assertEquals(2L, ContactMatcher.find("jean no", people).single?.id)
        assertEquals(3L, ContactMatcher.find("helene", people).single?.id)
    }

    @Test fun speaksFrench() {
        val t = FrenchSpeech::translate
        assertEquals("J'ai ouvert Waze.", t("Opened Waze."))
        assertEquals("Il est 19 heures 3.", t("It's 7:03 PM."))
        assertEquals("Il est 0 heures 30.", t("It's 12:30 AM."))
        assertEquals("Réveil demandé pour 7 heures 30.", t("I've asked your clock app to set an alarm for 7:30 AM."))
        assertEquals("On est le mardi 15 décembre.", t("Today is mardi, 15 décembre."))
        assertEquals("J'appelle Maman au 06 12 ?", t("Call Maman, mobile at 06 12?"))
        assertEquals("Batterie à 64 %, en charge.", t("Battery is at 64 percent and charging."))
        assertEquals("Minuteur de 10 minutes demandé.", t("I've asked your clock app to start a 10 minute timer."))
        assertEquals("C'est fait, le Wi-Fi est activé.", t("C'est fait, le Wi-Fi est activé."))
        assertEquals("Opened Waze.", FrenchSpeech.forLanguage("Opened Waze.", "en"))
    }

    @Test fun languageSettings() {
        assertEquals("fr-FR", ReplyLanguage.recognizerTag("fr", Locale.US))
        assertEquals("fr-CA", ReplyLanguage.recognizerTag("fr", Locale("fr", "CA")))
        assertEquals("fr-FR", ReplyLanguage.voiceTag("fr", Locale.FRANCE))
        assertTrue(ReplyLanguage.instruction("fr").contains("answer in natural, short spoken French"))
    }
}
