package com.triviaa.app

import android.content.Context
import kotlin.random.Random

data class Q(val cat: String, val q: String, val a: String, val alts: List<String>)

object Trivia {
    val QS = listOf(
        Q("Biology", "What organelle is known as the powerhouse of the cell?", "mitochondria", listOf("mitochondrion")),
        Q("Biology", "What molecule carries genetic information in most living things?", "DNA", listOf("deoxyribonucleic acid")),
        Q("Biology", "What is the largest organ of the human body?", "skin", listOf()),
        Q("Biology", "Which blood cells carry oxygen?", "red blood cells", listOf("red blood cell", "erythrocytes", "rbc")),
        Q("Biology", "What pigment makes plants green?", "chlorophyll", listOf()),
        Q("Space", "Which planet is known as the Red Planet?", "Mars", listOf()),
        Q("Space", "What is the closest star to Earth?", "the Sun", listOf("sun")),
        Q("Space", "Which is the largest planet in our solar system?", "Jupiter", listOf()),
        Q("Space", "What is the name of India's 2023 mission that landed near the Moon's south pole?", "Chandrayaan-3", listOf("chandrayaan 3", "chandrayaan3")),
        Q("Space", "What galaxy do we live in?", "Milky Way", listOf("the milky way")),
        Q("Physics", "What is the SI unit of force?", "newton", listOf("newtons", "N")),
        Q("Physics", "What is the speed of light in km/s, roughly?", "300000", listOf("3 lakh", "299792", "300,000")),
        Q("Physics", "Who proposed the theory of general relativity?", "Einstein", listOf("albert einstein")),
        Q("Physics", "What is the unit of electrical resistance?", "ohm", listOf("ohms")),
        Q("Chemistry", "What is the chemical symbol for gold?", "Au", listOf()),
        Q("Chemistry", "What gas do plants absorb from the air for photosynthesis?", "carbon dioxide", listOf("co2")),
        Q("Chemistry", "What is the pH of pure water?", "7", listOf("seven")),
        Q("Chemistry", "Which element has atomic number 1?", "hydrogen", listOf()),
        Q("Geography", "What is the capital of Australia?", "Canberra", listOf()),
        Q("Geography", "Which is the longest river in India by length within the country (Ganga system)?", "Ganga", listOf("ganges")),
        Q("Geography", "Which is the largest desert in the world (including polar)?", "Antarctica", listOf("antartica")),
        Q("Geography", "Mount Everest lies on the border of Nepal and which country?", "China", listOf("tibet")),
        Q("History", "Who was the first Prime Minister of India?", "Jawaharlal Nehru", listOf("nehru", "pandit nehru")),
        Q("History", "In which year did India gain independence?", "1947", listOf()),
        Q("History", "Which empire built the Colosseum?", "Roman", listOf("roman empire", "romans", "rome")),
        Q("History", "Who wrote the Indian national anthem?", "Rabindranath Tagore", listOf("tagore")),
        Q("Tech", "What does CPU stand for?", "central processing unit", listOf()),
        Q("Tech", "Who is considered the first computer programmer?", "Ada Lovelace", listOf("lovelace")),
        Q("Tech", "What does HTTP stand for?", "hypertext transfer protocol", listOf()),
        Q("Tech", "Which company created the Android operating system originally?", "Android Inc", listOf("android inc.", "android")),
        Q("Electrical", "What device steps voltage up or down in AC systems?", "transformer", listOf("transformers")),
        Q("Electrical", "Who formulated the law V = IR?", "Georg Ohm", listOf("ohm", "george ohm")),
        Q("Electrical", "What is the frequency of the power supply in India, in Hz?", "50", listOf("50 hz")),
        Q("Sports", "How many players are on a cricket team on the field?", "11", listOf("eleven")),
        Q("Sports", "Which country hosted the 2016 Summer Olympics?", "Brazil", listOf("rio", "rio de janeiro")),
        Q("Food", "Which spice is the most expensive by weight?", "saffron", listOf()),
        Q("Food", "What is the main ingredient of hummus?", "chickpeas", listOf("chickpea", "garbanzo beans", "chana")),
        Q("Language", "What is the most spoken native language in the world?", "Mandarin", listOf("mandarin chinese", "chinese")),
        Q("Art", "Who painted the Mona Lisa?", "Leonardo da Vinci", listOf("da vinci", "leonardo", "davinci")),
        Q("Nature", "What is the fastest land animal?", "cheetah", listOf("cheetahs")),
        Q("Nature", "Which is the largest mammal on Earth?", "blue whale", listOf("the blue whale")),
        Q("Math", "What is the value of pi to two decimal places?", "3.14", listOf("3.14159")),
        Q("Math", "What is the square root of 144?", "12", listOf("twelve")),
    )
    private val RANKS = listOf("Novice", "Curious", "Thinker", "Scholar", "Analyst", "Expert", "Master", "Grandmaster")

    class Lvl(val l: Int, val r: Int, val n: Int)

    fun need(n: Int) = 20 + 10 * (n - 1)
    fun lvl(t: Int): Lvl {
        var l = 1
        var r = t
        while (r >= need(l)) { r -= need(l); l++ }
        return Lvl(l, r, need(l))
    }
    fun rank(l: Int) = RANKS[minOf((l - 1) / 2, RANKS.size - 1)]

    private fun sp(c: Context) = c.getSharedPreferences("triviaa", Context.MODE_PRIVATE)
    fun neurons(c: Context) = sp(c).getInt("neurons", 0)
    fun streak(c: Context) = sp(c).getInt("streak", 0)
    fun feedback(c: Context) = sp(c).getString("fb", "") ?: ""

    private fun hist(c: Context): MutableList<Int> =
        (sp(c).getString("hist", "") ?: "").split(",").filter { it.isNotEmpty() }.map { it.toInt() }.toMutableList()
    private fun pos(c: Context) = sp(c).getInt("pos", -1)

    private fun curIdx(c: Context): Int {
        val h = hist(c)
        val p = pos(c)
        if (h.isEmpty() || p < 0 || p >= h.size) { next(c); return curIdx(c) }
        return h[p]
    }
    fun current(c: Context): Q = QS[curIdx(c)]

    fun next(c: Context) {
        val h = hist(c)
        var p = pos(c)
        if (p >= 0 && p < h.size - 1) {
            p++
        } else {
            var i: Int
            do { i = Random.nextInt(QS.size) } while (h.isNotEmpty() && h.last() == i && QS.size > 1)
            h.add(i)
            if (h.size > 50) h.removeAt(0)
            p = h.size - 1
        }
        sp(c).edit().putString("hist", h.joinToString(",")).putInt("pos", p).putString("fb", "").apply()
    }

    fun prev(c: Context) {
        val p = pos(c)
        if (p > 0) sp(c).edit().putInt("pos", p - 1).putString("fb", "").apply()
    }

    fun reveal(c: Context) {
        sp(c).edit().putInt("streak", 0).putString("fb", "💡 Answer: " + current(c).a).apply()
    }

    /** returns 0 = empty, 1 = correct, 2 = near miss, 3 = wrong */
    fun submit(c: Context, input: String): Int {
        val u = norm(input)
        if (u.isEmpty()) return 0
        val q = current(c)
        val r = judge(u, q)
        val s = sp(c)
        if (r == 3) {
            s.edit().putInt("streak", 0).putString("fb", "❌ Not quite. Try again or tap Answer.").apply()
            return 3
        }
        val st = s.getInt("streak", 0) + 1
        val key = curIdx(c).toString()
        val got = (s.getString("got", "") ?: "").split(",").filter { it.isNotEmpty() }.toMutableSet()
        var pts = 0
        if (!got.contains(key)) {
            pts = if (r == 1) 2 else 1
            if (st % 5 == 0) pts++
            got.add(key)
            if (got.size >= QS.size) got.clear()
        }
        val before = lvl(neurons(c)).l
        val total = neurons(c) + pts
        val after = lvl(total).l
        var msg = if (r == 1) "✅ Correct! " + q.a else "🟡 So close! Correct spelling: " + q.a
        msg += if (pts > 0) "  +$pts 🧠" else "  (already earned)"
        if (after > before) msg += "\n🎉 Level $after reached!"
        s.edit().putInt("streak", st).putInt("neurons", total).putString("got", got.joinToString(",")).putString("fb", msg).apply()
        return r
    }

    private fun norm(s: String) = s.lowercase()
        .replace(Regex("[^a-z0-9. ]"), "")
        .replace(Regex("\\b(the|a|an)\\b"), " ")
        .replace(Regex("\\s+"), " ").trim()

    private fun judge(u: String, q: Q): Int {
        val all = (listOf(q.a) + q.alts).map { norm(it) }
        if (all.contains(u)) return 1
        var best = Int.MAX_VALUE
        for (a in all) {
            if (a.length <= 3 || a.all { it.isDigit() || it == ' ' || it == '.' }) continue
            best = minOf(best, lev(u, a))
            if (u.length > 3 && a.contains(u) && u.length >= a.length * 0.6) best = minOf(best, 1)
        }
        val t = norm(q.a).length
        val lim = if (t > 10) 3 else if (t > 5) 2 else 1
        return if (best <= lim) 2 else 3
    }

    private fun lev(a: String, b: String): Int {
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        var p = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            val c = IntArray(b.length + 1)
            c[0] = i
            for (j in 1..b.length) {
                c[j] = minOf(p[j] + 1, c[j - 1] + 1, p[j - 1] + if (a[i - 1] == b[j - 1]) 0 else 1)
            }
            p = c
        }
        return p[b.length]
    }
}
