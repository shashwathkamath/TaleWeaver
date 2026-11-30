package com.taleweaver.app.home.search.presentation

import android.content.Context
import android.location.Location
import androidx.lifecycle.viewModelScope
import com.google.common.truth.Truth.assertThat
import com.taleweaver.app.core.util.ApiResult
import com.taleweaver.app.core.util.Strings
import com.taleweaver.app.genres.domain.model.Genre
import com.taleweaver.app.genres.domain.usecase.GetGenresUseCase
import com.taleweaver.app.genres.domain.usecase.SyncGenresUseCase
import com.taleweaver.app.home.feed.domain.model.Listing
import com.taleweaver.app.home.search.domain.model.SearchResult
import com.taleweaver.app.home.search.domain.usecase.GetNearByBooksUseCase
import com.taleweaver.app.home.search.util.LocationFacade
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    @Test
    fun `initial nearby search can be retried after a DNS failure`() = runTest {
        val context = mock<Context>()
        val location = mock<Location>()
        val locationFacade = mock<LocationFacade>()
        val getGenres = mock<GetGenresUseCase>()
        val syncGenres = mock<SyncGenresUseCase>()
        val getNearbyBooks = mock<GetNearByBooksUseCase>()
        val genres = MutableStateFlow<List<Genre>>(emptyList())
        val failure = CompletableDeferred<Unit>()
        val response = CompletableDeferred<SearchResult>()
        lateinit var deliverLocation: (Location) -> Unit

        whenever(locationFacade.hasLocationPermission).thenReturn(MutableStateFlow(true))
        doAnswer { invocation ->
            deliverLocation = invocation.getArgument(1)
        }.whenever(locationFacade).getLastKnownLocation(any(), any(), any())
        whenever(getGenres()).thenReturn(genres)
        whenever(syncGenres()).thenReturn(ApiResult.Success(Unit))
        whenever(getNearbyBooks(any(), any(), any(), any(), any(), any())).thenReturn(
            flow {
                emit(ApiResult.Loading())
                failure.await()
                emit(ApiResult.Error(Strings.Errors.SEARCH_UNREACHABLE))
            },
            flow {
                emit(ApiResult.Loading())
                emit(ApiResult.Success(response.await()))
            }
        )

        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val viewModel = SearchViewModel(locationFacade, getNearbyBooks, getGenres, syncGenres, context)
        try {
            runCurrent()
            assertThat(viewModel.uiState.value).isEqualTo(SearchScreenState.Loading)

            val fantasy = Genre(id = "fantasy", displayName = "Fantasy")
            genres.value = listOf(fantasy)
            runCurrent()
            assertThat(viewModel.uiState.value).isEqualTo(SearchScreenState.Loading)

            deliverLocation(location)
            runCurrent()
            val searching = viewModel.uiState.value as SearchScreenState.Success
            assertThat(searching.isSearching).isTrue()

            failure.complete(Unit)
            runCurrent()
            val failed = viewModel.uiState.value as SearchScreenState.Error
            assertThat(failed.message).isEqualTo(Strings.Errors.SEARCH_UNREACHABLE)

            viewModel.onEvent(SearchEvent.OnSearch("fantasy"))
            runCurrent()
            val retrying = viewModel.uiState.value as SearchScreenState.Success
            assertThat(retrying.isSearching).isTrue()
            assertThat(retrying.query).isEqualTo("fantasy")

            val listing = Listing(id = "nearby-book", title = "A nearby book")
            response.complete(SearchResult(listOf(listing), hasMorePages = false, totalHits = 1))
            runCurrent()
            val loaded = viewModel.uiState.value as SearchScreenState.Success
            assertThat(loaded.listings).containsExactly(listing)
            assertThat(loaded.availableGenres).containsExactly(fantasy)
            assertThat(loaded.isSearching).isFalse()
        } finally {
            viewModel.viewModelScope.cancel()
            runCurrent()
            Dispatchers.resetMain()
        }
    }
}
