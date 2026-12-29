package com.avano.science

import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class ScienceLibraryTest {

    @Test
    fun articlesAreWellFormed() {
        assertTrue(ScienceLibrary.articles.size >= 8)
        val ids = ScienceLibrary.articles.map { it.id }
        assertTrue("ids must be unique", ids.size == ids.toSet().size)
        ScienceLibrary.articles.forEach { a ->
            assertTrue(a.title.isNotBlank())
            assertTrue(a.summary.isNotBlank())
            assertTrue(a.sections.isNotEmpty())
            assertTrue("article ${a.id} must cite sources", a.references.isNotEmpty())
            a.sections.forEach { s ->
                assertTrue(s.heading.isNotBlank())
                assertTrue(s.body.isNotBlank())
            }
        }
    }

    @Test
    fun byIdReturnsMatchingArticle() {
        val first = ScienceLibrary.articles.first()
        assertSame(first, ScienceLibrary.byId(first.id))
        assertNull(ScienceLibrary.byId("no-such-id"))
    }

    @Test
    fun phonationArticleHasVisualizer() {
        val a = ScienceLibrary.byId("phonation-mechanism")
        assertTrue(a != null && a.showVisualizer)
    }
}
