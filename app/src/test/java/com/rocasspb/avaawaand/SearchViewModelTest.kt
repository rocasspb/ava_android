package com.rocasspb.avaawaand

import com.rocasspb.avaawaand.data.GeocodingRepository
import com.rocasspb.avaawaand.data.PlaceResult
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private fun place(name: String) = PlaceResult(name, name, "", 47.0, 11.0)

    private class FakeGeocodingRepository : GeocodingRepository {
        val queries = mutableListOf<String>()
        var proximities = mutableListOf<Pair<Double?, Double?>>()
        var handler: suspend (String) -> List<PlaceResult> = { emptyList() }
        override suspend fun search(
            query: String, language: String, proximityLat: Double?, proximityLon: Double?
        ): List<PlaceResult> {
            queries += query
            proximities += proximityLat to proximityLon
            return handler(query)
        }
    }

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun vm(repo: GeocodingRepository) =
        SearchViewModel(repo, "en", ioDispatcher = dispatcher, debounceMs = 250)

    @Test
    fun debouncesAndOnlySearchesTheLatestQuery() = runTest(dispatcher) {
        val repo = FakeGeocodingRepository().apply { handler = { listOf(place("Innsbruck")) } }
        val vm = vm(repo)

        vm.onQueryChange("In")
        advanceTimeBy(100)
        vm.onQueryChange("Inn")
        advanceTimeBy(100)
        vm.onQueryChange("Innsb")
        advanceUntilIdle()

        assertEquals(listOf("Innsb"), repo.queries)
        assertEquals(SearchUiState.Results(listOf(place("Innsbruck"))), vm.state.value)
    }

    @Test
    fun shortOrBlankQueryIsIdleWithoutSearching() = runTest(dispatcher) {
        val repo = FakeGeocodingRepository()
        val vm = vm(repo)

        vm.onQueryChange("a")
        advanceUntilIdle()
        assertEquals(SearchUiState.Idle, vm.state.value)

        vm.onQueryChange("   ")
        advanceUntilIdle()
        assertEquals(SearchUiState.Idle, vm.state.value)
        assertEquals(emptyList<String>(), repo.queries)
    }

    @Test
    fun clearingTheQueryCancelsAPendingSearch() = runTest(dispatcher) {
        val repo = FakeGeocodingRepository().apply { handler = { listOf(place("X")) } }
        val vm = vm(repo)

        vm.onQueryChange("Inns")
        advanceTimeBy(100)
        vm.onQueryChange("")
        advanceUntilIdle()

        assertEquals(emptyList<String>(), repo.queries)
        assertEquals(SearchUiState.Idle, vm.state.value)
    }

    @Test
    fun emptyResultAndErrorStates() = runTest(dispatcher) {
        val repo = FakeGeocodingRepository()
        val vm = vm(repo)

        vm.onQueryChange("zzzz")
        advanceUntilIdle()
        assertEquals(SearchUiState.Empty, vm.state.value)

        repo.handler = { throw java.io.IOException("offline") }
        vm.onQueryChange("abcd")
        advanceUntilIdle()
        assertEquals(SearchUiState.Error, vm.state.value)
    }

    @Test
    fun staleResponseDoesNotOverwriteNewerQuery() = runTest(dispatcher) {
        val first = CompletableDeferred<List<PlaceResult>>()
        val repo = FakeGeocodingRepository().apply {
            handler = { q -> if (q == "first") first.await() else listOf(place("Second")) }
        }
        val vm = vm(repo)

        vm.onQueryChange("first")
        advanceTimeBy(300) // first request is in flight
        vm.onQueryChange("second")
        advanceUntilIdle()
        first.complete(listOf(place("First")))
        advanceUntilIdle()

        assertEquals(SearchUiState.Results(listOf(place("Second"))), vm.state.value)
    }

    @Test
    fun passesMapCenterAsProximity() = runTest(dispatcher) {
        val repo = FakeGeocodingRepository()
        val vm = vm(repo)
        vm.setProximity(47.26, 11.77)

        vm.onQueryChange("Inns")
        advanceUntilIdle()

        assertEquals(listOf<Pair<Double?, Double?>>(47.26 to 11.77), repo.proximities)
    }
}
