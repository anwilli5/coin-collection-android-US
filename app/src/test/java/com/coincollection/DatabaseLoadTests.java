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

package com.coincollection;

import static com.coincollection.dialog.DialogRequests.KEY_TEXT;
import static com.coincollection.dialog.DialogRequests.REQUEST_RENAME_COLLECTION;
import static com.spencerpages.SharedTest.COLLECTION_LIST_INFO_SCENARIOS;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Looper;
import android.os.StrictMode;
import android.util.Log;
import android.view.Menu;
import android.view.View;
import android.widget.GridView;

import androidx.appcompat.widget.Toolbar;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;

import com.spencerpages.BaseTestCase;
import com.spencerpages.MainApplication;
import com.spencerpages.R;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.fakes.RoboMenu;
import org.robolectric.fakes.RoboMenuItem;
import org.robolectric.shadows.ShadowLog;
import org.robolectric.shadows.ShadowToast;
import org.robolectric.util.ReflectionHelpers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Tests loading the collection list and collection page in the background, with
 * the loads held until the test releases them (the other unit tests run them inline)
 */
@RunWith(RobolectricTestRunner.class)
public class DatabaseLoadTests extends BaseTestCase {

    private static final CollectionListInfo INFO = COLLECTION_LIST_INFO_SCENARIOS[0];

    private final Executor mOriginalExecutor = BaseActivity.sDatabaseLoadExecutor;
    private final ExecutorService mBackgroundThread = Executors.newSingleThreadExecutor();
    private final ArrayList<Runnable> mHeldLoads = new ArrayList<>();
    private DatabaseAdapter mDbAdapter;

    @Before
    public void holdLoads() {
        // StrictMode's policy and its queue of violations to report outlive a test.
        // Violations left in the queue would keep new ones from being reported
        StrictMode.setThreadPolicy(StrictMode.ThreadPolicy.LAX);
        ThreadLocal<ArrayList<?>> queue = ReflectionHelpers.getStaticField(StrictMode.class, "violationsBeingTimed");
        queue.remove();

        mDbAdapter = ((MainApplication) ApplicationProvider.getApplicationContext()).getDbAdapter();
        mDbAdapter.open();
        CollectionInfo type = INFO.getCollectionObj();
        ArrayList<CoinSlot> coins = new ArrayList<>();
        type.populateCollectionLists(CoinPageCreator.getParametersFromCollectionListInfo(INFO), coins);
        mDbAdapter.createAndPopulateNewTable(INFO, 0, coins);
        BaseActivity.sRunTasksInline = false;
        BaseActivity.sDatabaseLoadExecutor = mHeldLoads::add;
    }

    @After
    public void restoreExecutor() {
        BaseActivity.sDatabaseLoadExecutor = mOriginalExecutor;
        mBackgroundThread.shutdownNow();
    }

    /**
     * Runs the held loads on a background thread and delivers their results
     */
    private void runHeldLoads() {
        ArrayList<Runnable> loads = new ArrayList<>(mHeldLoads);
        mHeldLoads.clear();
        try {
            for (Runnable load : loads) {
                mBackgroundThread.submit(load).get();
            }
        } catch (Exception e) {
            throw new AssertionError("Load failed", e);
        }
        shadowOf(Looper.getMainLooper()).idle();
    }

    private static ActivityScenario<MainActivity> launchMainActivity() {
        return ActivityScenario.launch(new Intent(ApplicationProvider.getApplicationContext(), MainActivity.class));
    }

    private static ActivityScenario<CollectionPage> launchCollectionPage(String name) {
        return ActivityScenario.launch(
                new Intent(ApplicationProvider.getApplicationContext(), CollectionPage.class)
                        .putExtra(CollectionPage.COLLECTION_TYPE_INDEX, INFO.getCollectionTypeIndex())
                        .putExtra(CollectionPage.COLLECTION_NAME, name));
    }

    private static Menu createMenu(CollectionPage activity) {
        Menu menu = new RoboMenu(activity);
        activity.onCreateOptionsMenu(menu);
        return menu;
    }

    /** The collection list is empty until the load finishes, then shows the collections */
    @Test
    public void test_collectionListLoadsInBackground() {
        try (ActivityScenario<MainActivity> scenario = launchMainActivity()) {
            scenario.onActivity(activity -> assertTrue(activity.mCollectionListEntries.isEmpty()));
            assertEquals(1, mHeldLoads.size());

            runHeldLoads();

            scenario.onActivity(activity -> {
                assertEquals(1, activity.mNumberOfCollections);
                assertEquals(INFO.getName(), activity.mCollectionListEntries.get(0).getName());
            });
        }
    }

    /**
     * After a rotation the list shows the collections it had right away, since it
     * loses its scroll position if it's laid out empty, and is then refreshed
     */
    @Test
    public void test_collectionListKeptWhileReloadingAfterRecreate() {
        try (ActivityScenario<MainActivity> scenario = launchMainActivity()) {
            runHeldLoads();
            mDbAdapter.createAndPopulateNewTable(COLLECTION_LIST_INFO_SCENARIOS[1], 1, null);

            scenario.recreate();
            scenario.onActivity(activity -> {
                assertEquals(1, activity.mNumberOfCollections);
                assertEquals(1 + MainActivity.NUMBER_OF_COLLECTION_LIST_SPACERS,
                        activity.mCollectionListEntries.size());
            });

            runHeldLoads();
            scenario.onActivity(activity -> assertEquals(2, activity.mNumberOfCollections));
        }
    }

    /** A result for a destroyed activity is dropped, and the new one does its own load */
    @Test
    public void test_resultForDestroyedActivityIsDropped() {
        try (ActivityScenario<MainActivity> scenario = launchMainActivity()) {
            MainActivity[] destroyed = new MainActivity[1];
            scenario.onActivity(activity -> destroyed[0] = activity);
            scenario.recreate();
            assertEquals(2, mHeldLoads.size());

            runHeldLoads();

            assertEquals(0, destroyed[0].mNumberOfCollections);
            scenario.onActivity(activity -> assertEquals(1, activity.mNumberOfCollections));
        }
    }

    /**
     * Until the collection is loaded the page has nothing to act on: no menu, dialog
     * results are dropped, and Up still works
     */
    @Test
    public void test_collectionPageIsInertUntilLoaded() {
        try (ActivityScenario<CollectionPage> scenario = launchCollectionPage(INFO.getName())) {
            scenario.onActivity(activity -> {
                assertNull(activity.mCoinList);
                assertNull(activity.findViewById(R.id.standard_collection_page));
                assertEquals(0, createMenu(activity).size());
                Bundle rename = new Bundle();
                rename.putString(KEY_TEXT, "Renamed");
                activity.onDialogResult(
                        REQUEST_RENAME_COLLECTION, rename);
            });
            assertEquals(-1, mDbAdapter.checkCollectionName("Renamed"));

            runHeldLoads();

            scenario.onActivity(activity -> {
                assertFalse(activity.mCoinList.isEmpty());
                assertNotNull(activity.findViewById(R.id.standard_collection_page));
                assertNotEquals(0, createMenu(activity).size());
            });
        }
        try (ActivityScenario<CollectionPage> scenario = launchCollectionPage(INFO.getName())) {
            scenario.onActivity(activity -> {
                activity.onOptionsItemSelected(new RoboMenuItem(android.R.id.home));
                assertTrue(activity.isFinishing());
            });
        }
    }

    /** The menu matches the display type, which is only known after the load */
    @Test
    public void test_menuMatchesLoadedDisplayType() {
        mDbAdapter.updateTableDisplay(INFO.getName(), CollectionPage.ADVANCED_DISPLAY);
        try (ActivityScenario<CollectionPage> scenario = launchCollectionPage(INFO.getName())) {
            runHeldLoads();
            scenario.onActivity(activity -> {
                // Look at the menu that's showing, since it has to be replaced after the load
                Toolbar toolbar = activity.findViewById(androidx.appcompat.R.id.action_bar);
                assertEquals(activity.getString(R.string.lock_collection_adv),
                        toolbar.getMenu().findItem(R.id.lock_unlock_collection).getTitle().toString());
            });
        }
    }

    /**
     * A page that was already set up is restored without a load, so a second rotation
     * can't come in between and lose the unsaved changes
     */
    @Test
    public void test_recreateRestoresUnsavedChangesWithoutLoading() {
        mDbAdapter.updateTableDisplay(INFO.getName(), CollectionPage.ADVANCED_DISPLAY);
        try (ActivityScenario<CollectionPage> scenario = launchCollectionPage(INFO.getName())) {
            runHeldLoads();
            scenario.onActivity(activity -> {
                activity.mOriginalCoinList.get(0).setAdvancedNotes("Unsaved note");
                activity.mOriginalCoinList.get(0).setAdvInfoChanged(true);
                activity.mCoinSlotAdapter.notifyDataSetChanged();
                shadowOf(Looper.getMainLooper()).idle();
            });

            for (int i = 0; i < 2; i++) {
                scenario.recreate();
                assertTrue(mHeldLoads.isEmpty());
                scenario.onActivity(activity -> {
                    assertEquals("Unsaved note", activity.mOriginalCoinList.get(0).getAdvancedNotes());
                    assertEquals(View.VISIBLE,
                            activity.findViewById(R.id.unsaved_message_textview).getVisibility());
                });
            }
        }
    }

    /**
     * A page recreated before its collection was loaded loads it again, with the
     * saved filter rather than the default one
     */
    @Test
    public void test_recreateBeforeLoadedLoadsAgain() {
        ApplicationProvider.getApplicationContext()
                .getSharedPreferences(MainApplication.PREFS, Context.MODE_PRIVATE).edit()
                .putInt(INFO.getName() + CollectionPage.COIN_FILTER, CollectionPage.FILTER_SHOW_MISSING).commit();
        try (ActivityScenario<CollectionPage> scenario = launchCollectionPage(INFO.getName())) {
            scenario.recreate();
            runHeldLoads();
            scenario.onActivity(activity -> {
                assertFalse(activity.mOriginalCoinList.isEmpty());
                assertEquals(CollectionPage.FILTER_SHOW_MISSING, activity.mCoinFilter);
            });
        }
    }

    /** A collection that no longer exists closes the page with a message */
    @Test
    public void test_missingCollectionClosesPage() {
        try (ActivityScenario<CollectionPage> scenario = launchCollectionPage("Missing")) {
            scenario.onActivity(activity -> {
                runHeldLoads();
                assertTrue(activity.isFinishing());
            });
            assertEquals(ApplicationProvider.getApplicationContext().getString(R.string.error_opening_collection),
                    ShadowToast.getTextOfLatestToast());
        }
    }

    /** A load waits for a running background task, which may be rewriting the database */
    @Test
    public void test_loadWaitsForRunningTask() throws Exception {
        ArrayList<String> order = new ArrayList<>();
        Future<?>[] load = new Future<?>[1];
        AsyncTaskRunner.runBetweenTasks(() -> {
            load[0] = mBackgroundThread.submit(() ->
                    AsyncTaskRunner.runBetweenTasks(() -> order.add("load")));
            try {
                load[0].get(200, TimeUnit.MILLISECONDS);
                fail("The load should wait for the task");
            } catch (TimeoutException expected) {
                return order.add("task");
            } catch (Exception e) {
                throw new AssertionError(e);
            }
            return null;
        });
        load[0].get();
        assertEquals(Arrays.asList("task", "load"), order);
    }

    /** The exemption ends with its block, also when the disk access fails */
    @Test
    public void test_uiThreadDiskAccessRestoresPolicy() {
        StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder().detectAll().penaltyLog().build());
        String policy = StrictMode.getThreadPolicy().toString();
        try (UiThreadDiskAccess ignored = new UiThreadDiskAccess()) {
            assertNotEquals(policy, StrictMode.getThreadPolicy().toString());
            throw new IllegalStateException();
        } catch (IllegalStateException expected) {
            assertEquals(policy, StrictMode.getThreadPolicy().toString());
        }
    }

    /** Asserts whether StrictMode reported database access on the main thread */
    private static void assertDiskViolations(boolean expected) {
        shadowOf(Looper.getMainLooper()).idle();
        StringBuilder violations = new StringBuilder();
        for (ShadowLog.LogItem item : ShadowLog.getLogsForTag("StrictMode")) {
            String text = item.msg + Log.getStackTraceString(item.throwable);
            if (text.contains("DiskReadViolation") || text.contains("DiskWriteViolation")) {
                violations.append(text).append('\n');
            }
        }
        assertEquals(violations.toString(), expected, violations.length() != 0);
    }

    /** No screen uses the database on the main thread outside of the allowed places */
    @Test
    public void test_noDatabaseAccessOnMainThread() {
        try (ActivityScenario<MainActivity> scenario = launchMainActivity()) {
            runHeldLoads();
            scenario.onActivity(activity ->
                    activity.handleCollectionsReordered(new ArrayList<>(activity.mCollectionListEntries.subList(0, 1))));
            scenario.recreate();
            runHeldLoads();
        }
        try (ActivityScenario<CollectionPage> scenario = launchCollectionPage(INFO.getName())) {
            runHeldLoads();
            scenario.onActivity(activity -> {
                GridView grid = activity.findViewById(R.id.standard_collection_page);
                grid.performItemClick(null, 0, 0);
                activity.addNewCoin("New Coin", "", -1);
                activity.copyCoinSlot(activity.mCoinList.get(0), 1);
                activity.updateCoinDetails(activity.mCoinList.get(1), "Edited Coin", "", -1);
                activity.deleteCoinSlotAtPosition(1);
                Bundle rename = new Bundle();
                rename.putString(KEY_TEXT, "Renamed");
                activity.onDialogResult(
                        REQUEST_RENAME_COLLECTION, rename);
                activity.onOptionsItemSelected(new RoboMenuItem(R.id.change_view));
            });
        }
        try (ActivityScenario<CollectionPage> scenario = launchCollectionPage("Renamed")) {
            runHeldLoads();
            scenario.onActivity(activity -> {
                activity.mOriginalCoinList.get(0).setAdvInfoChanged(true);
                activity.showUnsavedTextView();
                activity.onOptionsItemSelected(new RoboMenuItem(R.id.lock_unlock_collection));
            });
        }
        assertDiskViolations(false);

        // Make sure that a violation would have been noticed
        mDbAdapter.fetchTableDisplay("Renamed");
        assertDiskViolations(true);
    }
}
