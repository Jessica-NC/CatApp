package com.example.catapp

import com.example.catapp.data.AgeUnit
import com.example.catapp.data.Pet
import com.example.catapp.data.PetSex
import com.example.catapp.validation.PetValidation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PetValidationTest {

    @Test
    fun name_valid_hasNoError() {
        assertNull(PetValidation.validateName("Mimi"))
        assertNull(PetValidation.validateName("  Tom 2  "))
    }

    @Test
    fun name_blankOrTooShort_isRejected() {
        assertNotNull(PetValidation.validateName(""))
        assertNotNull(PetValidation.validateName("     "))
        assertNotNull(PetValidation.validateName("A"))
    }

    @Test
    fun name_withoutLetters_isRejected() {
        assertNotNull(PetValidation.validateName("123"))
        assertNotNull(PetValidation.validateName("!!"))
    }

    @Test
    fun name_tooLong_isRejected() {
        assertNotNull(PetValidation.validateName("A".repeat(PetValidation.NAME_MAX + 1)))
        assertNull(PetValidation.validateName("A".repeat(PetValidation.NAME_MAX)))
    }

    @Test
    fun sex_mustBeChosen() {
        assertNotNull(PetValidation.validateSex(null))
        assertNull(PetValidation.validateSex(PetSex.FEMALE))
        assertNull(PetValidation.validateSex(PetSex.MALE))
    }

    @Test
    fun age_blankOrNotANumber_isRejected() {
        assertNotNull(PetValidation.validateAge("", AgeUnit.YEARS))
        assertNotNull(PetValidation.validateAge("  ", AgeUnit.YEARS))
        assertNotNull(PetValidation.validateAge("abc", AgeUnit.YEARS))
    }

    @Test
    fun age_zeroOrNegative_isRejected() {
        assertNotNull(PetValidation.validateAge("0", AgeUnit.YEARS))
        assertNotNull(PetValidation.validateAge("-3", AgeUnit.MONTHS))
    }

    @Test
    fun age_inYears_acceptsUpToLimit() {
        assertNull(PetValidation.validateAge("1", AgeUnit.YEARS))
        assertNull(PetValidation.validateAge("30", AgeUnit.YEARS))
        assertNotNull(PetValidation.validateAge("31", AgeUnit.YEARS))
    }

    @Test
    fun age_inMonths_acceptsUpToEleven() {
        assertNull(PetValidation.validateAge("11", AgeUnit.MONTHS))
        assertNotNull(PetValidation.validateAge("12", AgeUnit.MONTHS))
    }

    @Test
    fun breed_rules() {
        assertNull(PetValidation.validateBreed("SRD"))
        assertNull(PetValidation.validateBreed("Maine Coon"))
        assertNotNull(PetValidation.validateBreed(""))
        assertNotNull(PetValidation.validateBreed("A"))
        assertNotNull(PetValidation.validateBreed("123"))
        assertNotNull(PetValidation.validateBreed("x".repeat(PetValidation.BREED_MAX + 1)))
    }

    @Test
    fun validate_reportsEachFieldSeparately() {
        val onlyNameWrong = PetValidation.validate("", PetSex.FEMALE, "2", AgeUnit.YEARS, "SRD")
        assertNotNull(onlyNameWrong.nameError)
        assertNull(onlyNameWrong.sexError)
        assertNull(onlyNameWrong.ageError)
        assertNull(onlyNameWrong.breedError)
        assertFalse(onlyNameWrong.isValid)

        val allEmpty = PetValidation.validate("", null, "", AgeUnit.YEARS, "")
        assertNotNull(allEmpty.nameError)
        assertNotNull(allEmpty.sexError)
        assertNotNull(allEmpty.ageError)
        assertNotNull(allEmpty.breedError)

        val allGood = PetValidation.validate("Mimi", PetSex.FEMALE, "2", AgeUnit.YEARS, "Siamês")
        assertTrue(allGood.isValid)
    }

    @Test
    fun ageLabel_usesSingularAndPlural() {
        assertEquals("1 ano", Pet(ageValue = 1, ageUnit = AgeUnit.YEARS).ageLabel)
        assertEquals("3 anos", Pet(ageValue = 3, ageUnit = AgeUnit.YEARS).ageLabel)
        assertEquals("1 mês", Pet(ageValue = 1, ageUnit = AgeUnit.MONTHS).ageLabel)
        assertEquals("5 meses", Pet(ageValue = 5, ageUnit = AgeUnit.MONTHS).ageLabel)
    }

    @Test
    fun pet_hasPhotoOnlyWhenUriIsSet() {
        assertFalse(Pet().hasPhoto)
        assertTrue(Pet(photoUri = "content://media/1").hasPhoto)
    }
}
