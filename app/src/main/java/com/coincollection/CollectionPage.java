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

import static com.coincollection.dialog.DialogRequests.KEY_COIN_IMAGE_ID;
import static com.coincollection.dialog.DialogRequests.KEY_COIN_MINT;
import static com.coincollection.dialog.DialogRequests.KEY_COIN_NAME;
import static com.coincollection.dialog.DialogRequests.KEY_PAYLOAD;
import static com.coincollection.dialog.DialogRequests.KEY_SELECTED_INDEX;
import static com.coincollection.dialog.DialogRequests.KEY_TEXT;
import static com.coincollection.dialog.DialogRequests.PAYLOAD_COIN_DATABASE_ID;
import static com.coincollection.dialog.DialogRequests.PAYLOAD_CREATE_NEW_COIN;
import static com.coincollection.dialog.DialogRequests.REQUEST_COIN_ACTIONS;
import static com.coincollection.dialog.DialogRequests.REQUEST_COIN_FILTER;
import static com.coincollection.dialog.DialogRequests.REQUEST_EDIT_COIN;
import static com.coincollection.dialog.DialogRequests.REQUEST_KEY_COLLECTION_PAGE;
import static com.coincollection.dialog.DialogRequests.REQUEST_NONE;
import static com.coincollection.dialog.DialogRequests.REQUEST_RENAME_COLLECTION;
import static com.coincollection.dialog.DialogRequests.REQUEST_UNSAVED_CHANGES_EXIT_PAGE;
import static com.coincollection.dialog.DialogRequests.TAG_COIN_EDIT;
import static com.coincollection.dialog.DialogRequests.TAG_CONFIRMATION;
import static com.coincollection.dialog.DialogRequests.TAG_LIST_CHOICE;
import static com.coincollection.dialog.DialogRequests.TAG_MESSAGE;
import static com.coincollection.dialog.DialogRequests.TAG_TEXT_INPUT;
import static com.spencerpages.MainApplication.APP_NAME;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.SQLException;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.AbsListView;
import android.widget.AbsListView.OnScrollListener;
import android.widget.GridView;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;

import com.coincollection.dialog.CoinEditDialogFragment;
import com.coincollection.dialog.ConfirmationDialogFragment;
import com.coincollection.dialog.ListChoiceDialogFragment;
import com.coincollection.dialog.MessageDialogFragment;
import com.coincollection.dialog.TextInputDialogFragment;
import com.spencerpages.BuildConfig;
import com.spencerpages.MainApplication;
import com.spencerpages.R;

import java.util.ArrayList;
import java.util.Iterator;

/**
 * Activity for managing each collection page
 * <p>
 * <a href="http://developer.android.com/resources/tutorials/views/hello-gridview.html">Android Developer Tutorial</a>
 */
public class CollectionPage extends BaseActivity {
    private String mCollectionName;
    public ArrayList<CoinSlot> mCoinList;
    public CoinSlotAdapter mCoinSlotAdapter;
    private int mCollectionTypeIndex;

    // Saved off in onCreate so that database-dependent setup can run later, once
    // the database has been confirmed open (e.g. after process death)
    private Bundle mSavedInstanceState;

    // Set when onCreate defers loading the collection because the database was not
    // yet open; cleared once the open completes. Guards against the async open
    // callback firing before onCreate has finished initializing the fields
    // loadCollection() depends on.
    private boolean mSetupFromDatabasePending = false;

    // Handles back while there are unsaved changes. It is enabled only while the
    // unsaved-changes indicator is showing, so otherwise the system handles back
    // itself and can show the predictive back animation
    private OnBackPressedCallback mBackPressedCallback;

    // Saved Instance State Keywords

    // Intent Argument Keywords
    public final static String COLLECTION_NAME = "Collection_Name";
    public final static String COLLECTION_TYPE_INDEX = "Collection_Type_Index";
    private final static String VIEW_INDEX = "view_index";
    private final static String VIEW_POSITION = "view_position";
    private final static String COIN_LIST = "coin_list";
    private final static String COIN_FILTER_STATE = "COIN_FILTER_STATE";
    private final static String DISPLAY_TYPE = "display_type";

    // Global "enum" values
    public static final int SIMPLE_DISPLAY = 0;
    public static final int ADVANCED_DISPLAY = 1;

    private int mDisplayType = SIMPLE_DISPLAY;

    // Coin filter states
    public static final int FILTER_SHOW_ALL = 0;
    public static final int FILTER_SHOW_COLLECTED = 1;
    public static final int FILTER_SHOW_MISSING = 2;

    public int mCoinFilter = FILTER_SHOW_ALL;
    public ArrayList<CoinSlot> mOriginalCoinList;

    // Action menu items
    private final static int NUM_ACTIONS = 4;
    private final static int ACTIONS_TOGGLE = 0;
    private final static int ACTIONS_EDIT = 1;
    private final static int ACTIONS_COPY = 2;
    private final static int ACTIONS_DELETE = 3;

    /* Used in conjunction with the ListView in the advance view case to scroll the view to the last
     * location.  Defaults to the first item, and will be set by:
     *     1 The index and position saved in the Intent that started us
     *         - Used to pass data when switching from the simple view to the advanced view
     *     2 The index and position saved in the mSavedInstanceState
     *         - Used to pass data when the screen rotates
     *
     * Info in the mSavedInstanceState will overwrite the info from the Intent (so that if the user
     * switched from simple into advanced and then rotated the screen, where they were when they
     * rotated the screen will display
     */
    private int mViewIndex = 0;
    private int mViewPosition = 0;

    public static final String IS_LOCKED = "_isLocked";
    public static final String COIN_FILTER = "_coinFilter";
    public static final String SEARCH_VISIBLE = "_searchVisible";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Listen for results from this activity's dialogs
        registerDialogResultListener(REQUEST_KEY_COLLECTION_PAGE);

        // Register back press callback for unsaved changes handling
        setupBackPressedCallback();

        // Save off this bundle so that after the database is open we can use it
        // to get the previous CoinSlotAdapter, if present
        mSavedInstanceState = savedInstanceState;

        // Need to get the coin type from the intent that started this process
        mCollectionTypeIndex = mCallingIntent.getIntExtra(COLLECTION_TYPE_INDEX, -1);

        // Capture the collection name from the saved instance state if it's there,
        // otherwise capture from the calling intent. Note that the calling intent
        // is updated with any renames before re-creating the view.
        if (savedInstanceState != null) {
            mCollectionName = savedInstanceState.getString(COLLECTION_NAME);
        } else {
            mCollectionName = mCallingIntent.getStringExtra(COLLECTION_NAME);
        }

        // Nothing can be shown without a valid collection type and name, so close
        // rather than crash if the launching intent didn't provide them
        if (mCollectionTypeIndex < 0 || mCollectionTypeIndex >= MainApplication.COLLECTION_TYPES.length
                || mCollectionName == null) {
            Toast.makeText(this, mRes.getString(R.string.error_opening_collection), Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Restore the view index and position
        if (savedInstanceState != null) {
            mViewIndex = savedInstanceState.getInt(VIEW_INDEX);
            mViewPosition = savedInstanceState.getInt(VIEW_POSITION);
        } else if (mCallingIntent.hasExtra(VIEW_INDEX)) {
            mViewIndex = mCallingIntent.getIntExtra(VIEW_INDEX, 0);
            mViewPosition = mCallingIntent.getIntExtra(VIEW_POSITION, 0);
        }

        // Update the title
        // http://stackoverflow.com/questions/2198410/how-to-change-title-of-activity-in-android
        this.setTitle(mCollectionName);

        // Tell the user they can now lock the collections
        // Check whether it is the users first time using the app
        boolean displayedHelp = createAndShowHelpDialog(MainApplication.HELP_TIP_LOCK_COLLECTION, R.string.tutorial_add_to_and_lock_collection);

        // Tell the user they can edit/copy coins now
        if (!displayedHelp) {
            displayedHelp = createAndShowHelpDialog(MainApplication.HELP_TIP_EDIT_COINS, R.string.tutorial_edit_copy_delete_coins);
        }

        // Tell the user about the search feature
        if (!displayedHelp) {
            createAndShowHelpDialog(MainApplication.HELP_TIP_SEARCH, R.string.tutorial_search_feature);
        }

        // Keep the page clear of the system bars and the action bar. The insets go on
        // the frame that holds the page, because Android sends them once at the start
        // and the page itself is only added when the collection has been loaded
        applyWindowInsets(findViewById(android.R.id.content));

        // At this point the UI is ready to handle any async callbacks
        setActivityReadyForAsyncCallbacks();

        // Load the collection once the database is confirmed open. On a warm start the
        // database is already open. On a cold start after process death,
        // BaseActivity.onCreate kicks off TASK_OPEN_DATABASE asynchronously and
        // loadCollection() then runs from asyncProgressOnPostExecute() once the open
        // completes.
        if (mDbAdapter.isOpen()) {
            loadCollection();
        } else {
            mSetupFromDatabasePending = true;
        }
    }

    /**
     * What this page shows, as loaded from the database
     */
    private static class LoadedCollection {
        final int mDisplayType;
        final ArrayList<CoinSlot> mCoinList;

        LoadedCollection(int displayType, ArrayList<CoinSlot> coinList) {
            mDisplayType = displayType;
            mCoinList = coinList;
        }
    }

    /**
     * Gets the collection and sets up the page with it. This must only be called once
     * the database is confirmed open, otherwise the DB accesses below will crash with
     * a NullPointerException (e.g. when returning to this activity after the OS has
     * killed the app process).
     */
    private void loadCollection() {

        // If this page was already set up before being recreated, everything it needs
        // was saved, including edits that aren't in the database yet. Set it up right
        // away, so that a rotation keeps the scroll position and what was focused
        if (mSavedInstanceState != null && mSavedInstanceState.containsKey(DISPLAY_TYPE)) {
            ArrayList<CoinSlot> savedCoinList = mSavedInstanceState.getParcelableArrayList(COIN_LIST);
            if (savedCoinList != null) {
                if (BuildConfig.DEBUG) {
                    Log.d(APP_NAME, "Successfully restored previous state");
                }
                setupPage(mSavedInstanceState.getInt(DISPLAY_TYPE), savedCoinList);
                return;
            }
        }

        // Until the load is done there is no content view, coin list or options menu
        final DatabaseAdapter dbAdapter = mDbAdapter;
        final String collectionName = mCollectionName;
        loadFromDatabase(() -> {
            int displayType = dbAdapter.fetchTableDisplay(collectionName);
            boolean populateAdvInfo = (displayType == ADVANCED_DISPLAY);
            return new LoadedCollection(displayType, dbAdapter.getCoinList(collectionName, populateAdvInfo));
        }, loaded -> setupPage(loaded.mDisplayType, loaded.mCoinList), () -> {
            Toast.makeText(this, mRes.getString(R.string.error_opening_collection), Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    /**
     * Sets up the page to show the collection
     *
     * @param displayType SIMPLE_DISPLAY or ADVANCED_DISPLAY
     * @param coinList    the collection's coins, which may have unsaved changes
     */
    private void setupPage(int displayType, ArrayList<CoinSlot> coinList) {

        CollectionInfo collectionTypeObj = MainApplication.COLLECTION_TYPES[mCollectionTypeIndex];

        // Determine whether we should show the advanced view or the basic view
        mDisplayType = displayType;
        mCoinList = coinList;

        // Unsaved changes are only possible in the unlocked advanced view, and
        // locking or switching views restarts the activity, so enable the back
        // callback for this whole page rather than at the first edit. Enabling
        // it re-registers it with the system, which on Android 13+ gives back
        // to the most recently registered handler: enabled while the keyboard
        // is open, it would take back ahead of the keyboard.
        mBackPressedCallback.setEnabled(mDisplayType == ADVANCED_DISPLAY && !isCollectionLocked(false));

        // Update the icon
        if (mActionBar != null) {
            mActionBar.setIcon(collectionTypeObj.getCoinImageIdentifier());
            // Set the actionbar so that clicking the icon takes you back
            // SO 1010877
            mActionBar.setDisplayHomeAsUpEnabled(true);
        }

        // Search through the hasChanged history and see whether we should
        // re-display the "Unsaved Changes" view. Defer the actual view update
        // until after setContentView() has run below, otherwise
        // findViewById() returns null and showUnsavedTextView() crashes.
        boolean showUnsavedChanges = false;
        for (CoinSlot coinSlot : mCoinList) {
            if (coinSlot.hasAdvInfoChanged()) {
                showUnsavedChanges = true;
                break;
            }
        }

        // Initialize coin filter state
        SharedPreferences filterPreferences = getMainPreferences();
        // Use saved filter state if available, otherwise use SharedPreferences
        if (mSavedInstanceState != null && mSavedInstanceState.containsKey(COIN_FILTER_STATE)) {
            mCoinFilter = mSavedInstanceState.getInt(COIN_FILTER_STATE, FILTER_SHOW_ALL);
        } else {
            mCoinFilter = filterPreferences.getInt(mCollectionName + COIN_FILTER, FILTER_SHOW_ALL);
        }
        
        // Create adapter with original coin list - it will handle filtering internally
        mCoinSlotAdapter = new CoinSlotAdapter(this, mCollectionName, collectionTypeObj, mCoinList, mDisplayType);
        mCoinSlotAdapter.setFilter(mCoinFilter);
        
        // Update mCoinList to reference the adapter's filtered list for compatibility
        // Store original list reference for tests and other compatibility
        mOriginalCoinList = mCoinSlotAdapter.getOriginalCoinList();
        mCoinList = mCoinSlotAdapter.getFilteredCoinList();

        OnScrollListener scrollListener = new OnScrollListener() {
            public void onScroll(AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
                // Auto-generated method stub
                // TODO Something we can put here that isn't slow but fixes the scrolling issue
                // Anything we put here is going to be hit a lot :(
            }

            public void onScrollStateChanged(AbsListView view, int scrollState) {

                if (scrollState == OnScrollListener.SCROLL_STATE_IDLE) {
                    // Refresh the view, fixing any layout issues
                    mCoinSlotAdapter.notifyDataSetChanged();
                }

                // If this is the advanced view, we want to hide the soft keyboard if it exists
                // This only gets called when a scroll starts (SCROLL_STATE_TOUCH_SCROLL),
                // when the person has flung the view (SCROLL_STATE_FLING), and when the
                // scrolling comes to an end (SCROLL_STATE_IDLE), so this won't cause any performance
                // issues
                // TODO Is there an easy way to determine if the soft keyboard is shown?
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        };

        GridView gridView;
        ListView listView;

        if (mDisplayType == SIMPLE_DISPLAY) {

            setContentView(R.layout.standard_collection_page);
            gridView = findViewById(R.id.standard_collection_page);

            // Apply the adapter to handle each entry in the grid
            gridView.setAdapter(mCoinSlotAdapter);

            // Set the scroll listener so that the view re-adjusts to the new view
            gridView.setOnScrollListener(scrollListener);

            // Set the onClick listener that will handle changing the coin state
            gridView.setOnItemClickListener((parent, v, position, id) -> toggleCoinSlotInCollection(mCoinList.get(position)));

            // Add long-press handler for additional actions
            gridView.setOnItemLongClickListener((parent, view, position, id) -> {
                promptCoinSlotActions(position);
                return true;
            });

        } else if (mDisplayType == ADVANCED_DISPLAY) {

            setContentView(R.layout.advanced_collection_page);
            listView = findViewById(R.id.advanced_collection_page);

            // Make it so that the elements in the listView cells can get focus
            listView.setItemsCanFocus(true);

            // Apply the adapter to handle each entry in the list
            listView.setAdapter(mCoinSlotAdapter);

            // Set the scroll listener so that the view re-adjusts to the new view
            listView.setOnScrollListener(scrollListener);

            // Set the onClick listener for the whole view to provide a notice
            // to users if the collection is locked. There's also a onClick listener
            // on the imageView in CoinSlotAdapter
            listView.setOnItemClickListener((parent, v, position, id) -> isCollectionLocked(true));

            // Add long-press handler for additional actions
            listView.setOnItemLongClickListener((parent, view, position, id) -> {
                promptCoinSlotActions(position);
                return true;
            });
        }

        // Now that the content view has been set, re-display the "Unsaved
        // Changes" indicator if the restored state had pending edits.
        if (showUnsavedChanges) {
            showUnsavedTextView();
        }

        // Setup filter status indicator
        setupFilterStatusIndicator();

        // Setup Search functionality
        SearchView searchView = findViewById(R.id.search_view);
        if (searchView != null) {
            // Restore search visibility from preferences
            boolean isSearchVisible = filterPreferences.getBoolean(mCollectionName + SEARCH_VISIBLE, false);
            searchView.setVisibility(isSearchVisible ? View.VISIBLE : View.GONE);

            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    mCoinSlotAdapter.setSearchQuery(query);
                    return true;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    mCoinSlotAdapter.setSearchQuery(newText);
                    return true;
                }
            });
        }

        // Scroll to the last position viewed (if saved)
        scrollToIndex(mViewIndex, mViewPosition, false);

        // The menu depends on the display type, and is left empty until it's known
        invalidateOptionsMenu();
    }

    /**
     * Once the asynchronous database open completes, load the collection. This is
     * the cold-start path taken when the activity is recreated after the OS killed
     * the app process.
     *
     * @param taskId    an integer representing the task ID
     * @param resultStr a string result to display, or "" if no result
     */
    @Override
    public void asyncProgressOnPostExecute(int taskId, String resultStr) {
        super.asyncProgressOnPostExecute(taskId, resultStr);
        if (taskId == TASK_OPEN_DATABASE && mSetupFromDatabasePending) {
            mSetupFromDatabasePending = false;
            // Only proceed if the open succeeded; on failure super has already
            // shown the error alert and the database is still not usable.
            if (resultStr.isEmpty()) {
                loadCollection();
            }
        }
    }

    /**
     * Report unsaved changes to the user
     */
    public void showUnsavedTextView() {

        TextView unsavedMessageView = findViewById(R.id.unsaved_message_textview);
        unsavedMessageView.setVisibility(View.VISIBLE);
    }

    /**
     * Hide the unsaved changes view
     */
    private void hideUnsavedTextView() {

        TextView unsavedMessageView = findViewById(R.id.unsaved_message_textview);
        unsavedMessageView.setVisibility(View.GONE);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // The menu's actions need the collection, so leave it empty until the page is
        // set up. The Up button isn't part of the menu, so it works regardless
        if (mCoinSlotAdapter == null) {
            return true;
        }

        MenuInflater inflater = getMenuInflater();

        inflater.inflate(R.menu.collection_page_menu_all, menu);

        // Need to check the preferences to see whether the collection is locked or unlocked
        SharedPreferences mainPreferences = getMainPreferences();
        MenuItem item = menu.findItem(R.id.lock_unlock_collection);

        if (mainPreferences.getBoolean(mCollectionName + IS_LOCKED, false)) {
            // Current Locked, set text to unlock it
            item.setTitle(R.string.unlock_collection);
        } else {
            // Currently unlocked, set text to lock it
            // Default is unlocked
            if (mDisplayType == ADVANCED_DISPLAY) {
                item.setTitle(R.string.lock_collection_adv);
            } else {
                item.setTitle(R.string.lock_collection);
            }
        }

        // If we are in the advanced mode, we need to show the save and switch view
        MenuItem changeViewItem = menu.findItem(R.id.change_view);

        if (mDisplayType == ADVANCED_DISPLAY) {
            changeViewItem.setTitle(R.string.simple_view_string);
            //saveItem.setVisible(true);
        } else {
            changeViewItem.setTitle(R.string.advanced_view_string);
            //saveItem.setVisible(false);
        }

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle item selection
        int itemId = item.getItemId();
        if (itemId == R.id.lock_unlock_collection) {
            // Need to check the preferences to see whether the collection is locked or unlocked
            SharedPreferences mainPreferences = getMainPreferences();
            SharedPreferences.Editor editor = mainPreferences.edit();

            boolean isLocked = mainPreferences.getBoolean(mCollectionName + IS_LOCKED, false);
            boolean finishedSuccessfully = true;

            // If we are going from unlocked to lock in advance mode, we need to save the
            // changes the user may have made (if any)
            if (mDisplayType == ADVANCED_DISPLAY &&
                    !isLocked &&
                    this.doUnsavedChangesExist()) {

                // In the advanced display case, we also need to save

                // TODO Show some kind of spinner

                for (int i = 0; i < mOriginalCoinList.size(); i++) {
                    CoinSlot coinSlot = mOriginalCoinList.get(i);
                    if (coinSlot.hasAdvInfoChanged()) {
                        try (UiThreadDiskAccess ignored = new UiThreadDiskAccess()) {
                            mDbAdapter.updateAdvInfo(mCollectionName, coinSlot);
                        } catch (SQLException e) {
                            finishedSuccessfully = false;
                            // Keep going, though
                            continue;
                        }
                        // Mark this data as being unchanged
                        coinSlot.setAdvInfoChanged(false);
                    }
                }

                if (finishedSuccessfully) {
                    // Hide the unsaved changes view
                    Toast.makeText(this, mRes.getString(R.string.changes_saved), Toast.LENGTH_SHORT).show();
                    this.hideUnsavedTextView();
                } else {
                    showCancelableAlert(mRes.getString(R.string.error_updating_database));
                }
            }

            if (finishedSuccessfully) {
                if (isLocked) {
                    // Locked, change to unlocked
                    editor.putBoolean(mCollectionName + IS_LOCKED, false);
                    // Change the text for next time
                    if (mDisplayType == SIMPLE_DISPLAY) {
                        item.setTitle(R.string.lock_collection);
                    }
                    // Don't update in the advance case, because we are going to blow
                    // away this
                } else {
                    // Unlocked or preference doesn't exist, change preference to locked
                    editor.putBoolean(mCollectionName + IS_LOCKED, true);
                    // Change the text for next time
                    if (mDisplayType == SIMPLE_DISPLAY) {
                        item.setTitle(R.string.unlock_collection);
                    }
                }
            }

            // Save changes
            // TODO Consider not saving these if in advance mode and the db update
            // fails below
            editor.apply();

            if (mDisplayType == ADVANCED_DISPLAY) {
                // We need to restart the view so we can show the locked
                // view.  Also, at this point there are no unsaved changes

                // Save the position that the user was at for convenience
                ListView listview = findViewById(R.id.advanced_collection_page);
                Integer[] viewPos = getAbsListViewPosition(listview);

                mCallingIntent.putExtra(VIEW_INDEX, viewPos[0]);
                mCallingIntent.putExtra(VIEW_POSITION, viewPos[1]);
                mCallingIntent.putExtra(COLLECTION_NAME, mCollectionName);

                finish();
                startActivity(mCallingIntent);
            }

            return true;
        } else if (itemId == R.id.change_view) {
            if (mDisplayType == SIMPLE_DISPLAY) {
                // Setup the advanced view
                try (UiThreadDiskAccess ignored = new UiThreadDiskAccess()) {
                    mDbAdapter.updateTableDisplay(mCollectionName, ADVANCED_DISPLAY);
                } catch (SQLException e) {
                    showCancelableAlert(mRes.getString(R.string.error_updating_database));
                }

                // Save the position that the user was at for convenience
                GridView gridview = findViewById(R.id.standard_collection_page);
                Integer[] viewPos = getAbsListViewPosition(gridview);

                mCallingIntent.putExtra(VIEW_INDEX, viewPos[0]);
                mCallingIntent.putExtra(VIEW_POSITION, viewPos[1]);
                mCallingIntent.putExtra(COLLECTION_NAME, mCollectionName);

                // Restart the activity
                finish();
                startActivity(mCallingIntent);

                return true;

            } else if (mDisplayType == ADVANCED_DISPLAY) {
                // Setup the basic view

                // We need to see if there are any unsaved changes, and if so,
                // present an alert

                if (this.doUnsavedChangesExist()) {

                    showUnsavedChangesAlertViewChange();
                    return true;
                }

                // The user doesn't have any unsaved changes

                try (UiThreadDiskAccess ignored = new UiThreadDiskAccess()) {
                    mDbAdapter.updateTableDisplay(mCollectionName, SIMPLE_DISPLAY);
                } catch (SQLException e) {
                    showCancelableAlert(mRes.getString(R.string.error_updating_database));
                }

                // Save the position that the user was at for convenience
                ListView listview = findViewById(R.id.advanced_collection_page);
                Integer[] viewPos = getAbsListViewPosition(listview);

                mCallingIntent.putExtra(VIEW_INDEX, viewPos[0]);
                mCallingIntent.putExtra(VIEW_POSITION, viewPos[1]);
                mCallingIntent.putExtra(COLLECTION_NAME, mCollectionName);

                // Restart the activity
                finish();
                startActivity(mCallingIntent);
                return true;
            }

            // Shouldn't get here
            return true;
        } else if (itemId == R.id.rename_collection) {
            // Prompt user for new name via alert dialog
            showCollectionRenamePrompt();
            return true;
        } else if (itemId == android.R.id.home) {
            // To support having a back arrow on the page

            if (this.doUnsavedChangesExist()) {
                // If we have unsaved changes, don't go back right away but
                // instead let the user decide
                showUnsavedChangesAlertAndExitActivity();
            } else {
                getOnBackPressedDispatcher().onBackPressed();
            }
            return true;
        } else if (itemId == R.id.toggle_search) {
            toggleSearchVisibility();
            return true;
        } else if (itemId == R.id.toggle_coin_filter) {
            // Show filter selection menu
            showFilterMenu();
            return true;
        } else if (itemId == R.id.add_coin_button) {
            // Show add coin prompt
            showCoinCreateOrRenamePrompt(0, true);
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Updates the collection name when the user renames a collection
     *
     * @param newCollectionName Name of the new collection
     */
    private void updateCollectionName(String newCollectionName) {

        String oldCollectionName = mCollectionName;

        // Do nothing if the name isn't actually changed
        if (newCollectionName.equals(oldCollectionName)) {
            return;
        }

        // Make sure the new name isn't taken and is valid
        int checkNameResult;
        try (UiThreadDiskAccess ignored = new UiThreadDiskAccess()) {
            checkNameResult = mDbAdapter.checkCollectionName(newCollectionName);
        }
        if (checkNameResult != -1) {
            Toast.makeText(this, mRes.getString(checkNameResult), Toast.LENGTH_SHORT).show();
            return;
        }

        // Perform all actions needed to rename the collection

        // Update database
        try (UiThreadDiskAccess ignored = new UiThreadDiskAccess()) {
            mDbAdapter.updateCollectionName(oldCollectionName, newCollectionName);
        } catch (SQLException e) {
            showCancelableAlert(mRes.getString(R.string.error_updating_database));
        }

        // Update app state
        SharedPreferences mainPreferences = getMainPreferences();
        SharedPreferences.Editor editor = mainPreferences.edit();
        boolean isLocked = mainPreferences.getBoolean(oldCollectionName + IS_LOCKED, false);
        editor.remove(oldCollectionName + IS_LOCKED);
        editor.putBoolean(newCollectionName + IS_LOCKED, isLocked);
        
        // Transfer coin filter preference
        int coinFilter = mainPreferences.getInt(oldCollectionName + COIN_FILTER, FILTER_SHOW_ALL);
        editor.remove(oldCollectionName + COIN_FILTER);
        editor.putInt(newCollectionName + COIN_FILTER, coinFilter);

        // Transfer search visibility preference
        boolean searchVisible = mainPreferences.getBoolean(oldCollectionName + SEARCH_VISIBLE, false);
        editor.remove(oldCollectionName + SEARCH_VISIBLE);
        editor.putBoolean(newCollectionName + SEARCH_VISIBLE, searchVisible);
        
        editor.apply();

        // Update current view
        mCollectionName = newCollectionName;
        mCoinSlotAdapter.setTableName(newCollectionName);
        this.setTitle(newCollectionName);
    }

    /**
     * Update the coin name/mint details
     *
     * @param coinSlot coin slot to update
     * @param coinName new name for the coin
     * @param coinMint new mint mark for the coin
     * @param imageId image id for the coin
     */
    public void updateCoinDetails(CoinSlot coinSlot, String coinName, String coinMint, int imageId) {

        // Do nothing if the name/mint isn't actually changed
        if (coinName.equals(coinSlot.getIdentifier()) && coinMint.equals(coinSlot.getMint())
            && (imageId == coinSlot.getImageId())) {
            return;
        }

        // Update the coin in the coin list. The database update reads the new
        // values from the coin, so set them first and put the old ones back if
        // the update fails
        String oldName = coinSlot.getIdentifier();
        String oldMint = coinSlot.getMint();
        int oldImageId = coinSlot.getImageId();
        coinSlot.setIdentifier(coinName);
        coinSlot.setMint(coinMint);
        coinSlot.setImageId(imageId);
        try (UiThreadDiskAccess ignored = new UiThreadDiskAccess()) {
            mDbAdapter.updateCoinNameMintImage(mCollectionName, coinSlot);
        } catch (SQLException e) {
            coinSlot.setIdentifier(oldName);
            coinSlot.setMint(oldMint);
            coinSlot.setImageId(oldImageId);
            showCancelableAlert(mRes.getString(R.string.error_updating_coin));
            return;
        }

        // Update the view
        mCoinSlotAdapter.notifyDataSetChanged();
    }

    /**
     * Add the coin with name/mint
     *
     * @param newName  coin name
     * @param coinMint coin mint
     * @param imageId  coin image id
     */
    public void addNewCoin(String newName, String coinMint, int imageId) {
        CoinSlot newCoinSlot;
        try (UiThreadDiskAccess ignored = new UiThreadDiskAccess()) {
            int sortOrder = mDbAdapter.getNextCoinSortOrder(mCollectionName);
            // Mark as custom coin since it wasn't added when the collection was created
            newCoinSlot = new CoinSlot(newName, coinMint, sortOrder, imageId, true);
            // Insert the new coin into the database
            mDbAdapter.addCoinSlotToCollection(newCoinSlot, mCollectionName, true, mOriginalCoinList.size() + 1);
        } catch (SQLException e) {
            showCancelableAlert(mRes.getString(R.string.error_editing_coin));
            return;
        }
        // Insert the new coin and update the view
        mOriginalCoinList.add(newCoinSlot);
        mCoinSlotAdapter.setFilter(mCoinFilter); // Refresh filter to update filtered list
        mCoinList = mCoinSlotAdapter.getFilteredCoinList(); // Update reference
        updateFilterStatusIndicator(); // Update filter status counts
        scrollToIndex(mCoinList.size() - 1, 0, true);
    }

    /**
     * Get the position that the user was at for convenience
     * <a href="http://stackoverflow.com/questions/3014089/maintain-save-restore-scroll-position-when-returning-to-a-listview">Stack Overflow</a>
     *
     * @param view to capture position from
     */
    private static Integer[] getAbsListViewPosition(AbsListView view) {
        int index = view.getFirstVisiblePosition();
        View v = view.getChildAt(0);
        int top = (v == null) ? 0 : v.getTop();
        return new Integer[]{index, top};
    }

    /**
     * Prompts the user to rename the collection
     */
    private void showCollectionRenamePrompt() {
        showDialogFragment(TextInputDialogFragment.newInstance(
                REQUEST_KEY_COLLECTION_PAGE, REQUEST_RENAME_COLLECTION,
                mRes.getString(R.string.select_collection_name), mCollectionName, null), TAG_TEXT_INPUT);
    }

    /**
     * @return true if a collection has unsaved changes (only possible in advanced view)
     */
    private boolean doUnsavedChangesExist() {

        if (mDisplayType == ADVANCED_DISPLAY) {
            // There are probably better ways to do this check, but this one is easy
            TextView unsavedChangesView = this.findViewById(R.id.unsaved_message_textview);
            return (unsavedChangesView.getVisibility() == View.VISIBLE);
        } else {
            // In the simple view, there will never be unsaved changes
            return false;
        }
    }

    /**
     * Set up the OnBackPressedCallback to handle unsaved changes in the advanced view.
     * Replaces the legacy onKeyDown(KEYCODE_BACK) approach which no longer works
     * with predictive back enabled (Android 16 / SDK 36).
     */
    private void setupBackPressedCallback() {
        mBackPressedCallback = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                if (doUnsavedChangesExist()) {
                    showUnsavedChangesAlertAndExitActivity();
                } else {
                    // No unsaved changes - disable this callback and re-dispatch
                    // so the default back behavior (finish activity) runs
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        };
        getOnBackPressedDispatcher().addCallback(this, mBackPressedCallback);
    }

    /* We have one problem, specifically with the advancedView, where all of the
     * state is stored inside lists in the instance.  Normally, on an orientation
     * change or something, onDestroy and then onCreate would be called, destroying
     * the CoinSlotAdapter instance and all the state with it.  To prevent this,
     * we want to save off this object and use it for the newly created view.
     * http://stackoverflow.com/questions/7088816/my-views-are-being-reset-on-orientation-change
     * http://stackoverflow.com/questions/4249897/how-to-send-objects-through-bundle
     */

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);

        // In the advanced view, if we change orientation or something we need
        // to save off the lists storing the uncommitted changes of coin grades,
        // coin quantities, and coin notes.  This is pretty hacked together,
        // so fix sometime, maybe

        // Save off position of listview/gridview
        Integer[] viewPos;
        AbsListView listView;
        if (mDisplayType == ADVANCED_DISPLAY) {
            // Finally, save off the position of the listview
            listView = findViewById(R.id.advanced_collection_page);
        } else {
            listView = findViewById(R.id.standard_collection_page);
        }
        if (listView != null) {
            viewPos = getAbsListViewPosition(listView);
        } else {
            // The list layout hasn't been inflated yet - setContentView() is
            // deferred until the collection has been loaded, so if the
            // activity is stopped before then there is no view to query. Fall
            // back to the last known position from onCreate()
            viewPos = new Integer[]{mViewIndex, mViewPosition};
        }

        // Save off these lists that may have unsaved user data
        // Save the original coin list, not the filtered one, to avoid double-filtering after rotation
        outState.putParcelableArrayList(COIN_LIST, mOriginalCoinList);
        outState.putInt(VIEW_INDEX, viewPos[0]);
        outState.putInt(VIEW_POSITION, viewPos[1]);
        outState.putString(COLLECTION_NAME, mCollectionName);
        // The filter and display type are only known once the page is set up
        if (mOriginalCoinList != null) {
            // Also save the filter state to ensure it's preserved
            outState.putInt(COIN_FILTER_STATE, mCoinFilter);
            // Tells loadCollection() that this state is complete, so it doesn't have to
            // load anything
            outState.putInt(DISPLAY_TYPE, mDisplayType);
        }
    }

    /**
     * Displays to the user that the collection is locked
     */
    private void showLockedMessage() {
        String text = mRes.getString(R.string.collection_locked);
        Toast toast = Toast.makeText(CollectionPage.this, text, Toast.LENGTH_SHORT);
        toast.show();
    }

    /**
     * Checks whether this collection is locked, which blocks any action that
     * would change it
     *
     * @param showMessage if true, tells the user why the action was blocked
     * @return true if the collection is locked
     */
    private boolean isCollectionLocked(boolean showMessage) {
        SharedPreferences mainPreferences = getMainPreferences();
        boolean isLocked = mainPreferences.getBoolean(mCollectionName + IS_LOCKED, false);
        if (isLocked && showMessage) {
            showLockedMessage();
        }
        return isLocked;
    }

    /**
     * Display message to save changes before performing an advanced action
     */
    private void showSaveChangesMessage() {
        String text = mRes.getString(R.string.save_changes_first);
        Toast toast = Toast.makeText(CollectionPage.this, text, Toast.LENGTH_LONG);
        toast.show();
    }

    /**
     * Show an alert that changes aren't saved before changing views
     */
    public void showUnsavedChangesAlertViewChange() {
        showDialogFragment(MessageDialogFragment.newAcknowledgeInstance(
                REQUEST_KEY_COLLECTION_PAGE, REQUEST_NONE,
                mRes.getString(R.string.dialog_unsaved_changes_change_views),
                R.string.okay, null), TAG_MESSAGE);
    }

    /**
     * Show an alert that changes aren't saved before exiting activity
     */
    public void showUnsavedChangesAlertAndExitActivity() {
        showDialogFragment(ConfirmationDialogFragment.newInstance(
                REQUEST_KEY_COLLECTION_PAGE, REQUEST_UNSAVED_CHANGES_EXIT_PAGE,
                null, mRes.getString(R.string.dialog_unsaved_changes_exit),
                R.string.okay, R.string.cancel, null), TAG_CONFIRMATION);
    }

    /**
     * Toggle whether a given coin slot is collected or not
     *
     * @param coinSlot the CoinSlot to update
     */
    private void toggleCoinSlotInCollection(CoinSlot coinSlot) {
        if (!isCollectionLocked(true)) {
            // Save current scroll position before making changes
            Integer[] savedScrollPosition;
            if (mDisplayType == SIMPLE_DISPLAY) {
                GridView gridview = findViewById(R.id.standard_collection_page);
                savedScrollPosition = getAbsListViewPosition(gridview);
            } else {
                ListView listview = findViewById(R.id.advanced_collection_page);
                savedScrollPosition = getAbsListViewPosition(listview);
            }
            
            // Find the current position of the coin being toggled for smarter scroll restoration
            int coinPositionInCurrentList = mCoinSlotAdapter.getPositionInFilteredList(coinSlot);
            
            // Preference doesn't exist or Collection is unlocked. Update the
            // database first so a failed write leaves the displayed state alone
            try (UiThreadDiskAccess ignored = new UiThreadDiskAccess()) {
                mDbAdapter.toggleInCollection(mCollectionName, coinSlot);
            } catch (SQLException e) {
                showCancelableAlert(mRes.getString(R.string.error_updating_database));
                return;
            }

            // Update the coin's collection status
            boolean oldValue = coinSlot.isInCollection();
            coinSlot.setInCollection(!oldValue);
            
            // Since the adapter holds the original list, the change is automatically reflected
            // Just reapply the current filter to update the filtered view
            mCoinSlotAdapter.setFilter(mCoinFilter);
            mCoinList = mCoinSlotAdapter.getFilteredCoinList();
            
            // Update filter status indicator
            updateFilterStatusIndicator();
            
            // Restore scroll position intelligently
            restoreScrollPositionAfterFilterChange(savedScrollPosition, coinSlot, coinPositionInCurrentList);
        }
    }

    /**
     * Makes a copy of the coin slot in the collection
     *
     * @param coinSlot the CoinSlot to copy
     */
    public void copyCoinSlot(CoinSlot coinSlot, int coinListInsertIndex) {
        if (!isCollectionLocked(true)) {
            // Create the new coin slot
            // - copy() also sets the sort order to original + 1
            // - Mark as custom coin since it wasn't added when the collection was created
            CoinSlot newCoinSlot = coinSlot.copy(coinSlot.getIdentifier(), coinSlot.getMint(), true);
            try (UiThreadDiskAccess ignored = new UiThreadDiskAccess()) {
                // Update the sort order in the database and coin list
                mDbAdapter.updateCoinSortOrderForInsert(mCollectionName, newCoinSlot.getSortOrder());
                for (CoinSlot currCoinSlot : mOriginalCoinList) {
                    if (currCoinSlot.getSortOrder() >= newCoinSlot.getSortOrder()) {
                        currCoinSlot.setSortOrder(currCoinSlot.getSortOrder() + 1);
                    }
                }

                // Insert the new coin into the database
                mDbAdapter.addCoinSlotToCollection(newCoinSlot, mCollectionName, true, mOriginalCoinList.size() + 1);
            } catch (SQLException e) {
                showCancelableAlert(mRes.getString(R.string.error_copying_coin));
                return;
            }

            // Insert the new coin and update the view
            mOriginalCoinList.add(coinListInsertIndex, newCoinSlot);
            mCoinSlotAdapter.setFilter(mCoinFilter); // Refresh filter to update filtered list
            mCoinList = mCoinSlotAdapter.getFilteredCoinList(); // Update reference
            updateFilterStatusIndicator(); // Update filter status counts
        }
    }

    /**
     * Deletes the coin slot in the collection at a given position
     *
     * @param position the CoinSlot index to delete
     */
    public void deleteCoinSlotAtPosition(int position) {
        // Ignore stale positions from actions that raced with a list change
        if (position < 0 || position >= mCoinList.size()) {
            return;
        }

        if (!isCollectionLocked(true)) {
            // Delete the coin from the database first, so a failed delete
            // leaves the coin lists matching the database
            CoinSlot coinSlot = mCoinList.get(position);
            try (UiThreadDiskAccess ignored = new UiThreadDiskAccess()) {
                mDbAdapter.removeCoinSlotFromCollection(coinSlot, mCollectionName, mOriginalCoinList.size() - 1);
            } catch (SQLException e) {
                showCancelableAlert(mRes.getString(R.string.error_delete_coin));
                return;
            }

            // Delete the coin from the coin list
            mCoinList.remove(position);
            // Also remove the exact same instance from the original list. An
            // equals-based remove could drop a different equal-by-equals
            // duplicate (e.g. from a copy), diverging the UI from the database
            for (Iterator<CoinSlot> it = mOriginalCoinList.iterator(); it.hasNext(); ) {
                if (it.next() == coinSlot) {
                    it.remove();
                    break;
                }
            }
            
            // Refresh the filter to update the filtered list
            mCoinSlotAdapter.setFilter(mCoinFilter);
            mCoinList = mCoinSlotAdapter.getFilteredCoinList(); // Update reference
            updateFilterStatusIndicator(); // Update filter status counts

            // Update the view
            mCoinSlotAdapter.notifyDataSetChanged();
        }
    }

    /**
     * Prompts the user to create or rename a coin
     *
     * @param position      the CoinSlot index to update
     * @param createNewCoin if true, creates a new coin at the end of the list
     */
    // Package-visible so unit tests can open create vs edit and assert the title (#516).
    void showCoinCreateOrRenamePrompt(int position, boolean createNewCoin) {
        if (isCollectionLocked(true)) {
            return;
        }
        // Identify the coin by its database id rather than by list position or
        // object identity - the list is rebuilt when this activity is recreated,
        // so only the database id still refers to the same coin afterwards
        final CoinSlot editCoinSlot = !createNewCoin ? mCoinList.get(position) : null;
        Bundle payload = new Bundle();
        payload.putBoolean(PAYLOAD_CREATE_NEW_COIN, createNewCoin);
        payload.putLong(PAYLOAD_COIN_DATABASE_ID,
                (editCoinSlot != null) ? editCoinSlot.getDatabaseId() : 0);
        // Add Coin and Edit share this dialog; use the matching title so a
        // blank create form is not labelled "Edit coin details" (#516).
        String title = mRes.getString(createNewCoin ? R.string.add_coin : R.string.edit_coin_info);
        showDialogFragment(CoinEditDialogFragment.newInstance(
                REQUEST_KEY_COLLECTION_PAGE, REQUEST_EDIT_COIN,
                title, editCoinSlot,
                mCollectionTypeIndex, payload), TAG_COIN_EDIT);
    }

    /**
     * Applies the result of the coin create/edit dialog
     *
     * @param result the values entered by the user
     */
    private void applyCoinEditResult(Bundle result) {
        Bundle payload = result.getBundle(KEY_PAYLOAD);
        if (payload == null) {
            return;
        }
        // The collection may have been locked while the dialog was open
        if (isCollectionLocked(true)) {
            return;
        }
        String newName = result.getString(KEY_COIN_NAME, "");
        String newMint = result.getString(KEY_COIN_MINT, "");
        int imageId = result.getInt(KEY_COIN_IMAGE_ID, -1);
        if (newName.isEmpty()) {
            Toast.makeText(CollectionPage.this, mRes.getString(R.string.dialog_enter_coin_name), Toast.LENGTH_SHORT).show();
            return;
        }
        if (payload.getBoolean(PAYLOAD_CREATE_NEW_COIN, false)) {
            addNewCoin(newName, newMint, imageId);
            return;
        }
        // The coin may have been deleted while the dialog was open
        CoinSlot editCoinSlot = getCoinSlotByDatabaseId(payload.getLong(PAYLOAD_COIN_DATABASE_ID, 0));
        if (editCoinSlot != null) {
            updateCoinDetails(editCoinSlot, newName, newMint, imageId);
        }
    }

    /**
     * Finds a coin slot by its database id, which stays valid across a
     * configuration change unlike a list position or an object reference
     *
     * @param databaseId the coin's database id
     * @return the CoinSlot, or null if it is no longer displayed
     */
    private CoinSlot getCoinSlotByDatabaseId(long databaseId) {
        if (databaseId == 0) {
            return null;
        }
        for (CoinSlot coinSlot : mCoinList) {
            if (coinSlot.getDatabaseId() == databaseId) {
                return coinSlot;
            }
        }
        return null;
    }

    /**
     * Finds a coin slot's current index in the filtered coin list by object
     * identity. Equal-by-equals duplicates (e.g. from a copy, which shares the
     * identifier and mint) make an equals-based lookup ambiguous, so match the
     * exact instance instead
     *
     * @param coinSlot the CoinSlot to locate
     * @return the index in mCoinList, or -1 if not present
     */
    private int getCoinListIndexByIdentity(CoinSlot coinSlot) {
        for (int i = 0; i < mCoinList.size(); i++) {
            if (mCoinList.get(i) == coinSlot) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Display additional actions list
     *
     * @param position the CoinSlot index to update
     */
    public void promptCoinSlotActions(int position) {
        // Ignore positions outside the current list
        if (position < 0 || position >= mCoinList.size()) {
            return;
        }

        // Populate a menu of actions for the collection
        String[] actionsList = new String[NUM_ACTIONS];
        actionsList[ACTIONS_TOGGLE] = mRes.getString(R.string.toggle_collected);
        actionsList[ACTIONS_EDIT] = mRes.getString(R.string.edit);
        actionsList[ACTIONS_COPY] = mRes.getString(R.string.copy);
        actionsList[ACTIONS_DELETE] = mRes.getString(R.string.delete);
        // Identify the coin by its database id, which survives this activity
        // being recreated while the dialog is open
        Bundle payload = new Bundle();
        payload.putLong(PAYLOAD_COIN_DATABASE_ID, mCoinList.get(position).getDatabaseId());
        showDialogFragment(ListChoiceDialogFragment.newInstance(
                REQUEST_KEY_COLLECTION_PAGE, REQUEST_COIN_ACTIONS,
                mRes.getString(R.string.coin_actions), actionsList, payload), TAG_LIST_CHOICE);
    }

    /**
     * Performs the action the user picked from the coin actions list
     *
     * @param result the selection made by the user
     */
    private void applyCoinSlotAction(Bundle result) {
        Bundle payload = result.getBundle(KEY_PAYLOAD);
        if (payload == null) {
            return;
        }

        // Currently if there are unsaved changes, block any of these actions from
        // occurring, because the methods don't yet support delayed updating of
        // the database (they take effect right away). A cleaner user experience
        // would be for all of these changes to happen 'unsaved' (only to the
        // data structure) and to committed to the DB when the save is performed.
        if (doUnsavedChangesExist()) {
            showSaveChangesMessage();
            return;
        }

        // The list may have changed while the dialog was open (filter change,
        // prior delete, or this activity being recreated), so re-resolve the
        // coin and bail if it's no longer displayed
        CoinSlot actionCoinSlot = getCoinSlotByDatabaseId(payload.getLong(PAYLOAD_COIN_DATABASE_ID, 0));
        if (actionCoinSlot == null) {
            return;
        }
        final int actionPosition = getCoinListIndexByIdentity(actionCoinSlot);

        switch (result.getInt(KEY_SELECTED_INDEX, -1)) {
            case ACTIONS_TOGGLE: {
                // Toggle collected or not
                toggleCoinSlotInCollection(actionCoinSlot);
                break;
            }
            case ACTIONS_EDIT: {
                // Launch edit view
                showCoinCreateOrRenamePrompt(actionPosition, false);
                break;
            }
            case ACTIONS_COPY: {
                // Perform copy
                copyCoinSlot(actionCoinSlot, actionPosition + 1);
                break;
            }
            case ACTIONS_DELETE: {
                // Perform delete
                deleteCoinSlotAtPosition(actionPosition);
                break;
            }
        }
    }

    /**
     * Sets the coin view to a specific index and position in the list
     *
     * @param index        view index to scroll to
     * @param position     position offset (only used for advanced view)
     * @param smoothScroll if true, does a smooth scroll to the position
     */
    private void scrollToIndex(int index, int position, boolean smoothScroll) {
        if (mDisplayType == SIMPLE_DISPLAY) {
            GridView gridview = findViewById(R.id.standard_collection_page);
            if (smoothScroll) {
                gridview.smoothScrollToPosition(index);
            } else {
                gridview.setSelection(index);
            }
        } else if (mDisplayType == ADVANCED_DISPLAY) {
            ListView listview = findViewById(R.id.advanced_collection_page);
            if (smoothScroll) {
                listview.smoothScrollToPosition(index);
            } else {
                listview.setSelectionFromTop(index, position);
            }
        }
    }

    /**
     * Apply the current coin filter to create a filtered list for display
     */
    public void applyCurrentFilter() {
        if (mCoinSlotAdapter != null) {
            mCoinSlotAdapter.setFilter(mCoinFilter);
            mCoinList = mCoinSlotAdapter.getFilteredCoinList();
            // Update filter status indicator
            updateFilterStatusIndicator();
        }
    }

    /**
     * Setup the filter status indicator view and its click handler
     */
    private void setupFilterStatusIndicator() {
        TextView filterStatusView = findViewById(R.id.filter_status_indicator);
        if (filterStatusView != null) {
            filterStatusView.setOnClickListener(v -> showFilterMenu());
            updateFilterStatusIndicator();
        }
    }

    /**
     * Update the filter status indicator visibility and text based on current filter
     */
    public void updateFilterStatusIndicator() {
        TextView filterStatusView = findViewById(R.id.filter_status_indicator);
        if (filterStatusView == null || mCoinSlotAdapter == null) {
            return;
        }

        if (mCoinFilter == FILTER_SHOW_ALL) {
            // Hide the indicator when showing all coins
            filterStatusView.setVisibility(View.GONE);
        } else {
            // Show the indicator with appropriate text and counts
            filterStatusView.setVisibility(View.VISIBLE);
            
            int totalCoins = mOriginalCoinList.size();
            int filteredCoins = mCoinList.size();
            
            String statusText;
            if (mCoinFilter == FILTER_SHOW_COLLECTED) {
                statusText = mRes.getString(R.string.filter_status_collected, filteredCoins, totalCoins);
            } else { // FILTER_SHOW_MISSING
                statusText = mRes.getString(R.string.filter_status_missing, filteredCoins, totalCoins);
            }
            
            filterStatusView.setText(statusText);
        }
    }

    /**
     * Intelligently restore scroll position after a filter change or coin toggle
     * @param savedScrollPosition The original scroll position [index, top]
     * @param toggledCoin The coin that was toggled (null if this was just a filter change)
     * @param originalCoinPosition The position of the toggled coin in the previous list
     */
    private void restoreScrollPositionAfterFilterChange(Integer[] savedScrollPosition, CoinSlot toggledCoin, int originalCoinPosition) {
        if (savedScrollPosition == null || mCoinSlotAdapter == null || mCoinSlotAdapter.getCount() == 0) {
            return;
        }
        
        int targetIndex = 0;
        int targetTop = 0;
        
        // If a coin was toggled, try to find its new position or stay near where it was
        if (toggledCoin != null) {
            int newCoinPosition = mCoinSlotAdapter.getPositionInFilteredList(toggledCoin);
            if (newCoinPosition != -1) {
                // The coin is still visible, scroll to show it
                targetIndex = newCoinPosition;
                targetTop = savedScrollPosition[1]; // Try to maintain same top offset
            } else {
                // The coin is no longer visible due to filtering
                // Try to maintain relative position based on list size changes
                if (originalCoinPosition != -1 && savedScrollPosition[0] < mCoinList.size()) {
                    // Use the original scroll position if it's still valid
                    targetIndex = Math.min(savedScrollPosition[0], mCoinList.size() - 1);
                    targetTop = savedScrollPosition[1];
                } else {
                    // Calculate proportional position in the new list
                    int originalListSize = mOriginalCoinList.size();
                    if (originalListSize > 0) {
                        double relativePosition = (double) savedScrollPosition[0] / originalListSize;
                        targetIndex = Math.min((int) (relativePosition * mCoinList.size()), mCoinList.size() - 1);
                        targetTop = savedScrollPosition[1];
                    }
                }
            }
        } else {
            // No specific coin was toggled, try to maintain the original position
            targetIndex = Math.min(savedScrollPosition[0], mCoinList.size() - 1);
            targetTop = savedScrollPosition[1];
        }
        
        // Apply the scroll position
        scrollToIndex(targetIndex, targetTop, false);
    }

    /**
     * Toggles the visibility of the search view and saves the preference
     */
    public void toggleSearchVisibility() {
        SearchView searchView = findViewById(R.id.search_view);
        if (searchView != null) {
            boolean isVisible = searchView.getVisibility() == View.VISIBLE;
            int newVisibility = isVisible ? View.GONE : View.VISIBLE;
            searchView.setVisibility(newVisibility);

            // If hiding search, also clear the search query
            if (newVisibility == View.GONE) {
                searchView.setQuery("", false);
                mCoinSlotAdapter.setSearchQuery("");
            }

            // Save preference
            SharedPreferences prefs = getMainPreferences();
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean(mCollectionName + SEARCH_VISIBLE, !isVisible);
            editor.apply();
        }
    }

    /**
     * Show a menu to select the coin filter state
     */
    private void showFilterMenu() {
        String[] filterOptions = new String[3];
        filterOptions[FILTER_SHOW_ALL] = mRes.getString(R.string.show_all_coins);
        filterOptions[FILTER_SHOW_COLLECTED] = mRes.getString(R.string.show_collected_coins);
        filterOptions[FILTER_SHOW_MISSING] = mRes.getString(R.string.show_missing_coins);

        showDialogFragment(ListChoiceDialogFragment.newInstance(
                REQUEST_KEY_COLLECTION_PAGE, REQUEST_COIN_FILTER,
                mRes.getString(R.string.filter_dialog_title), filterOptions, null), TAG_LIST_CHOICE);
    }

    @Override
    public void onDialogResult(int requestId, Bundle result) {
        // A dialog restored after process death can be answered before the
        // collection has been loaded (or after that was skipped because the
        // database couldn't be opened), leaving no coin list and no content view
        // to act on. Drop this page's results until the page is set up
        if (mSetupFromDatabasePending || mCoinList == null) {
            switch (requestId) {
                case REQUEST_RENAME_COLLECTION:
                case REQUEST_UNSAVED_CHANGES_EXIT_PAGE:
                case REQUEST_EDIT_COIN:
                case REQUEST_COIN_ACTIONS:
                case REQUEST_COIN_FILTER: {
                    return;
                }
            }
        }
        switch (requestId) {
            case REQUEST_RENAME_COLLECTION: {
                String newName = result.getString(KEY_TEXT, "");
                if (newName.isEmpty()) {
                    Toast.makeText(CollectionPage.this, mRes.getString(R.string.dialog_enter_collection_name), Toast.LENGTH_SHORT).show();
                    break;
                }
                updateCollectionName(newName);
                break;
            }
            case REQUEST_UNSAVED_CHANGES_EXIT_PAGE: {
                finish();
                break;
            }
            case REQUEST_EDIT_COIN: {
                applyCoinEditResult(result);
                break;
            }
            case REQUEST_COIN_ACTIONS: {
                applyCoinSlotAction(result);
                break;
            }
            case REQUEST_COIN_FILTER: {
                int selectedFilter = result.getInt(KEY_SELECTED_INDEX, -1);
                // Only apply filter if it's different from current
                if (selectedFilter >= 0 && selectedFilter != mCoinFilter) {
                    applyFilterState(selectedFilter);
                }
                break;
            }
            default: {
                super.onDialogResult(requestId, result);
                break;
            }
        }
    }
    
    /**
     * Apply the specified filter state and update the display
     */
    private void applyFilterState(int newFilter) {
        // Save current scroll position before making changes
        Integer[] savedScrollPosition;
        if (mDisplayType == SIMPLE_DISPLAY) {
            GridView gridview = findViewById(R.id.standard_collection_page);
            savedScrollPosition = getAbsListViewPosition(gridview);
        } else {
            ListView listview = findViewById(R.id.advanced_collection_page);
            savedScrollPosition = getAbsListViewPosition(listview);
        }
        
        // Set the new filter state
        mCoinFilter = newFilter;
        
        // Save the new filter state
        SharedPreferences filterPreferences = getMainPreferences();
        SharedPreferences.Editor editor = filterPreferences.edit();
        editor.putInt(mCollectionName + COIN_FILTER, mCoinFilter);
        editor.apply();
        
        // Apply the filter to the adapter
        if (mCoinSlotAdapter != null) {
            mCoinSlotAdapter.setFilter(mCoinFilter);
            mCoinList = mCoinSlotAdapter.getFilteredCoinList();
        }
        
        // Update filter status indicator
        updateFilterStatusIndicator();
        
        // Restore scroll position after filter change
        restoreScrollPositionAfterFilterChange(savedScrollPosition, null, -1);
        
        // Update the menu to show the new filter state
        invalidateOptionsMenu();
    }
}
