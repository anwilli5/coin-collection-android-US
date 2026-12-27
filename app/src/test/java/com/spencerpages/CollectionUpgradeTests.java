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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;

import com.coincollection.CoinPageCreator;
import com.coincollection.CoinSlot;
import com.coincollection.CollectionInfo;
import com.coincollection.CollectionListInfo;
import com.coincollection.MainActivity;
import com.coincollection.helper.ParcelableHashMap;
import com.spencerpages.collections.AllNickels;
import com.spencerpages.collections.AmericanEagleSilverDollars;
import com.spencerpages.collections.AmericanInnovationDollars;
import com.spencerpages.collections.AmericanWomenQuarters;
import com.spencerpages.collections.Cartwheels;
import com.spencerpages.collections.CladQuarters;
import com.spencerpages.collections.CoinSets;
import com.spencerpages.collections.BasicDimes;
import com.spencerpages.collections.BasicHalfDollars;
import com.spencerpages.collections.BasicInnovationDollars;
import com.spencerpages.collections.BasicQuarters;
import com.spencerpages.collections.EarlyDimes;
import com.spencerpages.collections.EarlyDollars;
import com.spencerpages.collections.EarlyHalfDollars;
import com.spencerpages.collections.EarlyQuarters;
import com.spencerpages.collections.EisenhowerDollar;
import com.spencerpages.collections.FirstSpouseGoldCoins;
import com.spencerpages.collections.HalfCents;
import com.spencerpages.collections.HalfDimes;
import com.spencerpages.collections.JeffersonNickels;
import com.spencerpages.collections.KennedyHalfDollars;
import com.spencerpages.collections.LargeCents;
import com.spencerpages.collections.LincolnCents;
import com.spencerpages.collections.NationalParkQuarters;
import com.spencerpages.collections.NativeAmericanDollars;
import com.spencerpages.collections.PresidentialDollars;
import com.spencerpages.collections.RooseveltDimes;
import com.spencerpages.collections.SilverDimes;
import com.spencerpages.collections.SilverHalfDollars;
import com.spencerpages.collections.SilverQuarters;
import com.spencerpages.collections.SmallCents;
import com.spencerpages.collections.SmallDollars;
import com.spencerpages.collections.SusanBAnthonyDollars;
import com.spencerpages.collections.Trimes;
import com.spencerpages.collections.TwentyCents;
import com.spencerpages.collections.TwoCents;
import com.spencerpages.collections.WashingtonQuarters;
import com.spencerpages.collections.WestPoint;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Per-collection upgrade tests from hand-built old databases.
 *
 * <p>Tests using createV1Collection() write a database at version 1, the oldest the upgrade
 * code handles. Authentic data from the first app version in this repository (database
 * version 8) is tested by CollectionUpgradeV1FixtureTests instead; the version 1 tests here
 * remain because they run version-gated upgrade steps that data can't reach.
 */
@RunWith(RobolectricTestRunner.class)
public class CollectionUpgradeTests extends BaseTestCase {

    /**
     * For AmericanEagleSilverDollars
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_AmericanEagleSilverDollarsUpgrade() {

        // Test Parameters
        CollectionInfo collection = new AmericanEagleSilverDollars();
        String coinType = "American Eagle Silver Dollars";
        String collectionName = coinType + " Upgrade";
        int startYear = 1986;

        // Create V1 database and run upgrade
        TestDatabaseHelper testDbHelper = new TestDatabaseHelper(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        ArrayList<Object[]> coinList = new ArrayList<>();
        for (int i = startYear; i <= VERSION_1_YEAR; i++) {
            coinList.add(new Object[]{Integer.toString(i), "", 0});
        }
        createV1Collection(db, collectionName, coinType, coinList);
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For BasicInnovationDollars
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_BasicInnovationDollarsUpgrade() {

        // Test Parameters
        CollectionInfo collection = new BasicInnovationDollars();
        String coinType = "American Innovation Dollars";
        String collectionName = coinType + " Upgrade";

        // Create V1 database and run upgrade
        TestDatabaseHelper testDbHelper = new TestDatabaseHelper(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        ArrayList<Object[]> coinList = new ArrayList<>();
        coinList.add(new Object[]{"Introductory", "", 0});
        createV1Collection(db, collectionName, coinType, coinList);
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For EisenhowerDollar
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_EisenhowerDollarUpgrade() {

        // Test Parameters
        CollectionInfo collection = new EisenhowerDollar();
        String coinType = "Eisenhower Dollars";
        String collectionName = coinType + " Upgrade";
        int startYear = 1971;
        int endYear = 1978;

        // Create V1 database and run upgrade
        TestDatabaseHelper testDbHelper = new TestDatabaseHelper(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        ArrayList<Object[]> coinList = new ArrayList<>();
        for (int i = startYear; i <= endYear; i++) {
            if (i == 1975) {
                continue;
            }
            if (i == 1976) {
                coinList.add(new Object[]{"1776-1976", "", 0});
            } else {
                coinList.add(new Object[]{Integer.toString(i), "", 0});
            }
        }
        createV1Collection(db, collectionName, coinType, coinList);
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For FirstSpouseGoldCoins
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_FirstSpouseGoldCoinsUpgrade() {

        // Test Parameters
        CollectionInfo collection = new FirstSpouseGoldCoins();
        String coinType = "First Spouse Gold Coins";
        String collectionName = coinType + " Upgrade";

        // Create V1 database and run upgrade
        TestDatabaseHelper testDbHelper = new TestDatabaseHelper(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        ArrayList<Object[]> coinList = new ArrayList<>();
        coinList.add(new Object[]{"Martha Washington", "", 0});
        coinList.add(new Object[]{"Abigail Adams", "", 0});
        coinList.add(new Object[]{"Thomas Jefferson's Liberty", "", 0});
        coinList.add(new Object[]{"Dolley Madison", "", 0});
        coinList.add(new Object[]{"Elizabeth Monroe", "", 0});
        coinList.add(new Object[]{"Louisa Adams", "", 0});
        coinList.add(new Object[]{"Andrew Jackson's Liberty", "", 0});
        coinList.add(new Object[]{"Martin Van Buren's Liberty", "", 0});
        coinList.add(new Object[]{"Anna Harrison", "", 0});
        coinList.add(new Object[]{"Letitia Tyler", "", 0});
        coinList.add(new Object[]{"Julia Tyler", "", 0});
        coinList.add(new Object[]{"Sarah Polk", "", 0});
        coinList.add(new Object[]{"Margaret Taylor", "", 0});
        coinList.add(new Object[]{"Abigail Fillmore", "", 0});
        coinList.add(new Object[]{"Jane Pierce", "", 0});
        coinList.add(new Object[]{"James Buchanan's Liberty", "", 0});
        coinList.add(new Object[]{"Mary Todd Lincoln", "", 0});
        coinList.add(new Object[]{"Eliza Johnson", "", 0});
        coinList.add(new Object[]{"Julia Grant", "", 0});
        coinList.add(new Object[]{"Lucy Hayes", "", 0});
        coinList.add(new Object[]{"Lucretia Garfield", "", 0});
        createV1Collection(db, collectionName, coinType, coinList);
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For JeffersonNickels
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_JeffersonNickelsUpgrade() {

        // Test Parameters
        CollectionInfo collection = new JeffersonNickels();
        String coinType = "Nickels";
        String collectionName = coinType + " Upgrade";
        int startYear = 1938;

        // Create V1 database and run upgrade
        TestDatabaseHelper testDbHelper = new TestDatabaseHelper(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        ArrayList<Object[]> coinList = new ArrayList<>();
        for (int i = startYear; i <= VERSION_1_YEAR; i++) {
            if (i == 2004) {
                coinList.add(new Object[]{"Peace Medal", "", 0});
                coinList.add(new Object[]{"Keelboat", "", 0});
            } else if (i == 2005) {
                coinList.add(new Object[]{"American Bison", "", 0});
                coinList.add(new Object[]{"Ocean in View!", "", 0});
            } else {
                coinList.add(new Object[]{Integer.toString(i), "", 0});
            }
        }
        createV1Collection(db, collectionName, coinType, coinList);
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For BasicHalfDollars
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_BasicHalfDollarsUpgrade() {

        // Test Parameters
        CollectionInfo collection = new BasicHalfDollars();
        String coinType = "Half-Dollars";
        String collectionName = coinType + " Upgrade";
        int startYear = 1964;

        // Create V1 database and run upgrade
        TestDatabaseHelper testDbHelper = new TestDatabaseHelper(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        ArrayList<Object[]> coinList = new ArrayList<>();
        for (int i = startYear; i <= VERSION_1_YEAR; i++) {
            if (i == 1975) {
                continue;
            }
            if (i == 1976) {
                coinList.add(new Object[]{"1776-1976", "", 0});
            } else {
                coinList.add(new Object[]{Integer.toString(i), "", 0});
            }
        }
        createV1Collection(db, collectionName, coinType, coinList);
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For LincolnCents
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_LincolnCentsUpgrade() {

        // Test Parameters
        CollectionInfo collection = new LincolnCents();
        String coinType = "Pennies";
        String collectionName = coinType + " Upgrade";
        int startYear = 1909;

        // Create V1 database and run upgrade
        TestDatabaseHelper testDbHelper = new TestDatabaseHelper(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        ArrayList<Object[]> coinList = new ArrayList<>();
        for (int i = startYear; i <= VERSION_1_YEAR; i++) {
            if (i == 1909) {
                coinList.add(new Object[]{"1909 V.D.B", "", 0});
                coinList.add(new Object[]{Integer.toString(i), "", 0});
            } else if (i == 2009) {
                coinList.add(new Object[]{"Early Childhood", "", 0});
                coinList.add(new Object[]{"Formative Years", "", 0});
                coinList.add(new Object[]{"Professional Life", "", 0});
                coinList.add(new Object[]{"Presidency", "", 0});
            } else {
                coinList.add(new Object[]{Integer.toString(i), "", 0});
            }
        }
        createV1Collection(db, collectionName, coinType, coinList);
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For NationalParkQuarters
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_NationalParkQuartersUpgrade() {

        // Test Parameters
        CollectionInfo collection = new NationalParkQuarters();
        String coinType = "National Park Quarters";
        String collectionName = coinType + " Upgrade";

        // Create V1 database and run upgrade
        TestDatabaseHelper testDbHelper = new TestDatabaseHelper(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        ArrayList<Object[]> coinList = new ArrayList<>();
        coinList.add(new Object[]{"Hot Springs", "", 0});
        coinList.add(new Object[]{"Yellowstone", "", 0});
        coinList.add(new Object[]{"Yosemite", "", 0});
        coinList.add(new Object[]{"Grand Canyon", "", 0});
        coinList.add(new Object[]{"Mt. Hood", "", 0});
        coinList.add(new Object[]{"Gettysburg", "", 0});
        coinList.add(new Object[]{"Glacier", "", 0});
        coinList.add(new Object[]{"Olympic", "", 0});
        coinList.add(new Object[]{"Vicksburg", "", 0});
        coinList.add(new Object[]{"Chickasaw", "", 0});
        createV1Collection(db, collectionName, coinType, coinList);
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For NativeAmericanDollars
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_NativeAmericanDollarsUpgrade() {

        // Test Parameters
        CollectionInfo collection = new NativeAmericanDollars();
        String coinType = "Sacagawea Dollars";
        String collectionName = coinType + " Upgrade";
        int startYear = 2000;

        // Create V1 database and run upgrade
        TestDatabaseHelper testDbHelper = new TestDatabaseHelper(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        ArrayList<Object[]> coinList = new ArrayList<>();
        for (int i = startYear; i <= VERSION_1_YEAR; i++) {
            coinList.add(new Object[]{Integer.toString(i), "", 0});
        }
        createV1Collection(db, collectionName, coinType, coinList);
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For PresidentialDollars
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_PresidentialDollarsUpgrade() {

        // Test Parameters
        CollectionInfo collection = new PresidentialDollars();
        String coinType = "Presidential Dollars";
        String collectionName = coinType + " Upgrade";

        // Create V1 database and run upgrade
        TestDatabaseHelper testDbHelper = new TestDatabaseHelper(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        ArrayList<Object[]> coinList = new ArrayList<>();
        coinList.add(new Object[]{"George Washington", "", 0});
        coinList.add(new Object[]{"John Adams", "", 0});
        coinList.add(new Object[]{"Thomas Jefferson", "", 0});
        coinList.add(new Object[]{"James Madison", "", 0});
        coinList.add(new Object[]{"James Monroe", "", 0});
        coinList.add(new Object[]{"John Quincy Adams", "", 0});
        coinList.add(new Object[]{"Andrew Jackson", "", 0});
        coinList.add(new Object[]{"Martin Van Buren", "", 0});
        coinList.add(new Object[]{"William Henry Harrison", "", 0});
        coinList.add(new Object[]{"John Tyler", "", 0});
        coinList.add(new Object[]{"James K. Polk", "", 0});
        coinList.add(new Object[]{"Zachary Taylor", "", 0});
        coinList.add(new Object[]{"Millard Fillmore", "", 0});
        coinList.add(new Object[]{"Franklin Pierce", "", 0});
        coinList.add(new Object[]{"James Buchanan", "", 0});
        coinList.add(new Object[]{"Abraham Lincoln", "", 0});
        coinList.add(new Object[]{"Andrew Johnson", "", 0});
        coinList.add(new Object[]{"Ulysses S. Grant", "", 0});
        coinList.add(new Object[]{"Rutherford B. Hayes", "", 0});
        coinList.add(new Object[]{"James Garfield", "", 0});
        createV1Collection(db, collectionName, coinType, coinList);
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For BasicDimes
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_BasicDimesUpgrade() {

        // Test Parameters
        CollectionInfo collection = new BasicDimes();
        String coinType = "Dimes";
        String collectionName = coinType + " Upgrade";
        int startYear = 1946;

        // Create V1 database and run upgrade
        TestDatabaseHelper testDbHelper = new TestDatabaseHelper(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        ArrayList<Object[]> coinList = new ArrayList<>();
        for (int i = startYear; i <= VERSION_1_YEAR; i++) {
            coinList.add(new Object[]{Integer.toString(i), "", 0});
        }
        createV1Collection(db, collectionName, coinType, coinList);
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For SusanBAnthonyDollars
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_SusanBAnthonyDollarsUpgrade() {

        // Test Parameters
        CollectionInfo collection = new SusanBAnthonyDollars();
        String coinType = "Susan B. Anthony Dollars";
        String collectionName = coinType + " Upgrade";
        int startYear = 1979;
        int endYear = 1999;

        // Create V1 database and run upgrade
        TestDatabaseHelper testDbHelper = new TestDatabaseHelper(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        ArrayList<Object[]> coinList = new ArrayList<>();
        for (int i = startYear; i <= endYear; i++) {
            if (i > 1981 && i < 1999) {
                continue;
            }
            coinList.add(new Object[]{Integer.toString(i), "", 0});
        }
        createV1Collection(db, collectionName, coinType, coinList);
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For BasicQuarters
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_BasicQuartersUpgrade() {

        // Test Parameters
        CollectionInfo collection = new BasicQuarters();
        String coinType = "Quarters";
        String collectionName = coinType + " Upgrade";
        int startYear = 1932;
        int endYear = 1998;

        // Create V1 database and run upgrade
        TestDatabaseHelper testDbHelper = new TestDatabaseHelper(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        ArrayList<Object[]> coinList = new ArrayList<>();
        for (int i = startYear; i <= endYear; i++) {
            if (i == 1933 || i == 1975) {
                continue;
            }
            if (i == 1976) {
                coinList.add(new Object[]{"1776-1976", "", 0});
            } else {
                coinList.add(new Object[]{Integer.toString(i), "", 0});
            }
        }
        createV1Collection(db, collectionName, coinType, coinList);
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For BasicQuarters (V23 upgrade path)
     * - Tests that a V23 BasicQuarters collection with endYear=2021 (the V23-era STOP_YEAR)
     *   correctly receives the 2026 SemiQ coins on upgrade.
     */
    @Test
    public void test_BasicQuartersV23Upgrade() {

        // Test Parameters
        CollectionInfo collection = new BasicQuarters();
        String coinType = "Quarters";
        String collectionName = coinType + " V23 Upgrade";

        // Build a V23 coin list matching what a real V23 user would have had
        // (coins up to "Crossing the Delaware", endYear=2021)
        int startYear = 1932;
        int v23EndYear = 2021;
        ArrayList<Object[]> coinList = new ArrayList<>();
        for (int i = startYear; i <= v23EndYear; i++) {
            if (i == 1933 || i == 1975) {
                continue;
            }
            if (i > 1998 && i < 2021) {
                continue;
            }
            if (i == 2021) {
                coinList.add(new Object[]{"Crossing the Delaware", "", 0, -1});
            } else if (i == 1976) {
                coinList.add(new Object[]{"1776-1976", "", 0, -1});
            } else {
                coinList.add(new Object[]{Integer.toString(i), "", 0, -1});
            }
        }

        // Create V23 database with endYear=2021 (matching the real V23 STOP_YEAR)
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23Collection(db, collectionName, coinType, coinList, startYear, v23EndYear, 0, 0);
        db.close();
        testDbHelper.close();

        // Compare against a new database — should include 2026 SemiQ coins
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For AllNickels
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_AllNickelsUpgrade() {

        // Test Parameters
        CollectionInfo collection = new AllNickels();
        String coinType = "All Nickels";
        String collectionName = coinType + " Upgrade";

        // Create V23 database and run upgrade
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23FromPopulate(db, collection, coinType, collectionName, "2026");
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For AmericanInnovationDollars
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_AmericanInnovationDollarsUpgrade() {

        // Test Parameters
        CollectionInfo collection = new AmericanInnovationDollars();
        String coinType = "American Innovation Dollars w/ Proofs";
        String collectionName = coinType + " Upgrade";

        // Create V23 database and run upgrade
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23FromPopulate(db, collection, coinType, collectionName, "2026");
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For AmericanWomenQuarters
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_AmericanWomenQuartersUpgrade() {

        // Test Parameters
        CollectionInfo collection = new AmericanWomenQuarters();
        String coinType = "American Women Quarters";
        String collectionName = coinType + " Upgrade";

        // Create V1 database and run upgrade
        TestDatabaseHelper testDbHelper = new TestDatabaseHelper(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        ArrayList<Object[]> coinList = new ArrayList<>();
        coinList.add(new Object[]{"Maya Angelou", "", 0});
        coinList.add(new Object[]{"Dr. Sally Ride", "", 0});
        coinList.add(new Object[]{"Wilma Mankiller", "", 0});
        coinList.add(new Object[]{"Nina Otero-Warren", "", 0});
        coinList.add(new Object[]{"Anna May Wong", "", 0});
        createV1Collection(db, collectionName, coinType, coinList);
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For Cartwheels
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_CartwheelsUpgrade() {

        // Test Parameters
        CollectionInfo collection = new Cartwheels();
        String coinType = "Cartwheels";
        String collectionName = coinType + " Upgrade";

        // Create V23 database and run upgrade
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23FromPopulate(db, collection, coinType, collectionName, "2026");
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For CladQuarters
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_CladQuartersUpgrade() {

        // Test Parameters
        CollectionInfo collection = new CladQuarters();
        String coinType = "Clad Quarters";
        String collectionName = coinType + " Upgrade";

        // Create V23 database and run upgrade
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23FromPopulate(db, collection, coinType, collectionName, "2026");
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For CoinSets
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_CoinSetsUpgrade() {

        // Test Parameters
        CollectionInfo collection = new CoinSets();
        String coinType = "Coin Sets";
        String collectionName = coinType + " Upgrade";

        // Create V23 database and run upgrade
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23FromPopulate(db, collection, coinType, collectionName, "2026");
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For EarlyDimes
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_EarlyDimesUpgrade() {

        // Test Parameters
        CollectionInfo collection = new EarlyDimes();
        String coinType = "Early Dimes";
        String collectionName = coinType + " Upgrade";

        // Create V23 database and run upgrade
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23FromPopulate(db, collection, coinType, collectionName, null);
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For EarlyDollars
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_EarlyDollarsUpgrade() {

        // Test Parameters
        CollectionInfo collection = new EarlyDollars();
        String coinType = "Early Dollars";
        String collectionName = coinType + " Upgrade";

        // Create V23 database and run upgrade
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23FromPopulate(db, collection, coinType, collectionName, null);
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For EarlyHalfDollars
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_EarlyHalfDollarsUpgrade() {

        // Test Parameters
        CollectionInfo collection = new EarlyHalfDollars();
        String coinType = "Early Half Dollars";
        String collectionName = coinType + " Upgrade";

        // Create V23 database and run upgrade
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23FromPopulate(db, collection, coinType, collectionName, null);
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For EarlyQuarters
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_EarlyQuartersUpgrade() {

        // Test Parameters
        CollectionInfo collection = new EarlyQuarters();
        String coinType = "Early Quarters";
        String collectionName = coinType + " Upgrade";

        // Create V23 database and run upgrade
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23FromPopulate(db, collection, coinType, collectionName, null);
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For HalfCents
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_HalfCentsUpgrade() {

        // Test Parameters
        CollectionInfo collection = new HalfCents();
        String coinType = "Half Cents";
        String collectionName = coinType + " Upgrade";

        // Create V23 database and run upgrade
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23FromPopulate(db, collection, coinType, collectionName, null);
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For HalfDimes
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_HalfDimesUpgrade() {

        // Test Parameters
        CollectionInfo collection = new HalfDimes();
        String coinType = "Half Dimes";
        String collectionName = coinType + " Upgrade";

        // Create V23 database and run upgrade
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23FromPopulate(db, collection, coinType, collectionName, null);
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For KennedyHalfDollars
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_KennedyHalfDollarsUpgrade() {

        // Test Parameters
        CollectionInfo collection = new KennedyHalfDollars();
        String coinType = "Kennedy Half Dollars";
        String collectionName = coinType + " Upgrade";

        // Create V23 database and run upgrade
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23FromPopulate(db, collection, coinType, collectionName, "2026");
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For LargeCents
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_LargeCentsUpgrade() {

        // Test Parameters
        CollectionInfo collection = new LargeCents();
        String coinType = "Large Cents";
        String collectionName = coinType + " Upgrade";

        // Create V23 database and run upgrade
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23FromPopulate(db, collection, coinType, collectionName, null);
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For RooseveltDimes
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_RooseveltDimesUpgrade() {

        // Test Parameters
        CollectionInfo collection = new RooseveltDimes();
        String coinType = "Roosevelt Dimes";
        String collectionName = coinType + " Upgrade";

        // Create V23 database and run upgrade
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23FromPopulate(db, collection, coinType, collectionName, "2026");
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For SilverDimes
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_SilverDimesUpgrade() {

        // Test Parameters
        CollectionInfo collection = new SilverDimes();
        String coinType = "Silver Dimes";
        String collectionName = coinType + " Upgrade";

        // Create V23 database and run upgrade
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23FromPopulate(db, collection, coinType, collectionName, "2026");
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For SilverHalfDollars
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_SilverHalfDollarsUpgrade() {

        // Test Parameters
        CollectionInfo collection = new SilverHalfDollars();
        String coinType = "Silver Half Dollars";
        String collectionName = coinType + " Upgrade";

        // Create V23 database and run upgrade
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23FromPopulate(db, collection, coinType, collectionName, "2026");
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For SilverQuarters
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_SilverQuartersUpgrade() {

        // Test Parameters
        CollectionInfo collection = new SilverQuarters();
        String coinType = "Silver Quarters";
        String collectionName = coinType + " Upgrade";

        // Create V23 database and run upgrade
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23FromPopulate(db, collection, coinType, collectionName, "2026");
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For SmallCents
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_SmallCentsUpgrade() {

        // Test Parameters
        CollectionInfo collection = new SmallCents();
        String coinType = "Small Cents";
        String collectionName = coinType + " Upgrade";

        // Create V23 database and run upgrade
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23FromPopulate(db, collection, coinType, collectionName, "2026");
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For SmallDollars
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_SmallDollarsUpgrade() {

        // Test Parameters
        CollectionInfo collection = new SmallDollars();
        String coinType = "Small Dollars";
        String collectionName = coinType + " Upgrade";

        // Create V23 database and run upgrade
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23FromPopulate(db, collection, coinType, collectionName, "2026");
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For Trimes
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_TrimesUpgrade() {

        // Test Parameters
        CollectionInfo collection = new Trimes();
        String coinType = "Three Cents";
        String collectionName = coinType + " Upgrade";

        // Create V23 database and run upgrade
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23FromPopulate(db, collection, coinType, collectionName, null);
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For TwentyCents
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_TwentyCentsUpgrade() {

        // Test Parameters
        CollectionInfo collection = new TwentyCents();
        String coinType = "Twenty Cents";
        String collectionName = coinType + " Upgrade";

        // Create V23 database and run upgrade
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23FromPopulate(db, collection, coinType, collectionName, null);
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For TwoCents
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_TwoCentsUpgrade() {

        // Test Parameters
        CollectionInfo collection = new TwoCents();
        String coinType = "Two Cents";
        String collectionName = coinType + " Upgrade";

        // Create V23 database and run upgrade
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23FromPopulate(db, collection, coinType, collectionName, null);
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For WashingtonQuarters
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_WashingtonQuartersUpgrade() {

        // Test Parameters
        CollectionInfo collection = new WashingtonQuarters();
        String coinType = "Washington Quarters";
        String collectionName = coinType + " Upgrade";

        // Create V23 database and run upgrade
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23FromPopulate(db, collection, coinType, collectionName, null);
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * For WestPoint
     * - Test that the number of coins is correct upon collection upgrades
     */
    @Test
    public void test_WestPointUpgrade() {

        // Test Parameters
        CollectionInfo collection = new WestPoint();
        String coinType = "West Point Mint";
        String collectionName = coinType + " Upgrade";

        // Create V23 database and run upgrade
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23FromPopulate(db, collection, coinType, collectionName, null);
        db.close();
        testDbHelper.close();

        // Compare against a new database
        validateUpdatedDb(collection, collectionName);
    }

    /**
     * Test that the duplicate coin removal migration works correctly.
     * Simulates the off-by-one bug (PR #280) by inserting duplicate coins into
     * a V23 database, then verifying the upgrade removes duplicates while
     * preserving collected status.
     */
    @Test
    public void test_DuplicateCoinRemoval() {

        // Use BasicDimes as a representative year-based collection
        CollectionInfo collection = new BasicDimes();
        String coinType = "Dimes";
        String collectionName = coinType + " Dup Test";

        // Create a V23 database with the correct coins plus intentional duplicates
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();

        // Build the normal coin list (excludes 2026 so upgrade will add it)
        ParcelableHashMap parameters = new ParcelableHashMap();
        collection.getCreationParameters(parameters);
        ArrayList<CoinSlot> fullCoinList = new ArrayList<>();
        collection.populateCollectionLists(parameters, fullCoinList);
        long mintMarkFlags = CoinPageCreator.getMintMarkFlagsFromParameters(parameters);
        long checkboxFlags = CoinPageCreator.getCheckboxFlagsFromParameters(parameters);

        int endYear = 0;
        ArrayList<Object[]> coinList = new ArrayList<>();
        for (CoinSlot coin : fullCoinList) {
            if (coin.getIdentifier().contains("2026")) {
                continue;
            }
            coinList.add(new Object[]{coin.getIdentifier(), coin.getMint(), 0, coin.getImageId()});
            try {
                int year = Integer.parseInt(coin.getIdentifier());
                endYear = Math.max(endYear, year);
            } catch (NumberFormatException ignored) {
            }
        }

        createV23Collection(db, collectionName, coinType, coinList,
                collection.getStartYear(), endYear, mintMarkFlags, checkboxFlags);

        // Now insert duplicate coins for 2021-2024 (simulating the off-by-one bug)
        // Mark one 2022 duplicate as collected to test that collected status is preserved
        String[] dupYears = {"2021", "2022", "2023", "2024"};
        for (String year : dupYears) {
            ContentValues values = new ContentValues();
            values.put(CoinSlot.COL_COIN_IDENTIFIER, year);
            values.put(CoinSlot.COL_COIN_MINT, "");
            values.put(CoinSlot.COL_IN_COLLECTION, year.equals("2022") ? 1 : 0);
            values.put(CoinSlot.COL_SORT_ORDER, 9000 + Integer.parseInt(year));
            db.insert("[" + collectionName + "]", null, values);
        }

        // Insert a custom (user-added) coin that duplicates an existing identifier.
        // Custom coins must be preserved and NOT removed by the migration.
        ContentValues customCoin = new ContentValues();
        customCoin.put(CoinSlot.COL_COIN_IDENTIFIER, "2023");
        customCoin.put(CoinSlot.COL_COIN_MINT, "");
        customCoin.put(CoinSlot.COL_IN_COLLECTION, 1);
        customCoin.put(CoinSlot.COL_SORT_ORDER, 9999);
        customCoin.put(CoinSlot.COL_CUSTOM_COIN, 1);
        db.insert("[" + collectionName + "]", null, customCoin);

        // Update the total to include the duplicates and the custom coin
        int extraRows = dupYears.length + 1;
        ContentValues totalUpdate = new ContentValues();
        totalUpdate.put(CollectionListInfo.COL_TOTAL, coinList.size() + extraRows);
        db.update(CollectionListInfo.TBL_COLLECTION_INFO, totalUpdate,
                CollectionListInfo.COL_NAME + "=?", new String[]{collectionName});

        // Verify duplicates exist before upgrade
        Cursor preCursor = db.rawQuery(
                "SELECT COUNT(*) FROM [" + collectionName + "]"
                        + " WHERE " + CoinSlot.COL_COIN_IDENTIFIER + "='2021'"
                        + " AND " + CoinSlot.COL_COIN_MINT + "=''",
                null);
        preCursor.moveToFirst();
        assertTrue("Expected duplicates before upgrade", preCursor.getInt(0) > 1);
        preCursor.close();

        db.close();
        testDbHelper.close();

        // Opening the database triggers the upgrade (v23 -> v24) which should
        // remove non-custom duplicates. Validate by launching the app and
        // comparing the upgraded collection against a freshly created one,
        // accounting for the extra custom coin that must survive.
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(
                new Intent(ApplicationProvider.getApplicationContext(), MainActivity.class))) {
            scenario.onActivity(activity -> {

                // Build a fresh reference coin list
                ParcelableHashMap refParams = new ParcelableHashMap();
                collection.getCreationParameters(refParams);
                ArrayList<CoinSlot> expectedCoins = new ArrayList<>();
                collection.populateCollectionLists(refParams, expectedCoins);

                // Get the upgraded coin list from the database
                ArrayList<CoinSlot> dbCoins = activity.mDbAdapter.getCoinList(collectionName, true);
                assertNotNull(dbCoins);

                // Separate custom coins from non-custom coins
                ArrayList<CoinSlot> dbNonCustom = new ArrayList<>();
                ArrayList<CoinSlot> dbCustom = new ArrayList<>();
                for (CoinSlot coin : dbCoins) {
                    if (coin.isCustomCoin()) {
                        dbCustom.add(coin);
                    } else {
                        dbNonCustom.add(coin);
                    }
                }

                // Non-custom coins should match the fresh list exactly (no duplicates)
                assertEquals("Non-custom coin count should match fresh collection",
                        expectedCoins.size(), dbNonCustom.size());
                for (int i = 0; i < expectedCoins.size(); i++) {
                    assertEquals(expectedCoins.get(i).getIdentifier(), dbNonCustom.get(i).getIdentifier());
                    assertEquals(expectedCoins.get(i).getMint(), dbNonCustom.get(i).getMint());
                }

                // The custom coin ("2023", "") must have survived the migration
                assertEquals("Custom coin should be preserved", 1, dbCustom.size());
                assertEquals("2023", dbCustom.get(0).getIdentifier());
                assertTrue("Custom coin should still be collected", dbCustom.get(0).isInCollection());

                // Verify the stored total accounts for all coins including the custom one
                ArrayList<CollectionListInfo> collectionListEntries = new ArrayList<>();
                activity.mDbAdapter.getAllTables(collectionListEntries);
                boolean foundTable = false;
                for (CollectionListInfo info : collectionListEntries) {
                    if (collectionName.equals(info.getName())) {
                        foundTable = true;
                        assertEquals("Total should include custom coin",
                                expectedCoins.size() + 1, info.getMax());
                        break;
                    }
                }
                assertTrue(foundTable);
            });
        }
    }

    /**
     * Test that the duplicate coin removal migration works correctly for
     * named-identifier collections, including identifiers with special
     * characters (apostrophes, diacritics). Uses AmericanWomenQuarters
     * which has identifiers like "Edith Kanaka'ole" and "Zitkala-Ša".
     */
    @Test
    public void test_DuplicateCoinRemovalNamedIdentifiers() {

        // Use AmericanWomenQuarters as a representative named-identifier collection
        CollectionInfo collection = new AmericanWomenQuarters();
        String coinType = "American Women Quarters";
        String collectionName = coinType + " Dup Test";

        // Create a V23 database with the correct coins
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();

        // Build the normal coin list (no exclusions — AWQ has no new coins in v24)
        ParcelableHashMap parameters = new ParcelableHashMap();
        collection.getCreationParameters(parameters);
        ArrayList<CoinSlot> fullCoinList = new ArrayList<>();
        collection.populateCollectionLists(parameters, fullCoinList);
        long mintMarkFlags = CoinPageCreator.getMintMarkFlagsFromParameters(parameters);
        long checkboxFlags = CoinPageCreator.getCheckboxFlagsFromParameters(parameters);

        ArrayList<Object[]> coinList = new ArrayList<>();
        for (CoinSlot coin : fullCoinList) {
            coinList.add(new Object[]{coin.getIdentifier(), coin.getMint(), 0, coin.getImageId()});
        }

        createV23Collection(db, collectionName, coinType, coinList,
                collection.getStartYear(), 0, mintMarkFlags, checkboxFlags);

        // Insert duplicate coins for identifiers with special characters
        // (simulating the off-by-one bug). Mark one duplicate as collected
        // to test that collected status is preserved.
        String[] dupIdentifiers = {
                "Edith Kanaka'ole",
                "Zitkala-Ša",
                "Bessie Coleman",
                "Celia Cruz"
        };
        for (String identifier : dupIdentifiers) {
            ContentValues values = new ContentValues();
            values.put(CoinSlot.COL_COIN_IDENTIFIER, identifier);
            values.put(CoinSlot.COL_COIN_MINT, "");
            values.put(CoinSlot.COL_IN_COLLECTION, identifier.equals("Zitkala-Ša") ? 1 : 0);
            values.put(CoinSlot.COL_SORT_ORDER, 9000);
            db.insert("[" + collectionName + "]", null, values);
        }

        // Insert a custom (user-added) coin that duplicates an existing identifier.
        // Custom coins must be preserved and NOT removed by the migration.
        ContentValues customCoin = new ContentValues();
        customCoin.put(CoinSlot.COL_COIN_IDENTIFIER, "Bessie Coleman");
        customCoin.put(CoinSlot.COL_COIN_MINT, "");
        customCoin.put(CoinSlot.COL_IN_COLLECTION, 1);
        customCoin.put(CoinSlot.COL_SORT_ORDER, 9999);
        customCoin.put(CoinSlot.COL_CUSTOM_COIN, 1);
        db.insert("[" + collectionName + "]", null, customCoin);

        // Update the total to include the duplicates and the custom coin
        int extraRows = dupIdentifiers.length + 1;
        ContentValues totalUpdate = new ContentValues();
        totalUpdate.put(CollectionListInfo.COL_TOTAL, coinList.size() + extraRows);
        db.update(CollectionListInfo.TBL_COLLECTION_INFO, totalUpdate,
                CollectionListInfo.COL_NAME + "=?", new String[]{collectionName});

        // Verify duplicates exist before upgrade
        Cursor preCursor = db.rawQuery(
                "SELECT COUNT(*) FROM [" + collectionName + "]"
                        + " WHERE " + CoinSlot.COL_COIN_IDENTIFIER + "=?"
                        + " AND " + CoinSlot.COL_COIN_MINT + "=''",
                new String[]{"Bessie Coleman"});
        preCursor.moveToFirst();
        assertTrue("Expected duplicates before upgrade", preCursor.getInt(0) > 1);
        preCursor.close();

        db.close();
        testDbHelper.close();

        // Opening the database triggers the upgrade (v23 -> v24) which should
        // remove non-custom duplicates.
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(
                new Intent(ApplicationProvider.getApplicationContext(), MainActivity.class))) {
            scenario.onActivity(activity -> {

                // Build a fresh reference coin list
                ParcelableHashMap refParams = new ParcelableHashMap();
                collection.getCreationParameters(refParams);
                ArrayList<CoinSlot> expectedCoins = new ArrayList<>();
                collection.populateCollectionLists(refParams, expectedCoins);

                // Get the upgraded coin list from the database
                ArrayList<CoinSlot> dbCoins = activity.mDbAdapter.getCoinList(collectionName, true);
                assertNotNull(dbCoins);

                // Separate custom coins from non-custom coins
                ArrayList<CoinSlot> dbNonCustom = new ArrayList<>();
                ArrayList<CoinSlot> dbCustom = new ArrayList<>();
                for (CoinSlot coin : dbCoins) {
                    if (coin.isCustomCoin()) {
                        dbCustom.add(coin);
                    } else {
                        dbNonCustom.add(coin);
                    }
                }

                // Non-custom coins should match the fresh list exactly (no duplicates)
                assertEquals("Non-custom coin count should match fresh collection",
                        expectedCoins.size(), dbNonCustom.size());
                for (int i = 0; i < expectedCoins.size(); i++) {
                    assertEquals(expectedCoins.get(i).getIdentifier(), dbNonCustom.get(i).getIdentifier());
                    assertEquals(expectedCoins.get(i).getMint(), dbNonCustom.get(i).getMint());
                }

                // The custom coin ("Bessie Coleman", "") must have survived the migration
                assertEquals("Custom coin should be preserved", 1, dbCustom.size());
                assertEquals("Bessie Coleman", dbCustom.get(0).getIdentifier());
                assertTrue("Custom coin should still be collected", dbCustom.get(0).isInCollection());

                // Verify the stored total accounts for all coins including the custom one
                ArrayList<CollectionListInfo> collectionListEntries = new ArrayList<>();
                activity.mDbAdapter.getAllTables(collectionListEntries);
                boolean foundTable = false;
                for (CollectionListInfo info : collectionListEntries) {
                    if (collectionName.equals(info.getName())) {
                        foundTable = true;
                        assertEquals("Total should include custom coin",
                                expectedCoins.size() + 1, info.getMax());
                        break;
                    }
                }
                assertTrue(foundTable);
            });
        }
    }

    /**
     * For AmericanWomenQuarters with D and S shown, the upgrades that added the 2023-2025
     * quarters put them in P, S, D order (DatabaseHelper's mint iteration order) while new
     * collections use P, D, S. The V27 upgrade swaps the D and S rows back, and each row
     * keeps its collected status and details. A custom coin is left where the user put it.
     */
    @Test
    public void test_AmericanWomenQuartersMintOrderRepair() {

        CollectionInfo collection = new AmericanWomenQuarters();
        String coinType = "American Women Quarters";
        String collectionName = coinType + " Order Test";

        ParcelableHashMap parameters = new ParcelableHashMap();
        collection.getCreationParameters(parameters);
        parameters.put(CoinPageCreator.OPT_SHOW_MINT_MARKS, Boolean.TRUE);
        parameters.put(CoinPageCreator.OPT_SHOW_MINT_MARK_1, Boolean.TRUE);
        parameters.put(CoinPageCreator.OPT_SHOW_MINT_MARK_2, Boolean.TRUE);
        parameters.put(CoinPageCreator.OPT_SHOW_MINT_MARK_3, Boolean.TRUE);
        ArrayList<CoinSlot> fullCoinList = new ArrayList<>();
        collection.populateCollectionLists(parameters, fullCoinList);
        long mintMarkFlags = CoinPageCreator.getMintMarkFlagsFromParameters(parameters);
        long checkboxFlags = CoinPageCreator.getCheckboxFlagsFromParameters(parameters);

        // The V23 collection, as an upgrade from before 2023 left it: the 2022 quarters in
        // creation order, the later ones with each S row before its D row
        List<String> upgradeAdded = Arrays.asList(
                "Bessie Coleman", "Edith Kanaka'ole", "Eleanor Roosevelt", "Jovita Idar",
                "Maria Tallchief", "Rev. Dr. Pauli Murray", "Patsy Takemoto Mink",
                "Dr. Mary Edwards Walker", "Celia Cruz", "Zitkala-Ša", "Ida B. Wells",
                "Juliette Gordon Low", "Dr. Vera Rubin", "Stacey Park Milbern", "Althea Gibson");
        ArrayList<Object[]> coinList = new ArrayList<>();
        for (int i = 0; i < fullCoinList.size(); i++) {
            CoinSlot coin = fullCoinList.get(i);
            CoinSlot next = i + 1 < fullCoinList.size() ? fullCoinList.get(i + 1) : null;
            if (upgradeAdded.contains(coin.getIdentifier()) && coin.getMint().equals("D")
                    && next != null && next.getMint().equals("S")) {
                coinList.add(new Object[]{next.getIdentifier(), "S", 0});
                coinList.add(new Object[]{coin.getIdentifier(), "D", 0});
                i++;
            } else {
                coinList.add(new Object[]{coin.getIdentifier(), coin.getMint(), 0});
            }
        }
        assertEquals("S/D pairs reordered", upgradeAdded.size(), countOutOfOrderPairs(coinList));

        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23Collection(db, collectionName, coinType, coinList, 0, 0, mintMarkFlags, checkboxFlags);

        // Celia Cruz D is collected and her S row has notes, so both must move with the rows
        ContentValues collected = new ContentValues();
        collected.put(CoinSlot.COL_IN_COLLECTION, 1);
        db.update("[" + collectionName + "]", collected, CoinSlot.COIN_SLOT_NAME_MINT_WHERE_CLAUSE,
                new String[]{"Celia Cruz", "D"});
        ContentValues notes = new ContentValues();
        notes.put(CoinSlot.COL_ADV_NOTES, "Proof-like");
        db.update("[" + collectionName + "]", notes, CoinSlot.COIN_SLOT_NAME_MINT_WHERE_CLAUSE,
                new String[]{"Celia Cruz", "S"});

        // A custom coin the user added at the end, with a mint the repair looks at
        ContentValues custom = new ContentValues();
        custom.put(CoinSlot.COL_COIN_IDENTIFIER, "Althea Gibson");
        custom.put(CoinSlot.COL_COIN_MINT, "S");
        custom.put(CoinSlot.COL_IN_COLLECTION, 0);
        custom.put(CoinSlot.COL_SORT_ORDER, coinList.size());
        custom.put(CoinSlot.COL_CUSTOM_COIN, 1);
        db.insert("[" + collectionName + "]", null, custom);
        ContentValues totalUpdate = new ContentValues();
        totalUpdate.put(CollectionListInfo.COL_TOTAL, coinList.size() + 1);
        db.update(CollectionListInfo.TBL_COLLECTION_INFO, totalUpdate,
                CollectionListInfo.COL_NAME + "=?", new String[]{collectionName});
        db.close();
        testDbHelper.close();

        // Opening the database runs the upgrade
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(
                new Intent(ApplicationProvider.getApplicationContext(), MainActivity.class))) {
            scenario.onActivity(activity -> {
                ArrayList<CoinSlot> dbCoins = activity.mDbAdapter.getCoinList(collectionName, true);
                assertNotNull(dbCoins);

                // A new collection's coins, in its order, then the custom coin
                assertEquals("Coin count after upgrade", fullCoinList.size() + 1, dbCoins.size());
                for (int i = 0; i < fullCoinList.size(); i++) {
                    CoinSlot expected = fullCoinList.get(i);
                    CoinSlot actual = dbCoins.get(i);
                    assertEquals("Identifier at " + i, expected.getIdentifier(), actual.getIdentifier());
                    assertEquals("Mint at " + i, expected.getMint(), actual.getMint());
                    assertFalse("Custom coin at " + i, actual.isCustomCoin());
                    boolean isCruz = actual.getIdentifier().equals("Celia Cruz");
                    assertEquals("Collected status of " + actual.getIdentifier() + " " + actual.getMint(),
                            isCruz && actual.getMint().equals("D"), actual.isInCollection());
                    assertEquals("Notes of " + actual.getIdentifier() + " " + actual.getMint(),
                            isCruz && actual.getMint().equals("S") ? "Proof-like" : "",
                            actual.getAdvancedNotes());
                }
                CoinSlot last = dbCoins.get(fullCoinList.size());
                assertTrue(last.isCustomCoin());
                assertEquals("Althea Gibson", last.getIdentifier());
                assertEquals("S", last.getMint());
            });
        }
    }

    private static int countOutOfOrderPairs(ArrayList<Object[]> coinList) {
        int count = 0;
        for (int i = 0; i + 1 < coinList.size(); i++) {
            if (coinList.get(i)[1].equals("S") && coinList.get(i + 1)[1].equals("D")
                    && coinList.get(i)[0].equals(coinList.get(i + 1)[0])) {
                count++;
            }
        }
        return count;
    }

    /**
     * Innovation Dollar collections can hold the duplicates reported in issue #340.
     * Before PR #280 each of BasicInnovationDollars' 2020-2024 upgrade blocks ran one
     * database version too late, so a database at version 16, 18, 19 or 20 got that
     * block's states added a second time, once per mint mark. The V24 upgrade must
     * remove every one of them and keep the collected status of either copy.
     */
    @Test
    public void test_BasicInnovationDollarsDuplicateRemoval() {

        CollectionInfo collection = new BasicInnovationDollars();
        String coinType = "American Innovation Dollars";
        String collectionName = coinType + " Dup Test";

        // Show both mint marks so each state has a P and a D row to deduplicate
        ParcelableHashMap parameters = new ParcelableHashMap();
        collection.getCreationParameters(parameters);
        parameters.put(CoinPageCreator.OPT_SHOW_MINT_MARKS, Boolean.TRUE);
        parameters.put(CoinPageCreator.OPT_SHOW_MINT_MARK_1, Boolean.TRUE);
        parameters.put(CoinPageCreator.OPT_SHOW_MINT_MARK_2, Boolean.TRUE);
        ArrayList<CoinSlot> fullCoinList = new ArrayList<>();
        collection.populateCollectionLists(parameters, fullCoinList);
        long mintMarkFlags = CoinPageCreator.getMintMarkFlagsFromParameters(parameters);
        long checkboxFlags = CoinPageCreator.getCheckboxFlagsFromParameters(parameters);

        // The V23 collection: everything but the 2026 coins, which the upgrade adds
        List<String> coins2026 = Arrays.asList("Iowa", "Wisconsin", "California", "Minnesota");
        ArrayList<Object[]> coinList = new ArrayList<>();
        for (CoinSlot coin : fullCoinList) {
            if (!coins2026.contains(coin.getIdentifier())) {
                // Ohio P was collected before the duplicate was added
                int inCollection = coin.getIdentifier().equals("Ohio") && coin.getMint().equals("P") ? 1 : 0;
                coinList.add(new Object[]{coin.getIdentifier(), coin.getMint(), inCollection, coin.getImageId()});
            }
        }

        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23Collection(db, collectionName, coinType, coinList,
                collection.getStartYear(), 0, mintMarkFlags, checkboxFlags);

        // The states each late block added again: 2020 (from version 16), 2021 and
        // 2022 (from 18), 2023 (from 19) and 2024 (from 20)
        String[] duplicatedStates = {
                "Connecticut", "Massachusetts", "Maryland", "South Carolina",
                "New Hampshire", "Virginia", "New York", "North Carolina",
                "Rhode Island", "Vermont", "Kentucky", "Tennessee",
                "Ohio", "Louisiana", "Indiana", "Mississippi",
                "Illinois", "Alabama", "Maine", "Missouri",
        };
        int sortOrder = 9000;
        for (String state : duplicatedStates) {
            for (String mint : new String[]{"P", "D"}) {
                ContentValues values = new ContentValues();
                values.put(CoinSlot.COL_COIN_IDENTIFIER, state);
                values.put(CoinSlot.COL_COIN_MINT, mint);
                // Maryland was collected on the duplicate rows only
                values.put(CoinSlot.COL_IN_COLLECTION, state.equals("Maryland") ? 1 : 0);
                values.put(CoinSlot.COL_SORT_ORDER, sortOrder++);
                db.insert("[" + collectionName + "]", null, values);
            }
        }
        ContentValues totalUpdate = new ContentValues();
        totalUpdate.put(CollectionListInfo.COL_TOTAL, coinList.size() + duplicatedStates.length * 2);
        db.update(CollectionListInfo.TBL_COLLECTION_INFO, totalUpdate,
                CollectionListInfo.COL_NAME + "=?", new String[]{collectionName});
        db.close();
        testDbHelper.close();

        // Opening the database runs the upgrade
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(
                new Intent(ApplicationProvider.getApplicationContext(), MainActivity.class))) {
            scenario.onActivity(activity -> {
                ArrayList<CoinSlot> dbCoins = activity.mDbAdapter.getCoinList(collectionName, true);
                assertNotNull(dbCoins);

                // Exactly the coins a new collection has, in the same order
                assertEquals("Coin count after upgrade", fullCoinList.size(), dbCoins.size());
                for (int i = 0; i < fullCoinList.size(); i++) {
                    CoinSlot expected = fullCoinList.get(i);
                    CoinSlot actual = dbCoins.get(i);
                    assertEquals(expected.getIdentifier(), actual.getIdentifier());
                    assertEquals(expected.getMint(), actual.getMint());
                    boolean expectCollected = actual.getIdentifier().equals("Maryland")
                            || (actual.getIdentifier().equals("Ohio") && actual.getMint().equals("P"));
                    assertEquals("Collected status of " + actual.getIdentifier() + " " + actual.getMint(),
                            expectCollected, actual.isInCollection());
                }

                ArrayList<CollectionListInfo> collectionListEntries = new ArrayList<>();
                activity.mDbAdapter.getAllTables(collectionListEntries);
                CollectionListInfo info = null;
                for (CollectionListInfo entry : collectionListEntries) {
                    if (collectionName.equals(entry.getName())) {
                        info = entry;
                    }
                }
                assertNotNull(info);
                assertEquals("Stored total", fullCoinList.size(), info.getMax());
            });
        }
    }

    /**
     * The V26 penny mint mark migration must not touch custom (user-added) coins.
     * Their mint marks are user-entered, so neither the blanket "P" clear nor the
     * 2017 "P" repair should rewrite them. See issue #366.
     */
    @Test
    public void test_LincolnCentsPMintMarkMigrationPreservesCustomCoins() {

        CollectionInfo collection = new LincolnCents();
        String coinType = LincolnCents.COLLECTION_TYPE;
        String collectionName = coinType + " Custom Coin Test";

        ParcelableHashMap parameters = getAllEnabledParams(collection);
        parameters.put(CoinPageCreator.OPT_STOP_YEAR, 2025);

        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(
                ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23FromPopulateWithParams(db, collection, coinType, collectionName, null, parameters);

        // Put the generated coins back into the buggy pre-V26 state: the 2017 cent
        // without its "P", and an ordinary year carrying a "P" it never had.
        ContentValues clear2017 = new ContentValues();
        clear2017.put(CoinSlot.COL_COIN_MINT, "");
        db.update("[" + collectionName + "]", clear2017,
                CoinSlot.COL_COIN_IDENTIFIER + "=? AND " + CoinSlot.COL_COIN_MINT + "=?",
                new String[]{"2017", "P"});

        ContentValues bogusP = new ContentValues();
        bogusP.put(CoinSlot.COL_COIN_MINT, "P");
        db.update("[" + collectionName + "]", bogusP,
                CoinSlot.COL_COIN_IDENTIFIER + "=? AND " + CoinSlot.COL_COIN_MINT + "=?",
                new String[]{"2020", ""});

        // Custom coin carrying a "P" the migration must not clear
        ContentValues customP = new ContentValues();
        customP.put(CoinSlot.COL_COIN_IDENTIFIER, "1943");
        customP.put(CoinSlot.COL_COIN_MINT, "P");
        customP.put(CoinSlot.COL_IN_COLLECTION, 1);
        customP.put(CoinSlot.COL_SORT_ORDER, 9998);
        customP.put(CoinSlot.COL_CUSTOM_COIN, 1);
        db.insert("[" + collectionName + "]", null, customP);

        // Custom 2017 coin with no mint mark, which must not be given a "P"
        ContentValues custom2017 = new ContentValues();
        custom2017.put(CoinSlot.COL_COIN_IDENTIFIER, "2017");
        custom2017.put(CoinSlot.COL_COIN_MINT, "");
        custom2017.put(CoinSlot.COL_IN_COLLECTION, 1);
        custom2017.put(CoinSlot.COL_SORT_ORDER, 9999);
        custom2017.put(CoinSlot.COL_CUSTOM_COIN, 1);
        db.insert("[" + collectionName + "]", null, custom2017);

        db.close();
        testDbHelper.close();

        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(
                new Intent(ApplicationProvider.getApplicationContext(), MainActivity.class))) {
            scenario.onActivity(activity -> {

                ArrayList<CoinSlot> dbCoins = activity.mDbAdapter.getCoinList(collectionName, true);
                assertNotNull(dbCoins);

                ArrayList<CoinSlot> custom = new ArrayList<>();
                ArrayList<CoinSlot> generated = new ArrayList<>();
                for (CoinSlot coin : dbCoins) {
                    if (coin.isCustomCoin()) {
                        custom.add(coin);
                    } else {
                        generated.add(coin);
                    }
                }

                // Both custom coins keep exactly the mint marks the user gave them
                assertEquals("Both custom coins should survive", 2, custom.size());
                assertTrue("Custom '1943 P' should keep its P mint mark",
                        hasCoin(custom, "1943", "P"));
                assertTrue("Custom 2017 should keep its empty mint mark",
                        hasCoin(custom, "2017", ""));
                assertFalse("Custom 2017 should not have been given a P",
                        hasCoin(custom, "2017", "P"));

                // The generated coins are corrected
                assertTrue("Generated 2017 should be repaired to 'P'",
                        hasCoin(generated, "2017", "P"));
                assertFalse("Generated 2020 should have its bogus P cleared",
                        hasCoin(generated, "2020", "P"));
                assertTrue("Generated 2020 should use an empty mint mark",
                        hasCoin(generated, "2020", ""));
            });
        }
    }

    /**
     * Before V28, penny collections with mint marks listed a 1922 cent with no mint mark as
     * a Philadelphia coin, though only Denver struck cents that year (issue #27). Upgrades a
     * 1921-1923 collection and checks its 1922 coins and its total.
     *
     * @param showP        whether the collection has Philadelphia coins
     * @param showD        whether the collection has Denver coins
     * @param plainCoin    changes to the 1922 coin with no mint mark, or null to delete it
     * @param expected1922 the expected 1922 coins: "mint|collected|notes|custom"
     */
    private void assert1922CentsAfterUpgrade(boolean showP, boolean showD, ContentValues plainCoin,
                                             String... expected1922) {
        String collectionName = "1922 Test";
        ArrayList<Object[]> coinList = new ArrayList<>();
        for (String year : new String[]{"1921", "1922", "1923"}) {
            if (showP) {
                coinList.add(new Object[]{year, "", 0});
            }
            if (showD && year.equals("1922")) {
                coinList.add(new Object[]{year, "D", 0});
            }
        }
        long mintMarkFlags = CollectionListInfo.SHOW_MINT_MARKS
                | (showP ? CollectionListInfo.MINT_P : 0) | (showD ? CollectionListInfo.MINT_D : 0);

        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23Collection(db, collectionName, LincolnCents.COLLECTION_TYPE, coinList, 1921, 1923,
                mintMarkFlags, 0);
        String[] plain1922 = {"1922", ""};
        if (plainCoin != null) {
            db.update("[" + collectionName + "]", plainCoin, CoinSlot.COIN_SLOT_NAME_MINT_WHERE_CLAUSE, plain1922);
        } else {
            int deleted = db.delete("[" + collectionName + "]",
                    CoinSlot.COIN_SLOT_NAME_MINT_WHERE_CLAUSE, plain1922);
            ContentValues total = new ContentValues();
            total.put(CollectionListInfo.COL_TOTAL, coinList.size() - deleted);
            db.update(CollectionListInfo.TBL_COLLECTION_INFO, total, null, null);
        }
        db.close();
        testDbHelper.close();

        // Opening the database runs the upgrade
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(
                new Intent(ApplicationProvider.getApplicationContext(), MainActivity.class))) {
            scenario.onActivity(activity -> {
                ArrayList<CoinSlot> dbCoins = activity.mDbAdapter.getCoinList(collectionName, true);
                ArrayList<String> actual1922 = new ArrayList<>();
                for (CoinSlot coin : dbCoins) {
                    if (coin.getIdentifier().equals("1922")) {
                        actual1922.add(coin.getMint() + "|" + coin.isInCollection() + "|"
                                + coin.getAdvancedNotes() + "|" + coin.isCustomCoin());
                    }
                }
                assertEquals(Arrays.asList(expected1922), actual1922);

                ArrayList<CollectionListInfo> collections = new ArrayList<>();
                activity.mDbAdapter.getAllTables(collections);
                assertEquals(1, collections.size());
                assertEquals("Stored total", dbCoins.size(), collections.get(0).getMax());
            });
        }
    }

    private static ContentValues coinValue(String column, Object value) {
        ContentValues values = new ContentValues();
        if (value instanceof Integer) {
            values.put(column, (Integer) value);
        } else {
            values.put(column, (String) value);
        }
        return values;
    }

    /** With P and D, the coin becomes the "No D" after the 1922 D, keeping the user's data */
    @Test
    public void test_LincolnCents1922RelabeledWithDenver() {
        ContentValues collected = coinValue(CoinSlot.COL_IN_COLLECTION, 1);
        collected.put(CoinSlot.COL_ADV_NOTES, "Strong reverse");
        assert1922CentsAfterUpgrade(true, true, collected,
                "D|false||false", "No D|true|Strong reverse|false");
    }

    /** With P and D, a coin the user already deleted isn't brought back */
    @Test
    public void test_LincolnCents1922StaysDeleted() {
        assert1922CentsAfterUpgrade(true, true, null, "D|false||false");
    }

    /** With D only, the "No D" is added as in a new collection */
    @Test
    public void test_LincolnCents1922AddedWithDenverOnly() {
        assert1922CentsAfterUpgrade(false, true, null, "D|false||false", "No D|false||false");
    }

    /** Without D, the coin is removed if the user never filled it in */
    @Test
    public void test_LincolnCents1922RemovedWithoutDenver() {
        assert1922CentsAfterUpgrade(true, false, coinValue(CoinSlot.COL_IN_COLLECTION, 0));
    }

    /** Without D, a collected coin is kept as a custom "No D" */
    @Test
    public void test_LincolnCents1922CollectedKeptWithoutDenver() {
        assert1922CentsAfterUpgrade(true, false, coinValue(CoinSlot.COL_IN_COLLECTION, 1),
                "No D|true||true");
    }

    /** Without D, a coin with notes is kept as a custom "No D" */
    @Test
    public void test_LincolnCents1922NotesKeptWithoutDenver() {
        assert1922CentsAfterUpgrade(true, false, coinValue(CoinSlot.COL_ADV_NOTES, "Want one"),
                "No D|false|Want one|true");
    }

    /** Without D, a coin with a grade is kept as a custom "No D" */
    @Test
    public void test_LincolnCents1922GradeKeptWithoutDenver() {
        assert1922CentsAfterUpgrade(true, false, coinValue(CoinSlot.COL_ADV_GRADE_INDEX, 3),
                "No D|false||true");
    }

    /** Without D, a coin with a quantity is kept as a custom "No D" */
    @Test
    public void test_LincolnCents1922QuantityKeptWithoutDenver() {
        assert1922CentsAfterUpgrade(true, false, coinValue(CoinSlot.COL_ADV_QUANTITY_INDEX, 1),
                "No D|false||true");
    }

    /** A coin the user added is left as they entered it */
    @Test
    public void test_LincolnCents1922CustomCoinUnchanged() {
        assert1922CentsAfterUpgrade(true, false, coinValue(CoinSlot.COL_CUSTOM_COIN, 1),
                "|false||true");
    }

    private static boolean hasCoin(ArrayList<CoinSlot> coinList, String identifier, String mint) {
        for (CoinSlot slot : coinList) {
            if (identifier.equals(slot.getIdentifier()) && mint.equals(slot.getMint())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Builds a V23 collection whose coins are generated from the current (fixed) source,
     * then rewrites a single value back to its pre-V27 buggy form so the V27 migration
     * has something to repair. The default upgrade helpers cannot do this: they populate
     * the "old" database from the current generator, so the bug is never present.
     *
     * @param collection          the collection type
     * @param coinType            the coin type string
     * @param collectionName      name for the test collection
     * @param identifierToExclude if non-null, exclude coins whose identifier contains this
     * @param parameters          creation parameters to use
     * @param legacyValues        one or more corruptions to apply; each row is
     *                            {column, currentValue, oldValue, matchColumn, matchValue}
     *                            where matchColumn/matchValue may be null
     */
    private void assertLegacyValuesAreMigrated(CollectionInfo collection, String coinType,
                                               String collectionName, String identifierToExclude,
                                               ParcelableHashMap parameters,
                                               String[][] legacyValues) {
        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();
        createV23FromPopulateWithParams(db, collection, coinType, collectionName,
                identifierToExclude, parameters);

        for (String[] legacyValue : legacyValues) {
            String column = legacyValue[0];
            String currentValue = legacyValue[1];
            String oldValue = legacyValue[2];
            String matchColumn = legacyValue[3];
            String matchValue = legacyValue[4];

            ContentValues values = new ContentValues();
            values.put(column, oldValue);
            String where = column + "=?";
            String[] whereArgs = new String[]{currentValue};
            if (matchColumn != null) {
                where = where + " AND " + matchColumn + "=?";
                whereArgs = new String[]{currentValue, matchValue};
            }
            int updated = db.update("[" + collectionName + "]", values, where, whereArgs);
            assertEquals("Expected exactly one coin to carry the pre-V27 value " + oldValue,
                    1, updated);
        }

        db.close();
        testDbHelper.close();

        // Opening the database runs the upgrade, which must restore every corrected value
        validateUpdatedDbWithParams(collection, collectionName, parameters);
    }

    /**
     * The "1776-1796" bicentennial typo on the 40% silver BU half dollar must be
     * migrated to "1776-1976" for Kennedy half dollar collections.
     */
    @Test
    public void test_KennedyHalfDollarsBicentennialTypoMigration() {
        CollectionInfo collection = new KennedyHalfDollars();
        ParcelableHashMap parameters = new ParcelableHashMap();
        collection.getCreationParameters(parameters);

        assertLegacyValuesAreMigrated(collection, "Kennedy Half Dollars",
                "Kennedy Bicentennial Typo", "2026", parameters,
                new String[][]{{CoinSlot.COL_COIN_IDENTIFIER, "1776-1976", "1776-1796",
                        CoinSlot.COL_COIN_MINT, String.format("S BU%n40%% Silver")}});
    }

    /**
     * The same bicentennial typo must be migrated for silver half dollar collections.
     */
    @Test
    public void test_SilverHalfDollarsBicentennialTypoMigration() {
        CollectionInfo collection = new SilverHalfDollars();
        ParcelableHashMap parameters = new ParcelableHashMap();
        collection.getCreationParameters(parameters);

        assertLegacyValuesAreMigrated(collection, "Silver Half Dollars",
                "Silver Bicentennial Typo", "2026", parameters,
                new String[][]{{CoinSlot.COL_COIN_IDENTIFIER, "1776-1976", "1776-1796",
                        CoinSlot.COL_COIN_MINT, String.format("S BU%n40%% Silver")}});
    }

    /**
     * Both "ProofType II" mint typos must be migrated for Cartwheels collections: the
     * 1976 Eisenhower "S Proof Type II" and the 2021 Silver Eagle "W Proof Type II".
     * These live in the mint column rather than the identifier column.
     */
    @Test
    public void test_CartwheelsProofTypeTypoMigration() {
        CollectionInfo collection = new Cartwheels();
        ParcelableHashMap parameters = new ParcelableHashMap();
        collection.getCreationParameters(parameters);

        assertLegacyValuesAreMigrated(collection, "Cartwheels",
                "Cartwheels ProofType Typo", "2026", parameters,
                new String[][]{
                        {CoinSlot.COL_COIN_MINT, String.format("S%nProof Type II"),
                                String.format("S%nProofType II"), null, null},
                        {CoinSlot.COL_COIN_MINT, "W Proof Type II", "W ProofType II", null, null},
                });
    }

    /**
     * The "Kennedy Halve" identifier typo must be migrated for West Point collections.
     * This identifier doubles as the image-lookup key, so a missed rename would silently
     * fall back to the default image.
     */
    @Test
    public void test_WestPointKennedyHalveTypoMigration() {
        CollectionInfo collection = new WestPoint();
        ParcelableHashMap parameters = new ParcelableHashMap();
        collection.getCreationParameters(parameters);

        assertLegacyValuesAreMigrated(collection, "West Point Mint",
                "West Point Halve Typo", null, parameters,
                new String[][]{{CoinSlot.COL_COIN_IDENTIFIER,
                        "2014 W Reverse Proof Kennedy Half",
                        "2014 W Reverse Proof Kennedy Halve", null, null}});
    }

    /**
     * Builds Washington quarter creation parameters with the given silver/clad checkboxes
     * and every mint mark enabled.
     */
    private ParcelableHashMap getWashingtonParams(CollectionInfo collection,
                                                  boolean showSilver, boolean showClad) {
        ParcelableHashMap parameters = new ParcelableHashMap();
        collection.getCreationParameters(parameters);
        parameters.put(CoinPageCreator.OPT_SHOW_MINT_MARKS, Boolean.TRUE);
        parameters.put(CoinPageCreator.OPT_SHOW_MINT_MARK_1, Boolean.TRUE);
        parameters.put(CoinPageCreator.OPT_SHOW_MINT_MARK_2, Boolean.TRUE);
        parameters.put(CoinPageCreator.OPT_SHOW_MINT_MARK_3, Boolean.TRUE);
        parameters.put(CoinPageCreator.OPT_SHOW_MINT_MARK_4, Boolean.TRUE);
        parameters.put(CoinPageCreator.OPT_SHOW_MINT_MARK_5, Boolean.TRUE);
        parameters.put(CoinPageCreator.OPT_CHECKBOX_1, showSilver);
        parameters.put(CoinPageCreator.OPT_CHECKBOX_2, showClad);
        return parameters;
    }

    /**
     * A pre-V27 Washington quarter collection with both Silver and Clad enabled has every
     * 1932-1964 coin twice, because the clad branch had no year floor. The migration must
     * deduplicate it while preserving collected status and leaving custom coins alone.
     */
    @Test
    public void test_WashingtonQuartersCladSilverDeduplication() {

        CollectionInfo collection = new WashingtonQuarters();
        String coinType = "Washington Quarters";
        String collectionName = "Washington Clad Silver Dup";

        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();

        ParcelableHashMap parameters = getWashingtonParams(collection, true, true);
        createV23FromPopulateWithParams(db, collection, coinType, collectionName, null, parameters);

        // Re-create the pre-V27 duplication: every 1932-1964 coin was emitted by both the
        // clad and the silver branch. Mark one duplicate collected to prove the status
        // survives onto the kept row.
        ArrayList<CoinSlot> generated = new ArrayList<>();
        collection.populateCollectionLists(parameters, generated);
        int duplicated = 0;
        for (CoinSlot coin : generated) {
            int year;
            try {
                year = Integer.parseInt(coin.getIdentifier());
            } catch (NumberFormatException ignored) {
                continue;
            }
            if (year >= 1965) {
                continue;
            }
            ContentValues values = new ContentValues();
            values.put(CoinSlot.COL_COIN_IDENTIFIER, coin.getIdentifier());
            values.put(CoinSlot.COL_COIN_MINT, coin.getMint());
            values.put(CoinSlot.COL_IN_COLLECTION, "1940".equals(coin.getIdentifier()) ? 1 : 0);
            values.put(CoinSlot.COL_SORT_ORDER, 9000 + duplicated);
            db.insert("[" + collectionName + "]", null, values);
            duplicated++;
        }
        assertTrue("Expected pre-1965 coins to duplicate", duplicated > 0);

        // A user-added coin that collides with a generated identifier must survive
        ContentValues customCoin = new ContentValues();
        customCoin.put(CoinSlot.COL_COIN_IDENTIFIER, "1950");
        customCoin.put(CoinSlot.COL_COIN_MINT, "");
        customCoin.put(CoinSlot.COL_IN_COLLECTION, 1);
        customCoin.put(CoinSlot.COL_SORT_ORDER, 9999);
        customCoin.put(CoinSlot.COL_CUSTOM_COIN, 1);
        db.insert("[" + collectionName + "]", null, customCoin);

        ContentValues totalUpdate = new ContentValues();
        totalUpdate.put(CollectionListInfo.COL_TOTAL, generated.size() + duplicated + 1);
        db.update(CollectionListInfo.TBL_COLLECTION_INFO, totalUpdate,
                CollectionListInfo.COL_NAME + "=?", new String[]{collectionName});

        db.close();
        testDbHelper.close();

        assertUpgradedMatchesGenerated(collection, collectionName, parameters, "1950", true);
    }

    /**
     * A pre-V27 clad-only Washington quarter collection has 1932-1964 coins that the clad
     * branch should never have produced — those quarters are silver. They exist exactly
     * once, so deduplication cannot help; the migration must delete them outright while
     * leaving custom coins alone.
     */
    @Test
    public void test_WashingtonQuartersCladOnlyPre1965Removal() {

        CollectionInfo collection = new WashingtonQuarters();
        String coinType = "Washington Quarters";
        String collectionName = "Washington Clad Only";

        TestDatabaseHelperV23 testDbHelper = new TestDatabaseHelperV23(ApplicationProvider.getApplicationContext());
        SQLiteDatabase db = testDbHelper.getWritableDatabase();

        ParcelableHashMap parameters = getWashingtonParams(collection, false, true);
        createV23FromPopulateWithParams(db, collection, coinType, collectionName, null, parameters);

        // Re-create the pre-V27 clad branch, which ran with no year floor. Mark them
        // collected to prove the removal is unconditional, as intended.
        int added = 0;
        for (int year = 1932; year < 1965; year++) {
            if (year == 1933) {
                continue;
            }
            String identifier = Integer.toString(year);
            for (String mint : new String[]{"", "D", "S"}) {
                ContentValues values = new ContentValues();
                values.put(CoinSlot.COL_COIN_IDENTIFIER, identifier);
                values.put(CoinSlot.COL_COIN_MINT, mint);
                values.put(CoinSlot.COL_IN_COLLECTION, 1);
                values.put(CoinSlot.COL_SORT_ORDER, 9000 + added);
                db.insert("[" + collectionName + "]", null, values);
                added++;
            }
        }
        assertTrue("Expected legacy pre-1965 clad coins", added > 0);

        // A user-added pre-1965 coin must survive even though the generated ones don't
        ContentValues customCoin = new ContentValues();
        customCoin.put(CoinSlot.COL_COIN_IDENTIFIER, "1940");
        customCoin.put(CoinSlot.COL_COIN_MINT, "Custom");
        customCoin.put(CoinSlot.COL_IN_COLLECTION, 1);
        customCoin.put(CoinSlot.COL_SORT_ORDER, 9999);
        customCoin.put(CoinSlot.COL_CUSTOM_COIN, 1);
        db.insert("[" + collectionName + "]", null, customCoin);

        ArrayList<CoinSlot> generated = new ArrayList<>();
        collection.populateCollectionLists(parameters, generated);
        ContentValues totalUpdate = new ContentValues();
        totalUpdate.put(CollectionListInfo.COL_TOTAL, generated.size() + added + 1);
        db.update(CollectionListInfo.TBL_COLLECTION_INFO, totalUpdate,
                CollectionListInfo.COL_NAME + "=?", new String[]{collectionName});

        db.close();
        testDbHelper.close();

        assertUpgradedMatchesGenerated(collection, collectionName, parameters, "1940", false);
    }

    /**
     * Launches the app to run the pending upgrade, then asserts that the non-custom coins
     * exactly match a freshly generated collection and that the single custom coin
     * survived.
     *
     * @param collection        the collection type
     * @param collectionName    name of the upgraded collection
     * @param parameters        creation parameters used to build the reference list
     * @param customIdentifier  identifier of the custom coin that must survive
     * @param expectCollectedAt whether a pre-1965 "1940" coin should end up collected
     */
    private void assertUpgradedMatchesGenerated(final CollectionInfo collection,
                                                final String collectionName,
                                                final ParcelableHashMap parameters,
                                                final String customIdentifier,
                                                final boolean expectCollectedAt) {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(
                new Intent(ApplicationProvider.getApplicationContext(), MainActivity.class))) {
            scenario.onActivity(activity -> {

                ArrayList<CoinSlot> expectedCoins = new ArrayList<>();
                collection.populateCollectionLists(parameters, expectedCoins);

                ArrayList<CoinSlot> dbCoins = activity.mDbAdapter.getCoinList(collectionName, true);
                assertNotNull(dbCoins);

                ArrayList<CoinSlot> dbNonCustom = new ArrayList<>();
                ArrayList<CoinSlot> dbCustom = new ArrayList<>();
                for (CoinSlot coin : dbCoins) {
                    if (coin.isCustomCoin()) {
                        dbCustom.add(coin);
                    } else {
                        dbNonCustom.add(coin);
                    }
                }

                assertEquals("Non-custom coins should match a freshly created collection",
                        expectedCoins.size(), dbNonCustom.size());
                for (int i = 0; i < expectedCoins.size(); i++) {
                    assertEquals(expectedCoins.get(i).getIdentifier(), dbNonCustom.get(i).getIdentifier());
                    assertEquals(expectedCoins.get(i).getMint(), dbNonCustom.get(i).getMint());
                    assertEquals(expectedCoins.get(i).getImageId(), dbNonCustom.get(i).getImageId());
                }

                assertEquals("Custom coin should be preserved", 1, dbCustom.size());
                assertEquals(customIdentifier, dbCustom.get(0).getIdentifier());

                if (expectCollectedAt) {
                    // The collected status of a removed duplicate moves onto the kept row
                    boolean foundCollected = false;
                    for (CoinSlot coin : dbNonCustom) {
                        if ("1940".equals(coin.getIdentifier()) && coin.isInCollection()) {
                            foundCollected = true;
                            break;
                        }
                    }
                    assertTrue("Collected status should survive deduplication", foundCollected);
                }

                ArrayList<CollectionListInfo> collectionListEntries = new ArrayList<>();
                activity.mDbAdapter.getAllTables(collectionListEntries);
                boolean foundTable = false;
                for (CollectionListInfo info : collectionListEntries) {
                    if (collectionName.equals(info.getName())) {
                        foundTable = true;
                        assertEquals("Total should include the custom coin",
                                expectedCoins.size() + 1, info.getMax());
                        break;
                    }
                }
                assertTrue(foundTable);
            });
        }
    }
}
