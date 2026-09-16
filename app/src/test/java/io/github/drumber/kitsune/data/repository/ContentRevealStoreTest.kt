package io.github.drumber.kitsune.data.repository

import org.assertj.core.api.Assertions.assertThat
import org.junit.Test

class ContentRevealStoreTest {

    @Test
    fun `clear removes all reveal decisions`() {
        val store = ContentRevealStore()
        store.reveal("post-1")
        store.reveal("post-2")

        store.clear()

        assertThat(store.revealed.value).isEmpty()
    }
}
