// com/timewise/app/TimeWiseApp.kt

package com.timewise.app

/**Crearemos una clase que nos permita preparar la infraestructura de la que depende toda la app
 * antes de que se cargue cualquier pantalla.*/

import android.app.Application
import android.content.Context
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.timewise.app.data.local.locale.AppLocaleManager
import com.timewise.app.data.local.locale.LocaleHelper
import com.timewise.app.domain.usecase.settings.GetUserPreferencesUseCase
import com.timewise.app.widget.worker.WidgetUpdateWorker
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject


@HiltAndroidApp
class TimeWiseApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var getuserPreferencesUseCase: GetUserPreferencesUseCase

    @Inject
    lateinit var appLocaleManager: AppLocaleManager

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    // Mismo wrap que en MainActivity, para que componentes que lean recursos desde
    // el contexto de la Application (no solo la Activity) respeten el idioma.
    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(LocaleHelper.wrap(base))
    }

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            val prefs = getuserPreferencesUseCase().first()
            appLocaleManager.applylanguage(prefs.language)
        }
        scheduleWidgetRefreshWork()
    }

    /**
     * Red de seguridad además del WidgetRefreshReceiver: refresca el widget cada
     * 30 min por si hay cambios de datos que no dependen del cambio de día (p. ej.
     * completar una tarea). ExistingPeriodicWorkPolicy.KEEP evita reprogramarlo -y
     * perder el ciclo en curso- cada vez que la app arranca; solo lo crea la
     * primera vez que se ejecuta este onCreate() tras instalar/actualizar la app.
     */
    private fun scheduleWidgetRefreshWork() {
        val request = PeriodicWorkRequestBuilder<WidgetUpdateWorker>(30, TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "widget_refresh_work",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    override  val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
}