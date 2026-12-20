package com.vald3nir.controleveicular.domain.workers

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/** Exibe a notificação de um lembrete agendado (vencimentos e manutenções). */
internal class LembreteWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    @SuppressLint("MissingPermission")
    override suspend fun doWork(): Result {
        val titulo = inputData.getString(CHAVE_TITULO) ?: return Result.failure()
        val texto = inputData.getString(CHAVE_TEXTO).orEmpty()
        val notificacaoId = inputData.getInt(CHAVE_NOTIFICACAO_ID, 0)

        val semPermissao = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        if (semPermissao) return Result.success()

        val gerenciador = NotificationManagerCompat.from(applicationContext)
        gerenciador.createNotificationChannel(
            NotificationChannelCompat.Builder(CANAL_ID, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName("Vencimentos e manutenções")
                .setDescription("Avisos de impostos, parcelas do financiamento e manutenções preventivas")
                .build(),
        )

        val intencaoAbrirApp = applicationContext.packageManager
            .getLaunchIntentForPackage(applicationContext.packageName)
            ?.let { PendingIntent.getActivity(applicationContext, 0, it, PendingIntent.FLAG_IMMUTABLE) }

        val notificacao = NotificationCompat.Builder(applicationContext, CANAL_ID)
            .setSmallIcon(com.vald3nir.toolkit.core.R.drawable.ic_notification)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(intencaoAbrirApp)
            .setAutoCancel(true)
            .build()

        gerenciador.notify(notificacaoId, notificacao)
        return Result.success()
    }

    companion object {
        const val CHAVE_TITULO = "titulo"
        const val CHAVE_TEXTO = "texto"
        const val CHAVE_NOTIFICACAO_ID = "notificacaoId"
        private const val CANAL_ID = "VencimentosManutencoes"
    }
}

/** Agenda e cancela lembretes usando o WorkManager (sobrevivem a reinícios do aparelho). */
@Singleton
internal class LembreteScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private val workManager: WorkManager get() = WorkManager.getInstance(context)

    /**
     * Agenda um aviso para um dia antes do [vencimento], às 9h.
     * Se esse horário já passou e o vencimento ainda não passou, avisa imediatamente.
     */
    fun agendarVencimento(
        nomeUnico: String,
        tags: List<String>,
        titulo: String,
        texto: String,
        vencimento: LocalDate,
    ) {
        if (vencimento.isBefore(LocalDate.now())) return

        val horarioAviso = vencimento.minusDays(1).atTime(HORA_DO_AVISO, 0)
        val atrasoMs = Duration.between(LocalDateTime.now(), horarioAviso).toMillis().coerceAtLeast(0)

        val requisicao = OneTimeWorkRequestBuilder<LembreteWorker>()
            .setInitialDelay(atrasoMs, TimeUnit.MILLISECONDS)
            .setInputData(
                workDataOf(
                    LembreteWorker.CHAVE_TITULO to titulo,
                    LembreteWorker.CHAVE_TEXTO to texto,
                    LembreteWorker.CHAVE_NOTIFICACAO_ID to nomeUnico.hashCode(),
                ),
            )
            .apply { tags.forEach { addTag(it) } }
            .build()

        workManager.enqueueUniqueWork(nomeUnico, ExistingWorkPolicy.REPLACE, requisicao)
    }

    fun cancelarPorNome(nomeUnico: String) {
        workManager.cancelUniqueWork(nomeUnico)
    }

    fun cancelarPorTag(tag: String) {
        workManager.cancelAllWorkByTag(tag)
    }

    companion object {
        private const val HORA_DO_AVISO = 9

        fun tagVeiculo(veiculoId: Long) = "veiculo_$veiculoId"
    }
}
