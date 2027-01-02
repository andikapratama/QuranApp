package com.quranapp.android.locale

import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.onboard_step_welcome_title
import org.jetbrains.compose.resources.InternalResourceApi
import org.jetbrains.compose.resources.LanguageQualifier
import org.jetbrains.compose.resources.Resource
import org.jetbrains.compose.resources.ResourceItem
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(InternalResourceApi::class)
class ComposeResourceLocaleTest {

    @Test
    fun onboardingResourceIncludesBothModernIdAndLegacyAndroidInQualifiers() {
        val itemsGetter = Resource::class.java.getDeclaredMethod("getItems\$components_resources_library")
        @Suppress("UNCHECKED_CAST")
        val items = itemsGetter.invoke(Res.string.onboard_step_welcome_title) as Set<ResourceItem>

        val qualifiersGetter = ResourceItem::class.java.getDeclaredMethod("getQualifiers\$components_resources_library")
        val languages = items.flatMap { item ->
            @Suppress("UNCHECKED_CAST")
            (qualifiersGetter.invoke(item) as Set<Any>)
                .filterIsInstance<LanguageQualifier>()
                .map { it.language }
        }.toSet()

        assertTrue("Expected LanguageQualifier('id') in $languages", "id" in languages)
        assertTrue(
            "Expected legacy Android LanguageQualifier('in') in $languages",
            "in" in languages,
        )
    }

    @Test
    fun identifiesRtlLanguages() {
        assertTrue(isRtlLanguage("ar"))
        assertTrue(isRtlLanguage("ur"))
        assertTrue(isRtlLanguage("fa"))
        assertTrue(isRtlLanguage("ckb"))
        assertTrue(isRtlLanguage("sd"))
        assertFalse(isRtlLanguage("id"))
        assertFalse(isRtlLanguage("in"))
        assertFalse(isRtlLanguage("en"))
    }
}
