package io.github.drumber.kitsune.data.source.network.group

import androidx.paging.PagingSource
import io.github.drumber.kitsune.data.common.Filter
import io.github.drumber.kitsune.data.source.network.PageData
import io.github.drumber.kitsune.data.source.network.group.model.NetworkGroup
import io.github.drumber.kitsune.data.source.network.group.model.NetworkGroupMember
import io.github.drumber.kitsune.testutils.onSuspend
import kotlinx.coroutines.test.runTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock

class FollowedGroupsPagingDataSourceTest {

    private fun pageData(
        data: List<NetworkGroupMember>,
        prev: Int? = null,
        next: Int? = null
    ) = PageData(data = data, first = null, last = null, prev = prev, next = next)

    private fun member(id: String, name: String) = NetworkGroupMember(
        id = id,
        group = NetworkGroup(id = id, name = name)
    )

    @Test
    fun `query walks pages until it finds a matching group`() = runTest {
        val dataSource = mock<GroupsNetworkDataSource> {
            onSuspend { getGroupMembers(any()) } doReturn
                pageData(listOf(member("1", "Other group")), next = 10) doReturn
                pageData(listOf(member("2", "Target group")), prev = 10)
        }
        val pagingSource = FollowedGroupsPagingDataSource(dataSource, Filter(), query = "target")

        val result = pagingSource.load(
            PagingSource.LoadParams.Refresh(key = null, loadSize = 10, placeholdersEnabled = false)
        ) as PagingSource.LoadResult.Page

        assertThat(result.data.map { it.group?.name }).containsExactly("Target group")
        assertThat(result.prevKey).isNull()
        assertThat(result.nextKey).isNull()
    }

    @Test
    fun `query returns an empty page after the final nonmatching page`() = runTest {
        val dataSource = mock<GroupsNetworkDataSource> {
            onSuspend { getGroupMembers(any()) } doReturn
                pageData(listOf(member("1", "Other group")))
        }
        val pagingSource = FollowedGroupsPagingDataSource(dataSource, Filter(), query = "target")

        val result = pagingSource.load(
            PagingSource.LoadParams.Refresh(key = null, loadSize = 10, placeholdersEnabled = false)
        ) as PagingSource.LoadResult.Page

        assertThat(result.data).isEmpty()
        assertThat(result.prevKey).isNull()
        assertThat(result.nextKey).isNull()
    }
}
