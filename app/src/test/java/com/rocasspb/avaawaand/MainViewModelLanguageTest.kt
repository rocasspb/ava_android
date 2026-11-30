package com.rocasspb.avaawaand

import com.rocasspb.avaawaand.fakes.FakeGpxRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MainViewModelLanguageTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() = Dispatchers.setMain(testDispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(repo: FakeMainRepository, language: String) = MainViewModel(
        repo, FakeGpxRepository(),
        ioDispatcher = testDispatcher, defaultDispatcher = testDispatcher,
        initialLanguage = language
    )

    private fun MainViewModel.firstComment() = avalancheData.value.first().avalancheActivity?.comment

    @Test
    fun requestsBulletinsInTheInitialLanguage() = runTest(testDispatcher) {
        val repo = FakeMainRepository()
        val vm = viewModel(repo, "de")
        advanceUntilIdle()

        assertEquals(listOf("de"), repo.requestedLanguages)
        assertEquals("text-de", vm.firstComment())
    }

    @Test
    fun switchingLanguageRefetchesAndReplacesTheText() = runTest(testDispatcher) {
        val repo = FakeMainRepository()
        val vm = viewModel(repo, "en")
        advanceUntilIdle()
        assertEquals("text-en", vm.firstComment())

        vm.setLanguage("de")
        advanceUntilIdle()

        assertEquals(listOf("en", "de"), repo.requestedLanguages)
        assertEquals("text-de", vm.firstComment())
    }

    @Test
    fun settingTheSameLanguageDoesNotRefetch() = runTest(testDispatcher) {
        val repo = FakeMainRepository()
        val vm = viewModel(repo, "de")
        advanceUntilIdle()

        vm.setLanguage("de")
        advanceUntilIdle()

        assertEquals(listOf("de"), repo.requestedLanguages)
    }

    @Test
    fun cachedBulletinsAreKeptPerLanguage() = runTest(testDispatcher) {
        val repo = FakeMainRepository()
        viewModel(repo, "de")
        advanceUntilIdle()

        assertNotNull(repo.getPersistedAvalancheData("de"))
        // German text must never be served from the English cache
        assertNull(repo.getPersistedAvalancheData("en"))
    }
}
