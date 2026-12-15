package com.jarvis.assistant.french

import java.text.Normalizer

/** Puts spoken French into a plain form (no accents, apostrophes or capitals) that commands are matched against. */
object FrenchText {
    private val MARKS = Regex("[\\u0300-\\u036F]")
    private val JOINERS = Regex("['’`\\-]")
    private val OTHER = Regex("[^\\p{L}\\p{N}:+,%]")

    /** "é" -> "e". Only Latin accents go: Hindi vowel signs are left alone. */
    fun stripAccents(s: String): String =
        Normalizer.normalize(Normalizer.normalize(s, Normalizer.Form.NFD).replace(MARKS, ""), Normalizer.Form.NFC)

    /** Words in lower case with accents kept, so a name or a search can be given back as it was said. */
    private fun words(raw: String): List<String> = Normalizer.normalize(raw, Normalizer.Form.NFC).lowercase()
        .replace("œ", "oe").replace("æ", "ae")
        .replace(JOINERS, " ").replace(Regex(",(?!\\d)"), " , ").replace("%", " % ").replace(OTHER, " ")
        .split(' ').filter { it.isNotEmpty() }

    /** Accent-free, lower case, single spaces, no punctuation. */
    fun normalize(raw: String): String = words(raw).filter { it != "," }.joinToString(" ") { stripAccents(it) }

    private val POLITE_START = listOf(
        "est ce que tu peux", "est ce que tu pourrais", "tu peux", "peux tu", "pourrais tu", "tu pourrais", "je veux que tu",
        "je voudrais que tu", "j aimerais que tu", "s il te plait", "s il vous plait", "stp", "hey", "he", "ok", "okay", "jarvis", "dis",
        "alors", "bon", "euh", "maintenant",
    ).map { it.split(' ') }
    private val POLITE_END = listOf("s il te plait", "s il vous plait", "stp", "merci", "maintenant", "tout de suite", "jarvis")
        .map { it.split(' ') }

    /** The same sentence twice, word for word: [plain] to match against, [spoken] to read names from. */
    class Phrase(private val spoken: List<String>) {
        private val plainWords = spoken.map { stripAccents(it) }
        val plain = plainWords.joinToString(" ")
        val size get() = spoken.size

        /** The accented words behind characters [range] of [plain]. */
        fun original(range: IntRange): String {
            val out = mutableListOf<String>()
            var at = 0
            for ((i, w) in plainWords.withIndex()) {
                if (at >= range.first && at + w.length - 1 <= range.last) out += spoken[i]
                at += w.length + 1
            }
            return out.joinToString(" ")
        }
    }

    /** [raw] without politeness around it. Commas stay as words of their own, because they can separate steps. */
    fun phrase(raw: String): Phrase {
        var ws = words(raw)
        fun plainStart(p: List<String>) = ws.size > p.size && ws.take(p.size).map { stripAccents(it) } == p
        fun plainEnd(p: List<String>) = ws.size > p.size && ws.takeLast(p.size).map { stripAccents(it) } == p
        while (true) {
            if (ws.firstOrNull() == ",") { ws = ws.drop(1); continue }
            if (ws.lastOrNull() == ",") { ws = ws.dropLast(1); continue }
            val start = POLITE_START.firstOrNull(::plainStart)
            if (start != null) { ws = ws.drop(start.size); continue }
            val end = POLITE_END.firstOrNull(::plainEnd) ?: break
            ws = ws.dropLast(end.size)
        }
        return Phrase(ws)
    }
}
