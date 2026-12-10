package cz.utb.meteodenik.prace

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import cz.utb.meteodenik.data.HistorieZdroj
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class HistorieWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted parametry: WorkerParameters,
    private val zdroj: HistorieZdroj
) : CoroutineWorker(appContext, parametry) {

    override suspend fun doWork(): Result {
        val nazevMesta = inputData.getString(KLIC_MESTO) ?: "Zlín"
        return try {
            val historie = zdroj.tydenniHistorie(nazevMesta)
            Log.i(TAG, "Historie načtena (pokus ${runAttemptCount + 1}), dny: ${historie.size}")
            Result.success(workDataOf(KLIC_POCET_DNU to historie.size))
        } catch (e: Exception) {
            if (runAttemptCount < 3) {
                Log.w(TAG, "Pokus ${runAttemptCount + 1} selhal, zkouším znovu: ${e.message}")
                Result.retry()
            } else {
                Log.e(TAG, "Pokus ${runAttemptCount + 1} selhal definitivně: ${e.message}")
                Result.failure(workDataOf(KLIC_CHYBA to (e.message ?: "Chyba načtení historie")))
            }
        }
    }

    companion object {
        const val TAG = "HistorieWorker"
        const val KLIC_MESTO = "mesto"
        const val KLIC_POCET_DNU = "pocetDnu"
        const val KLIC_CHYBA = "chyba"
    }
}
