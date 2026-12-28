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

package com.spencerpages.collections;

import static com.coincollection.CoinSlot.COIN_SLOT_NAME_MINT_WHERE_CLAUSE;
import static com.coincollection.CoinSlot.COL_ADV_GRADE_INDEX;
import static com.coincollection.CoinSlot.COL_ADV_NOTES;
import static com.coincollection.CoinSlot.COL_ADV_QUANTITY_INDEX;
import static com.coincollection.CoinSlot.COL_COIN_IDENTIFIER;
import static com.coincollection.CoinSlot.COL_COIN_MINT;
import static com.coincollection.CoinSlot.COL_CUSTOM_COIN;
import static com.coincollection.CoinSlot.COL_IN_COLLECTION;
import static com.coincollection.DatabaseHelper.runSqlDelete;
import static com.coincollection.DatabaseHelper.runSqlUpdate;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;

import com.coincollection.CoinPageCreator;
import com.coincollection.CoinSlot;
import com.coincollection.CollectionInfo;
import com.coincollection.CollectionListInfo;
import com.coincollection.DatabaseHelper;
import com.spencerpages.R;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;

public class LincolnCents extends CollectionInfo {

    public static final String COLLECTION_TYPE = "Pennies";

    private static final Object[][] COIN_IDENTIFIERS = {
            {"Early Childhood", R.drawable.bicent_2009_early_childhood_unc},
            {"Formative Years", R.drawable.bicent_2009_formative_years_unc},
            {"Professional Life", R.drawable.bicent_2009_professional_life_unc},
            {"Presidency", R.drawable.bicent_2009_presidency_unc},
    };

    private static final HashMap<String, Integer> COIN_MAP = new HashMap<>();

    static {
        // Populate the COIN_MAP HashMap for quick image ID lookups later
        for (Object[] coinData : COIN_IDENTIFIERS) {
            COIN_MAP.put((String) coinData[0], (Integer) coinData[1]);
        }
        COIN_MAP.put("2026", R.drawable.semiq_2026_penny_obv_unc);
    }

    private static final Integer START_YEAR = 1909;
    private static final Integer STOP_YEAR = CoinPageCreator.OPTVAL_STILL_IN_PRODUCTION;

    // The only year the Philadelphia Mint put a "P" mint mark on a cent, marking its
    // 225th anniversary. Every other year's Philadelphia cents carry no mint mark.
    private static final int P_MINT_MARK_YEAR = 2017;

    private static final int OBVERSE_IMAGE_COLLECTED = R.drawable.obv_lincoln_cent_unc;

    private static final int REVERSE_IMAGE = R.drawable.rev_lincoln_cent_unc;

    @Override
    public String getCoinType() {
        return COLLECTION_TYPE;
    }

    @Override
    public int getCoinImageIdentifier() {
        return REVERSE_IMAGE;
    }

    @Override
    public int getCoinSlotImage(CoinSlot coinSlot, boolean ignoreImageId) {
        Integer slotImage = COIN_MAP.get(coinSlot.getIdentifier());
        return (slotImage != null) ? slotImage : OBVERSE_IMAGE_COLLECTED;
    }

    @Override
    public void getCreationParameters(HashMap<String, Object> parameters) {

        parameters.put(CoinPageCreator.OPT_EDIT_DATE_RANGE, Boolean.FALSE);
        parameters.put(CoinPageCreator.OPT_START_YEAR, START_YEAR);
        parameters.put(CoinPageCreator.OPT_STOP_YEAR, STOP_YEAR);
        parameters.put(CoinPageCreator.OPT_SHOW_MINT_MARKS, Boolean.FALSE);

        // Use the MINT_MARK_1 checkbox for whether to include 'P' coins
        parameters.put(CoinPageCreator.OPT_SHOW_MINT_MARK_1, Boolean.TRUE);
        parameters.put(CoinPageCreator.OPT_SHOW_MINT_MARK_1_STRING_ID, R.string.include_p);

        // Use the MINT_MARK_2 checkbox for whether to include 'D' coins
        parameters.put(CoinPageCreator.OPT_SHOW_MINT_MARK_2, Boolean.FALSE);
        parameters.put(CoinPageCreator.OPT_SHOW_MINT_MARK_2_STRING_ID, R.string.include_d);

        // Use the MINT_MARK_3 checkbox for whether to include 'S' coins
        parameters.put(CoinPageCreator.OPT_SHOW_MINT_MARK_3, Boolean.FALSE);
        parameters.put(CoinPageCreator.OPT_SHOW_MINT_MARK_3_STRING_ID, R.string.include_s);
    }

    @Override
    public void populateCollectionLists(HashMap<String, Object> parameters, ArrayList<CoinSlot> coinList) {

        int startYear = getIntegerParameter(parameters, CoinPageCreator.OPT_START_YEAR);
        int stopYear = getIntegerParameter(parameters, CoinPageCreator.OPT_STOP_YEAR);
        boolean showMintMarks = getBooleanParameter(parameters, CoinPageCreator.OPT_SHOW_MINT_MARKS);
        boolean showP = getBooleanParameter(parameters, CoinPageCreator.OPT_SHOW_MINT_MARK_1);
        boolean showD = getBooleanParameter(parameters, CoinPageCreator.OPT_SHOW_MINT_MARK_2);
        boolean showS = getBooleanParameter(parameters, CoinPageCreator.OPT_SHOW_MINT_MARK_3);
        int coinIndex = 0;

        boolean addedVdb = false;

        for (int i = startYear; i <= stopYear; i++) {

            // Support V.D.B.
            String year = Integer.toString(i);
            if (i == 1909 && !addedVdb) {
                year = "1909 V.D.B";
            }

            if (i == 2009) {

                // Add support for 2009 Lincoln Presidential Pennies
                for (Object[] coinData : COIN_IDENTIFIERS) {
                    String bicentIdentifier = (String) coinData[0];

                    if (showMintMarks) {
                        if (showP) {
                            coinList.add(new CoinSlot(bicentIdentifier, "", coinIndex++));
                        }
                        if (showD) {
                            coinList.add(new CoinSlot(bicentIdentifier, "D", coinIndex++));
                        }
                    } else {
                        coinList.add(new CoinSlot(bicentIdentifier, "", coinIndex++));
                    }
                }
                continue;
            }

            if (showMintMarks) {
                // The Philadelphia Mint struck no cents in 1922
                if (showP && i != 1922) {
                    // The P was never on any Pennies, except for 2017, when it was added to
                    // mark the Philadelphia Mint's 225th anniversary
                    coinList.add(new CoinSlot(year, (i == P_MINT_MARK_YEAR) ? "P" : "", coinIndex++));
                }
                if (showD) {
                    if (i != 1909 && i != 1910 && i != 1921 && i != 1923 && i != 1965 && i != 1966 && i != 1967) {
                        coinList.add(new CoinSlot(year, "D", coinIndex++));
                    }
                    if (i == 1922) {
                        // A Denver cent struck without its mint mark, collected as a variety
                        coinList.add(new CoinSlot(year, "No D", coinIndex++));
                    }
                }
                if (showS) {
                    if (i <= 1974 && i != 1922 && i != 1932 && i != 1933 && i != 1934 && (i < 1956 || i > 1967)) {
                        coinList.add(new CoinSlot(year, "S", coinIndex++));
                    }
                }
            } else {
                coinList.add(new CoinSlot(year, "", coinIndex++));
            }

            // If we are adding in the VDB, turn this off
            if (i == 1909 && !addedVdb) {
                i--;
                addedVdb = true;
            }
        }
    }

    @Override
    public int getAttributionResId() {
        return R.string.attr_mint;
    }

    @Override
    public int getStartYear() {
        return START_YEAR;
    }

    @Override
    public int getStopYear() {
        return STOP_YEAR;
    }

    /**
     * Gets the mint variants to use when adding coins during a database upgrade. This can't
     * use DatabaseHelper.addFromYear's default "P"/"D" mint list because the "P" mint mark
     * was only ever on the 2017 penny, so Philadelphia coins from every other year are
     * stored with an empty mint mark (matching populateCollectionLists).
     *
     * @param collectionListInfo the collection info
     * @param year               coin year
     * @return ordered map of mint mark flag to mint mark string
     */
    private static LinkedHashMap<Long, String> getUpgradeMintVariants(CollectionListInfo collectionListInfo,
                                                                      int year) {
        LinkedHashMap<Long, String> mintVariants = new LinkedHashMap<>();
        if (collectionListInfo.hasMintMarks()) {
            mintVariants.put(CollectionListInfo.MINT_P, (year == P_MINT_MARK_YEAR) ? "P" : "");
            mintVariants.put(CollectionListInfo.MINT_D, "D");
        } else {
            // Key of 0 is unconditional — (flags & 0) == 0 is always true
            mintVariants.put(0L, "");
        }
        return mintVariants;
    }

    /**
     * Adds the coins for a new year, using the penny-specific mint variants
     *
     * @param db                 database
     * @param collectionListInfo the collection info
     * @param year               coin year
     * @return total number of coins added
     */
    private static int addPennyYear(SQLiteDatabase db, CollectionListInfo collectionListInfo, int year) {
        return DatabaseHelper.addFromYear(db, collectionListInfo, year - 1, year,
                String.valueOf(year), getUpgradeMintVariants(collectionListInfo, year), -1);
    }

    /**
     * Replaces the 1922 cent without a mint mark, which collections with mint marks listed as
     * a Philadelphia coin, with the "No D" variety of the Denver cent. Custom coins are left
     * alone, since their mint marks are user-entered.
     *
     * @param db                 database
     * @param collectionListInfo the collection info
     * @return total number of coins added minus coins removed
     */
    private static int replacePlain1922Cent(SQLiteDatabase db, CollectionListInfo collectionListInfo) {
        if (!collectionListInfo.hasMintMarks()) {
            // One coin per year, so the 1922 coin stands for any 1922 cent
            return 0;
        }

        String tableName = collectionListInfo.getName();
        String[] plain1922 = {"1922", ""};
        String generatedCoinClause = COIN_SLOT_NAME_MINT_WHERE_CLAUSE + " AND " + COL_CUSTOM_COIN + "=0";
        ContentValues values = new ContentValues();
        values.put(COL_COIN_MINT, "No D");

        if (collectionListInfo.hasDMintMarks()) {
            if (!collectionListInfo.hasPMintMarks()) {
                return DatabaseHelper.addCoinAfter(db, tableName, "1922", "D", "1922", "No D", -1);
            }
            // Relabel the coin so that it keeps its collected status and details. If it's
            // missing, the user deleted it, so don't bring it back.
            runSqlUpdate(db, tableName, values, generatedCoinClause, plain1922);
            DatabaseHelper.putMintsInOrder(db, tableName, "1922", "D", "No D");
            return 0;
        }

        // Without Denver coins the coin doesn't belong in the collection, so remove it if the
        // user never filled it in
        int removed = runSqlDelete(db, tableName, generatedCoinClause
                + " AND IFNULL(" + COL_IN_COLLECTION + ",0)=0"
                + " AND IFNULL(" + COL_ADV_GRADE_INDEX + ",0)=0"
                + " AND IFNULL(" + COL_ADV_QUANTITY_INDEX + ",0)=0"
                + " AND IFNULL(" + COL_ADV_NOTES + ",'')=''", plain1922);

        // Otherwise keep it as a custom coin. Editing the collection's options drops any
        // other coin that a new collection wouldn't have.
        values.put(COL_CUSTOM_COIN, 1);
        runSqlUpdate(db, tableName, values, generatedCoinClause, plain1922);
        return -removed;
    }

    @Override
    public int onCollectionDatabaseUpgrade(SQLiteDatabase db, CollectionListInfo collectionListInfo,
                                           int oldVersion, int newVersion) {
        String tableName = collectionListInfo.getName();
        int total = 0;

        if (oldVersion <= 2) {
            // Remove 1921 D Penny
            total -= runSqlDelete(db, tableName, COIN_SLOT_NAME_MINT_WHERE_CLAUSE, new String[]{"1921", "D"});
        }

        if (oldVersion <= 3) {

            // 1. Bug fix: The bicentennials should not display mint mark "P"
            ContentValues values = new ContentValues();
            values.put(COL_COIN_MINT, "");
            // 2017 is excluded because it's the one year the Philadelphia Mint struck the
            // cent with a "P". A database this old can't contain 2017 coins yet, but the
            // exclusion keeps this correct regardless of when it runs.
            runSqlUpdate(db, tableName, values,
                    COL_COIN_MINT + "=? AND " + COL_COIN_IDENTIFIER + "!=?",
                    new String[]{"P", "2017"});

            // 3. 1909 V.D.B. - Can't do anything since it is in the middle of the collection

            // Add in new 2013 coins if applicable
            total += addPennyYear(db, collectionListInfo, 2013);
        }

        if (oldVersion <= 4) {
            // Add in new 2014 coins if applicable
            total += addPennyYear(db, collectionListInfo, 2014);
        }

        if (oldVersion <= 6) {
            // Add in new 2015 coins if applicable
            total += addPennyYear(db, collectionListInfo, 2015);
        }

        if (oldVersion <= 7) {
            // Add in new 2016 coins if applicable
            total += addPennyYear(db, collectionListInfo, 2016);
        }

        if (oldVersion <= 8) {
            // Add in new 2017 coins if applicable
            total += addPennyYear(db, collectionListInfo, 2017);
        }

        if (oldVersion <= 11) {
            // Add in new 2018 coins if applicable
            total += addPennyYear(db, collectionListInfo, 2018);
        }

        if (oldVersion <= 12) {
            // Add in new 2019 coins if applicable
            total += addPennyYear(db, collectionListInfo, 2019);
        }

        if (oldVersion <= 13) {
            // Add in new 2020 coins if applicable
            total += addPennyYear(db, collectionListInfo, 2020);
        }

        if (oldVersion <= 15) {
            // Add in new 2021 coins if applicable
            total += addPennyYear(db, collectionListInfo, 2021);
        }

        if (oldVersion <= 17) {
            // Add in new 2022 coins if applicable
            total += addPennyYear(db, collectionListInfo, 2022);
        }

        if (oldVersion <= 18) {
            // Add in new 2023 coins if applicable
            total += addPennyYear(db, collectionListInfo, 2023);
        }

        if (oldVersion <= 19) {
            // Add in new 2024 coins if applicable
            total += addPennyYear(db, collectionListInfo, 2024);
        }

        if (oldVersion <= 22) {
            // Add in new 2025 coins if applicable
            total += addPennyYear(db, collectionListInfo, 2025);
        }

        if (oldVersion <= 23) {
            // Remove duplicates from the off-by-one version check bug (PR #280)
            ArrayList<String> dupIdentifiers = new ArrayList<>();
            dupIdentifiers.add("2021");
            dupIdentifiers.add("2022");
            dupIdentifiers.add("2023");
            dupIdentifiers.add("2024");
            total -= DatabaseHelper.removeDuplicateCoinsByIdentifier(db, collectionListInfo, dupIdentifiers);
        }

        if (oldVersion <= 23) {
            // Add in new 2026 coins if applicable
            total += addPennyYear(db, collectionListInfo, 2026);
        }

        if (oldVersion <= 27) {
            total += replacePlain1922Cent(db, collectionListInfo);
        }

        return total;
    }
}
