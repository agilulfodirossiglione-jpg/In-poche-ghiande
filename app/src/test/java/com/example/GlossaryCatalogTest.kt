package com.example

import com.example.domain.GlossaryCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GlossaryCatalogTest {

  @Test
  fun glossaryTermsHaveUniqueIdsAndValidFields() {
    val terms = GlossaryCatalog.terms
    assertTrue("Expected at least 35 glossary terms", terms.size >= 35)

    val uniqueIds = terms.map { it.id }.toSet()
    assertEquals(terms.size, uniqueIds.size)

    terms.forEach { entry ->
      assertTrue(entry.term.isNotBlank())
      assertTrue(entry.shortTag.isNotBlank())
      assertTrue(entry.definition.isNotBlank())
      assertTrue(entry.unitNumber in 1..5)
    }
  }

  @Test
  fun glossaryCoversAllFiveUnitsAndIsSortedAlphabetically() {
    val unitsCovered = GlossaryCatalog.terms.map { it.unitNumber }.toSet()
    assertEquals(setOf(1, 2, 3, 4, 5), unitsCovered)

    val names = GlossaryCatalog.terms.map { it.term.lowercase() }
    assertEquals(names.sorted(), names)

    val withSquirrelAnalogy = GlossaryCatalog.terms.count { !it.squirrelAnalogy.isNullOrBlank() }
    assertTrue("Expected intuitive woodland analogies on core mechanism terms", withSquirrelAnalogy >= 20)
    assertTrue("Expected pure tax/math terms to stay crisp without forced metaphors", withSquirrelAnalogy < GlossaryCatalog.terms.size)
  }
}
