package ru.nto.guestmanagement.mobile.task.a3

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import ru.nto.guestmanagement.mobile.data.PassRepository
import ru.nto.guestmanagement.mobile.model.PassData
import ru.nto.guestmanagement.mobile.model.PassScreenState

private const val DEFAULT_ERROR_MESSAGE = "Не удалось загрузить пропуск"

/** A3. Логика загрузки и обновления данных пропуска. */
class PassLoadController(
    private val repository: PassRepository,
    private val scope: CoroutineScope,
) {
    private val mutableState = MutableStateFlow<PassScreenState>(PassScreenState.InitialLoading)
    val state: StateFlow<PassScreenState> = mutableState

    private var requestInFlight = false
    private var startCalled = false

    fun start() {
        if (startCalled) return
        startCalled = true
        beginInitialLoad()
    }

    fun refresh() {
        if (requestInFlight) return
        val current = mutableState.value as? PassScreenState.Content ?: return

        requestInFlight = true
        mutableState.value = current.copy(isRefreshing = true)
        scope.launch {
            val result = loadSafely()
            mutableState.value = result.fold(
                onSuccess = { data ->
                    PassScreenState.Content(data = data, isRefreshing = false, isOffline = false)
                },
                onFailure = {
                    current.copy(isRefreshing = false, isOffline = true)
                },
            )
            requestInFlight = false
        }
    }

    fun retry() {
        if (mutableState.value !is PassScreenState.InitialError) return
        beginInitialLoad()
    }

    private fun beginInitialLoad() {
        if (requestInFlight) return

        requestInFlight = true
        mutableState.value = PassScreenState.InitialLoading
        scope.launch {
            val result = loadSafely()
            mutableState.value = result.fold(
                onSuccess = { data ->
                    PassScreenState.Content(data = data, isRefreshing = false, isOffline = false)
                },
                onFailure = { error ->
                    PassScreenState.InitialError(errorMessage(error))
                },
            )
            requestInFlight = false
        }
    }

    private suspend fun loadSafely(): Result<PassData> = try {
        repository.load()
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (error: Throwable) {
        Result.failure(error)
    }

    private fun errorMessage(error: Throwable): String =
        error.message?.takeIf { it.isNotBlank() } ?: DEFAULT_ERROR_MESSAGE
}
