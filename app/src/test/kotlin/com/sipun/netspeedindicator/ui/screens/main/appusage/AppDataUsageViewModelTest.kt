package com.sipun.netspeedindicator.ui.screens.main.appusage

import com.sipun.netspeedindicator.MainDispatcherRule
import com.sipun.netspeedindicator.domain.model.AppDataUsage
import com.sipun.netspeedindicator.domain.repository.AppDataUsageRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class AppDataUsageViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `this month period queries from first day of current month`() = runTest {
        var capturedStartMillis = -1L
        val repository = object : AppDataUsageRepository {
            override suspend fun getAppDataUsage(startMillis: Long, endMillis: Long): List<AppDataUsage> {
                capturedStartMillis = startMillis
                return emptyList()
            }

            override fun hasUsageAccess(): Boolean = true
        }
        val viewModel = AppDataUsageViewModel(repository)
        advanceUntilIdle()

        viewModel.setPeriod(AppUsagePeriod.MONTH)
        advanceUntilIdle()

        val queriedDate = Instant.ofEpochMilli(capturedStartMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
        assertEquals(LocalDate.now().withDayOfMonth(1), queriedDate)
    }

    @Test
    fun `rapid period switch cancels stale result`() = runTest {
        val todayDeferred = CompletableDeferred<List<AppDataUsage>>()
        val weekResult = listOf(AppDataUsage(2, "pkg.week", "Week App", 200L, 100L, 100L, 150L, 50L))
        var callCount = 0
        val repository = object : AppDataUsageRepository {
            override suspend fun getAppDataUsage(startMillis: Long, endMillis: Long): List<AppDataUsage> {
                callCount++
                return if (callCount == 1) todayDeferred.await() else weekResult
            }

            override fun hasUsageAccess(): Boolean = true
        }

        val viewModel = AppDataUsageViewModel(repository)
        viewModel.setPeriod(AppUsagePeriod.WEEK)
        advanceUntilIdle()

        assertEquals(AppUsagePeriod.WEEK, viewModel.uiState.value.period)
        assertEquals(weekResult, viewModel.uiState.value.apps)

        todayDeferred.complete(listOf(AppDataUsage(1, "pkg.today", "Today App", 50L, 25L, 25L, 40L, 10L)))
        advanceUntilIdle()

        assertEquals(weekResult, viewModel.uiState.value.apps)
    }

    @Test
    fun `background refresh keeps existing apps without skeleton flash`() = runTest {
        val initialApps = listOf(AppDataUsage(1, "pkg.a", "App A", 100L, 60L, 40L, 80L, 20L))
        val repository = object : AppDataUsageRepository {
            override suspend fun getAppDataUsage(startMillis: Long, endMillis: Long): List<AppDataUsage> = initialApps
            override fun hasUsageAccess(): Boolean = true
        }
        val viewModel = AppDataUsageViewModel(repository)
        advanceUntilIdle()
        assertEquals(initialApps, viewModel.uiState.value.apps)

        viewModel.refresh()
        assertEquals(false, viewModel.uiState.value.isLoading)
        advanceUntilIdle()
        assertEquals(initialApps, viewModel.uiState.value.apps)
    }
}
