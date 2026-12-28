/*
 * Coin Collection, an Android app that helps users track the coins that they've collected
 * Copyright (C) 2010-2016 Andrew Williams
 *
 * This file is part of Coin Collection.
 *
 * Coin Collection is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Coin Collection is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Coin Collection.  If not, see <http://www.gnu.org/licenses/>.
 */

package com.spencerpages;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.contrib.RecyclerViewActions.actionOnItemAtPosition;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.hamcrest.CoreMatchers.anything;
import static org.junit.Assert.assertThrows;

import android.widget.EditText;

import androidx.test.espresso.Espresso;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.filters.LargeTest;
import androidx.test.internal.runner.junit4.AndroidJUnit4ClassRunner;

import com.coincollection.MainActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;

/**
 * Checks that the app doesn't read or write the disk on the main thread, using the
 * StrictMode policy that BaseActivity sets in debug builds
 */
@RunWith(AndroidJUnit4ClassRunner.class)
@LargeTest
public class MainThreadDiskAccessTests {

    private static final String COLLECTION_NAME = "Lincoln Cents Test";
    private static final String NEW_COLLECTION_NAME = "Renamed Collection";

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    @Before
    public void setUp() {
        UITestHelper.deleteAllCollections();
        UITestHelper.createLincolnCentsCollection(COLLECTION_NAME, 0);
        UITestHelper.createLincolnCentsCollection("Second Collection", 1);
        UITestHelper.unlockCollection(COLLECTION_NAME);
        UITestHelper.recreateActivity(activityRule);
        UITestHelper.clearLogcat();
    }

    @After
    public void tearDown() {
        UITestHelper.setOrientationNatural();
        UITestHelper.unlockCollection(NEW_COLLECTION_NAME);
        UITestHelper.deleteAllCollections();
    }

    /**
     * Go through the screens, making each kind of change
     */
    @Test
    public void test_noDiskAccessOnMainThread() {
        // Basic view: collect a coin and rename the collection
        onView(withText(COLLECTION_NAME)).perform(click());
        UITestHelper.waitForDisplayed(withId(R.id.standard_collection_page));
        onData(anything()).inAdapterView(withId(R.id.standard_collection_page)).atPosition(0).perform(click());
        onView(withId(R.id.rename_collection)).perform(click());
        UITestHelper.waitForDisplayed(isAssignableFrom(EditText.class));
        onView(isAssignableFrom(EditText.class)).inRoot(isDialog())
                .perform(replaceText(NEW_COLLECTION_NAME), closeSoftKeyboard());
        onView(withText(R.string.okay)).perform(click());
        UITestHelper.waitForDisplayed(withText(NEW_COLLECTION_NAME));

        // Advanced view: edit a coin, rotate with the edit unsaved, then save it
        Espresso.openActionBarOverflowOrOptionsMenu(getInstrumentation().getTargetContext());
        onView(withText(R.string.advanced_view_string)).perform(click());
        UITestHelper.waitForDisplayed(withId(R.id.advanced_collection_page));
        onData(anything()).inAdapterView(withId(R.id.advanced_collection_page)).atPosition(0)
                .onChildView(withId(R.id.notes_edit_text)).perform(replaceText("Note"), closeSoftKeyboard());
        UITestHelper.rotateAndAssertStillDisplayed(withId(R.id.unsaved_message_textview));
        UITestHelper.waitForWindowFocus();
        onView(withText(R.string.lock_collection_adv)).perform(click());
        UITestHelper.waitForDisplayed(withText(R.string.unlock_collection));
        pressBack();
        UITestHelper.waitForDisplayed(withText(NEW_COLLECTION_NAME));

        // Reorder the collections
        UITestHelper.scrollToNavItems();
        onView(withText(R.string.reorder_collection)).perform(click());
        UITestHelper.waitForDisplayed(withId(R.id.reorder_collections_recycler_view));
        onView(withId(R.id.reorder_collections_recycler_view))
                .perform(actionOnItemAtPosition(0, UITestHelper.clickChildViewWithId(R.id.move_down_arrow)));
        onView(withId(R.id.save_reordered_collections)).perform(click());
        UITestHelper.waitForNotDisplayed(withId(R.id.unsaved_message_textview_reorder));
        pressBack();
        UITestHelper.waitForMainActivity();

        UITestHelper.assertNoDiskAccessOnMainThread();
    }

    /**
     * Make sure that the check notices disk access, so that the test above can't pass
     * because StrictMode is off or its log output changed
     */
    @Test
    public void test_diskAccessIsDetected() {
        activityRule.getScenario().onActivity(activity -> {
            // The result doesn't matter, only that the disk was read
            boolean ignored = new File(activity.getFilesDir(), "missing").exists();
        });
        getInstrumentation().waitForIdleSync();
        assertThrows(AssertionError.class, UITestHelper::assertNoDiskAccessOnMainThread);
    }
}
