package io.github.drumber.kitsune.data.repository

import io.github.drumber.kitsune.data.source.local.user.model.LocalUser
import io.github.drumber.kitsune.data.source.network.notification.NotificationNetworkDataSource
import io.github.drumber.kitsune.testutils.onSuspend
import io.github.drumber.kitsune.testutils.useMockedAndroidLogger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import java.util.concurrent.atomic.AtomicInteger

class NotificationRepositoryTest {

    @Test
    fun `clearUserState resets the cached unseen count`() = runTest {
        val userFlow = MutableStateFlow(LocalUser.empty("user-1"))
        val userRepository = mock<UserRepository> {
            on { localUser } doReturn userFlow
        }
        val networkDataSource = mock<NotificationNetworkDataSource> {
            onSuspend { getUnseenNotificationsCount(any()) } doReturn 3
        }
        val repository = NotificationRepository(networkDataSource, userRepository)

        repository.updateUnseenNotificationsCount()
        assertThat(repository.unseenNotificationsCount.value).isEqualTo(3)

        repository.clearUserState()

        assertThat(repository.unseenNotificationsCount.value).isNull()
    }

    @Test
    fun `failed count refresh is retried on the next update`() = runTest {
        val userRepository = mock<UserRepository> {
            on { localUser } doReturn MutableStateFlow(LocalUser.empty("user-1"))
        }
        val attempts = AtomicInteger()
        val networkDataSource = mock<NotificationNetworkDataSource> {
            onSuspend { getUnseenNotificationsCount(any()) } doAnswer {
                if (attempts.incrementAndGet() == 1) {
                    throw IllegalStateException("temporary failure")
                }
                4
            }
        }
        val repository = NotificationRepository(networkDataSource, userRepository)

        useMockedAndroidLogger {
            repository.updateUnseenNotificationsCount()
            repository.updateUnseenNotificationsCount()
        }

        assertThat(attempts.get()).isEqualTo(2)
        assertThat(repository.unseenNotificationsCount.value).isEqualTo(4)
    }
}
