package com.example.task_3.ui.location

import com.example.task_3.domain.LocationRepository
import com.example.task_3.domain.SectionLocation
import com.example.task_3.ui.location.LocationUiState.Empty
import com.example.task_3.ui.location.LocationUiState.Error
import com.example.task_3.ui.location.LocationUiState.Loading
import com.example.task_3.ui.location.LocationUiState.Success
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LocationViewModelTest {
    private val repository = FakeLocationRepository()
    private lateinit var viewModel: LocationViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        viewModel = LocationViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun startsEmptyWithoutRequestingLocation() = runTest {
        runCurrent()

        assertEquals(Empty, viewModel.uiState.value)
        assertTrue(repository.queries.isEmpty())
    }

    @Test
    fun successfulSearchEmitsLoadingThenFoundLocation() = runTest {
        repository.result = Result.success(LOCATION)
        val states = observeStates()

        viewModel.search(QUERY)
        runCurrent()

        assertEquals(listOf(Empty, Loading, Success(LOCATION)), states)
    }

    @Test
    fun refreshRetriesSameQueryAfterNetworkErrorAndSucceeds() = runTest {
        repository.result = Result.failure(IOException())
        val states = observeStates()

        viewModel.search(QUERY)
        runCurrent()
        val networkError = Error(LocationError.NETWORK)
        assertEquals(networkError, viewModel.uiState.value)

        repository.result = Result.success(LOCATION)
        viewModel.refresh()
        runCurrent()

        assertEquals(listOf(QUERY, QUERY), repository.queries)
        assertEquals(listOf(Empty, Loading, networkError, Loading, Success(LOCATION)), states)
    }

    @Test
    fun missingLocationEmitsLoadingThenEmpty() = runTest {
        repository.result = Result.success(null)
        val states = observeStates()

        viewModel.search(QUERY)
        runCurrent()

        assertEquals(listOf(Empty, Loading, Empty), states)
    }

    private fun TestScope.observeStates(): List<LocationUiState> {
        val states = mutableListOf<LocationUiState>()
        // Collect immediately so StateFlow does not skip Loading when the fake returns at once.
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.toList(states)
        }
        return states
    }

    private class FakeLocationRepository : LocationRepository {
        val queries = mutableListOf<String>()
        var result: Result<SectionLocation?> = Result.success(null)

        override suspend fun findLocation(query: String): SectionLocation? {
            queries += query
            return result.getOrThrow()
        }
    }

    private companion object {
        const val QUERY = "Лиговский проспект, 50"
        val LOCATION = SectionLocation(QUERY, latitude = 59.9233814, longitude = 30.3622257)
    }
}
