// com/timewise/app/widget/receiver/WidgetRefreshReceiver.kt

package com.timewise.app.widget.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.timewise.app.domain.repository.WidgetUpdater
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Escucha los broadcasts del sistema ACTION_DATE_CHANGED (cambio de día) y
 * ACTION_TIMEZONE_CHANGED (viaje entre zonas horarias, que también puede alterar
 * qué tareas caen "hoy"). Cuando cualquiera de los dos ocurre, fuerza un refresco
 * inmediato del widget en vez de esperar al siguiente ciclo del WidgetUpdateWorker.
 *
 * onReceive no es suspend y Android mata el proceso poco después de que retorne,
 * así que se usa goAsync() para obtener más margen y lanzar la corrutina que llama
 * a refreshWidget() sin que el sistema corte la ejecución a mitad.
 */
@AndroidEntryPoint
class WidgetRefreshReceiver : BroadcastReceiver() {

    @Inject
    lateinit var widgetUpdater: WidgetUpdater

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_DATE_CHANGED &&
            intent.action != Intent.ACTION_TIMEZONE_CHANGED
        ) {
            return
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                widgetUpdater.refreshWidget()
            } finally {
                pendingResult.finish()
            }
        }
    }
}