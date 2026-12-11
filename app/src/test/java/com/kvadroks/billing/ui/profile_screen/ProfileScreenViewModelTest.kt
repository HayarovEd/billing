package com.kvadroks.billing.ui.profile_screen

import com.kvadroks.billing.domain.model.UserData
import com.kvadroks.billing.domain.repository.AccountRepository
import com.kvadroks.billing.domain.repository.DataStoreRepository
import com.kvadroks.billing.domain.repository.HomeRepository
import com.kvadroks.billing.domain.repository.JwtRepository
import com.kvadroks.billing.domain.utils.DataError
import com.kvadroks.billing.domain.utils.ResultWork
import com.impuls.chat.domain.repository.DataStoreChatRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileScreenViewModelTest {

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `confirm email uses id returned by validate email`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))

        val accountRepository = mockk<AccountRepository>(relaxed = true)
        val dataStoreRepository = mockk<DataStoreRepository>()
        val jwtRepository = mockk<JwtRepository>()
        val homeRepository = mockk<HomeRepository>(relaxed = true)
        val dataStoreChatRepository = mockk<DataStoreChatRepository>(relaxed = true)

        coEvery { dataStoreRepository.getBearer() } returns flowOf("token")
        every { jwtRepository.decodeJwt("token") } returns UserData(
            userId = 1L,
            expired = Long.MAX_VALUE
        )
        coEvery { accountRepository.getClientAccount("token") } returns
                ResultWork.Error(DataError.Network.UNKNOWN)
        coEvery { accountRepository.getClientSharedPosts("token", null) } returns
                ResultWork.Success(emptyList())
        coEvery { accountRepository.validateClientEmail("token") } returns ResultWork.Success(42L)
        coEvery {
            accountRepository.confirmValidateClientEmail(
                token = "token",
                id = 42L,
                code = "1234"
            )
        } returns ResultWork.Success(true)

        val viewModel = ProfileScreenViewModel(
            accountRepository = accountRepository,
            dataStoreRepository = dataStoreRepository,
            jwtRepository = jwtRepository,
            homeRepository = homeRepository,
            dataStoreChatRepository = dataStoreChatRepository
        )

        // state is cold: подписка нужна, чтобы загрузился state и emailRet
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect { }
        }
        advanceUntilIdle()

        viewModel.onAction(ProfileScreenAction.ResentCodeEmail)
        advanceUntilIdle()

        viewModel.onAction(ProfileScreenAction.ConfirmEmail("1234"))
        advanceUntilIdle()

        coVerify(exactly = 1) {
            accountRepository.confirmValidateClientEmail(
                token = "token",
                id = 42L,
                code = "1234"
            )
        }
    }
}
