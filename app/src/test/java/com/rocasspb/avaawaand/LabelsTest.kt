package com.rocasspb.avaawaand

import android.content.Context
import org.robolectric.RuntimeEnvironment
import com.rocasspb.avaawaand.utils.AppLanguage
import com.rocasspb.avaawaand.utils.AvalancheConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Codes from the bulletin data are logic keys; only their display labels are localized. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LabelsTest {

    private val problemTypes = listOf(
        "new_snow", "wind_slab", "persistent_weak_layers", "gliding_snow",
        "wet_snow", "cornices", "no_distinct_avalanche_problem"
    )

    @Test
    fun everyDangerCodeUsedByLogicHasALabel() {
        AvalancheConfig.DANGER_LEVEL_VALUES.keys.forEach { code ->
            assertNotNull("No label for danger code '$code'", dangerLabelRes(code))
        }
    }

    @Test
    fun everyProblemTypeAndAspectIdHasALabel() {
        problemTypes.forEach { assertNotNull("No label for problem '$it'", problemLabelRes(it)) }
        ASPECT_SECTORS.forEach { assertNotNull("No label for aspect '${it.id}'", aspectLabelRes(it.id)) }
    }

    @Test
    fun displayFormsOfCodesResolveToTheSameLabel() {
        assertEquals(problemLabelRes("wind_slab"), problemLabelRes("Wind Slab"))
        assertEquals(problemLabelRes("wind_slab"), problemLabelRes("wind slab"))
        assertEquals(dangerLabelRes("very_high"), dangerLabelRes("Very High"))
        assertEquals(dangerLabelRes("considerable"), dangerLabelRes("3"))
    }

    @Test
    fun unknownCodesHaveNoLabelAndAreHumanized() {
        assertNull(dangerLabelRes("extreme_x"))
        assertNull(problemLabelRes("some_new_problem"))
        assertNull(aspectLabelRes("XX"))
        assertEquals("Some New Problem", humanizeCode("some_new_problem"))
    }

    @Test
    @Config(qualifiers = "de")
    fun germanLabels() {
        val ctx = RuntimeEnvironment.getApplication() as Context
        assertEquals("Sehr groß", ctx.getString(dangerLabelRes("very_high")!!))
        assertEquals("Erheblich", ctx.getString(dangerLabelRes("considerable")!!))
        assertEquals("Triebschnee", ctx.getString(problemLabelRes("wind_slab")!!))
        assertEquals("Altschnee", ctx.getString(problemLabelRes("persistent_weak_layers")!!))
        assertEquals("NO", ctx.getString(aspectLabelRes("NE")!!))
        assertEquals("O", ctx.getString(aspectLabelRes("E")!!))
        assertEquals("Wenige", ctx.getString(frequencyLabelRes("few")!!))
        assertEquals("Waldgrenze", ctx.getString(R.string.elevation_treeline))
        assertEquals("Lagebericht", ctx.getString(R.string.mode_bulletin))
        assertEquals("Höhe: 2000m", ctx.getString(R.string.detail_elevation, "2000m"))
    }

    @Test
    @Config(qualifiers = "en")
    fun englishLabels() {
        val ctx = RuntimeEnvironment.getApplication() as Context
        assertEquals("Very High", ctx.getString(dangerLabelRes("very_high")!!))
        assertEquals("Wind Slab", ctx.getString(problemLabelRes("wind_slab")!!))
        assertEquals("NE", ctx.getString(aspectLabelRes("NE")!!))
        assertEquals("Treeline", ctx.getString(R.string.elevation_treeline))
    }

    @Test
    fun appLanguageResolution() {
        assertEquals("de", AppLanguage.resolve(listOf("de-AT", "en")))
        assertEquals("de", AppLanguage.resolve(listOf("fr-FR", "de_CH")))
        assertEquals("en", AppLanguage.resolve(listOf("fr-FR")))
        assertEquals("en", AppLanguage.resolve(emptyList()))
    }

    @Test
    @Config(qualifiers = "de")
    fun appLanguageCurrentFollowsResourceLocale() {
        assertEquals("de", AppLanguage.current(RuntimeEnvironment.getApplication() as Context))
    }
}
