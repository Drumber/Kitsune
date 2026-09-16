package io.github.drumber.kitsune.data.repository

import io.github.drumber.kitsune.data.common.Filter
import io.github.drumber.kitsune.data.presentation.model.report.ReportTarget
import io.github.drumber.kitsune.data.source.local.user.model.LocalUser
import io.github.drumber.kitsune.data.source.network.report.ReportNetworkDataSource
import io.github.drumber.kitsune.testutils.onSuspend
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.verify

class ReportRepositoryTest {

    @Test
    fun `media reaction reports use the API type name`() = runTest {
        val userRepository = mock<UserRepository> {
            on { localUser } doReturn MutableStateFlow(LocalUser.empty("user-1"))
        }
        val networkDataSource = mock<ReportNetworkDataSource> {
            onSuspend { getReports(any()) } doReturn emptyList()
        }
        val repository = ReportRepository(networkDataSource, userRepository)

        repository.hasAlreadyReported("reaction-1", ReportTarget.MEDIA_REACTION)

        val filterCaptor = argumentCaptor<Filter>()
        verify(networkDataSource).getReports(filterCaptor.capture())
        assertThat(filterCaptor.firstValue.options["filter[naughty_type]"]).isEqualTo("MediaReaction")
    }
}
