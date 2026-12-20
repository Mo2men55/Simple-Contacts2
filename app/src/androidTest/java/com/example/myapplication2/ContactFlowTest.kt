package com.example.myapplication2

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.clearText
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.doesNotExist
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.myapplication2.data.ContactDatabase
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ContactFlowTest {

    @get:Rule
    val rule = ActivityScenarioRule(MainActivity::class.java)

    @Before
    fun setUp() {
        clearDatabase()
    }

    @After
    fun tearDown() {
        clearDatabase()
    }

    private fun clearDatabase() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = ContactDatabase.getInstance(context)
        runBlocking {
            db.clearAllTables()
        }
    }

    @Test
    fun addContactAppearsOnTheList() {
        onView(withId(R.id.btn_add_contact)).perform(click())
        onView(withId(R.id.et_name)).perform(typeText("Phase Two"), closeSoftKeyboard())
        onView(withId(R.id.et_phone)).perform(typeText("01009998877"), closeSoftKeyboard())
        onView(withId(R.id.btn_save)).perform(click())
        onView(withText("Phase Two")).check(matches(isDisplayed()))
    }

    @Test
    fun searchHidesAContactThatDoesNotMatch() {
        onView(withId(R.id.et_search)).perform(typeText("zzz-no-such-contact"), closeSoftKeyboard())
        onView(withText("Phase Two")).check(doesNotExist())
        onView(withId(R.id.et_search)).perform(clearText())
    }
}
