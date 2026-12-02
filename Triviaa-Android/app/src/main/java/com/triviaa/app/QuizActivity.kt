package com.triviaa.app

import android.app.Activity
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView

class QuizActivity : Activity() {
    private lateinit var ans: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz)
        ans = findViewById(R.id.ans)
        findViewById<Button>(R.id.check).setOnClickListener { check() }
        findViewById<Button>(R.id.prev).setOnClickListener { Trivia.prev(this); ans.setText(""); render() }
        findViewById<Button>(R.id.next).setOnClickListener { Trivia.next(this); ans.setText(""); render() }
        findViewById<Button>(R.id.show).setOnClickListener { Trivia.reveal(this); render() }
        ans.setOnEditorActionListener { _, id, _ ->
            if (id == EditorInfo.IME_ACTION_DONE) { check(); true } else false
        }
        render()
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun check() {
        val r = Trivia.submit(this, ans.text.toString())
        if (r == 1 || r == 2) ans.setText("")
        render()
    }

    private fun render() {
        val q = Trivia.current(this)
        val l = Trivia.lvl(Trivia.neurons(this))
        findViewById<TextView>(R.id.lvl).text = "Level ${l.l} · ${Trivia.rank(l.l)}   🔥 ${Trivia.streak(this)}"
        findViewById<ProgressBar>(R.id.bar).apply { max = l.n; progress = l.r }
        findViewById<TextView>(R.id.prog).text = "${l.r} / ${l.n} neurons to Level ${l.l + 1}  (total ${Trivia.neurons(this)} 🧠)"
        findViewById<TextView>(R.id.cat).text = q.cat.uppercase()
        findViewById<TextView>(R.id.q).text = q.q
        findViewById<TextView>(R.id.fb).text = Trivia.feedback(this)
        TriviaWidget.refresh(this)
    }
}
