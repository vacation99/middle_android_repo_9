import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import ru.yandex.loginapp.LoginScreenState
import ru.yandex.loginapp.LoginViewModel

private const val VALID_EMAIL = "email@mail.com"
private const val VALID_PASSWORD = "1234"
private const val NOT_VALID_EMAIL = "email"
private const val EMPTY_STRING = ""

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val testDispatcher: TestDispatcher = StandardTestDispatcher()

    private lateinit var viewModel: LoginViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = LoginViewModel()
    }

    @After
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `login with email and password empty`() = runTest {
        viewModel.login(EMPTY_STRING, EMPTY_STRING)
        Assert.assertEquals(LoginScreenState.EmptyFieldsError, viewModel.state.value)
    }

    @Test
    fun `login with email not valid`() = runTest {
        viewModel.login(NOT_VALID_EMAIL, VALID_PASSWORD)
        Assert.assertEquals(LoginScreenState.EmailValidationError, viewModel.state.value)
    }

    @Test
    fun `login start with loading state`() = runTest {
        viewModel.login(VALID_EMAIL, VALID_PASSWORD)
        testDispatcher.scheduler.runCurrent()
        Assert.assertEquals(LoginScreenState.Loading, viewModel.state.value)
    }

    @Test
    fun `login start with loading state then success state`() = runTest {
        viewModel.login(VALID_EMAIL, VALID_PASSWORD)
        testDispatcher.scheduler.advanceUntilIdle()
        Assert.assertEquals(LoginScreenState.Success, viewModel.state.value)
    }
}