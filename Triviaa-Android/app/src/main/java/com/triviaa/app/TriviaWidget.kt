package com.triviaa.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class TriviaWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        for (id in ids) mgr.updateAppWidget(id, build(context))
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            A_NEXT -> { Trivia.next(context); refresh(context) }
            A_PREV -> { Trivia.prev(context); refresh(context) }
            A_SHOW -> { Trivia.reveal(context); refresh(context) }
        }
    }

    companion object {
        const val A_NEXT = "com.triviaa.app.NEXT"
        const val A_PREV = "com.triviaa.app.PREV"
        const val A_SHOW = "com.triviaa.app.SHOW"

        fun refresh(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, TriviaWidget::class.java))
            for (id in ids) mgr.updateAppWidget(id, build(context))
        }

        private fun bc(context: Context, action: String, req: Int): PendingIntent =
            PendingIntent.getBroadcast(
                context, req,
                Intent(context, TriviaWidget::class.java).setAction(action),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

        private fun build(context: Context): RemoteViews {
            val v = RemoteViews(context.packageName, R.layout.widget)
            val q = Trivia.current(context)
            val l = Trivia.lvl(Trivia.neurons(context))
            v.setTextViewText(R.id.w_lvl, "Lvl ${l.l} ${Trivia.rank(l.l)} · ${l.r}/${l.n} 🧠 · streak ${Trivia.streak(context)}")
            v.setProgressBar(R.id.w_bar, l.n, l.r, false)
            v.setTextViewText(R.id.w_cat, q.cat.uppercase())
            v.setTextViewText(R.id.w_q, q.q)
            v.setTextViewText(R.id.w_fb, Trivia.feedback(context))
            val open = PendingIntent.getActivity(
                context, 10, Intent(context, QuizActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            v.setOnClickPendingIntent(R.id.w_type, open)
            v.setOnClickPendingIntent(R.id.w_q, open)
            v.setOnClickPendingIntent(R.id.w_prev, bc(context, A_PREV, 1))
            v.setOnClickPendingIntent(R.id.w_show, bc(context, A_SHOW, 2))
            v.setOnClickPendingIntent(R.id.w_next, bc(context, A_NEXT, 3))
            return v
        }
    }
}
