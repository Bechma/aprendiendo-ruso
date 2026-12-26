package com.bechma.aprendiendoruso.data.curriculum

import com.bechma.aprendiendoruso.data.model.CyrillicLetter
import com.bechma.aprendiendoruso.data.model.GrammarChallengeSpec
import com.bechma.aprendiendoruso.data.model.LearningUnit
import com.bechma.aprendiendoruso.data.model.LinguisticReference
import com.bechma.aprendiendoruso.data.model.VocabItem

/**
 * Repositorio único de acceso al currículo verificado, alfabeto cirílico y fuentes lingüísticas.
 */
object CurriculumRepository {

    val units: List<LearningUnit> = (
        CurriculumUnitsPart1.units +
            CurriculumUnitsPart2.units +
            CurriculumUnitsPart3.units
        ).sortedBy { it.order }

    val alphabet: List<CyrillicLetter> = CyrillicAlphabetData.letters

    val references: List<LinguisticReference> = ReferenceRegistry.allReferences

    val allVocabItems: List<VocabItem> = units.flatMap { it.vocabItems }

    val allGrammarChallenges: List<GrammarChallengeSpec> = units.flatMap { it.grammarChallenges }

    private val unitMap: Map<String, LearningUnit> = units.associateBy { it.id }
    private val vocabMap: Map<String, VocabItem> = allVocabItems.associateBy { it.id }

    fun getUnit(unitId: String): LearningUnit? = unitMap[unitId]

    fun getVocabItem(itemId: String): VocabItem? = vocabMap[itemId]

    fun getReferencesFor(ids: List<String>): List<LinguisticReference> =
        ReferenceRegistry.getByIds(ids)

    /**
     * Una unidad está desbloqueada si es la primera o si la unidad inmediatamente anterior
     * ha sido completada (o el usuario ya dominó el currículo previo).
     */
    fun isUnitUnlocked(unit: LearningUnit, completedUnitIds: Set<String>): Boolean {
        if (unit.order <= 1) return true
        val previous = units.firstOrNull { it.order == unit.order - 1 } ?: return true
        return previous.id in completedUnitIds || unit.id in completedUnitIds
    }
}
