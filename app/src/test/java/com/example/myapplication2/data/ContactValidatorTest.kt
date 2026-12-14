package com.example.myapplication2.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactValidatorTest {
    @Test fun blankNameIsError() { assertTrue(ContactValidator.nameError("  ")) }
    @Test fun blankPhoneIsError() { assertTrue(ContactValidator.phoneError("")) }
    @Test fun filledNameIsOk() { assertFalse(ContactValidator.nameError("Sara")) }
    @Test fun filledPhoneIsOk() { assertFalse(ContactValidator.phoneError("0100")) }
}
