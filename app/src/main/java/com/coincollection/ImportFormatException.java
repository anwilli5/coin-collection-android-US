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

import android.content.res.Resources;

import androidx.annotation.StringRes;

import java.util.Arrays;

/**
 * Thrown when an import file can't be parsed into valid collection data.
 * <p>
 * This is a checked exception on purpose: the import entry points must handle it
 * and turn it into a user-facing error string rather than letting a malformed
 * file crash the app or, worse, silently import mangled data.
 */
public class ImportFormatException extends Exception {

    @StringRes
    private final int mMessageResId;
    // Exceptions are Serializable, but the arguments don't have to be
    private final transient Object[] mMessageArgs;

    /**
     * @param messageResId string resource describing the problem to the user
     * @param messageArgs  format arguments for the string resource
     */
    public ImportFormatException(@StringRes int messageResId, Object... messageArgs) {
        this(null, messageResId, messageArgs);
    }

    /**
     * @param cause        underlying exception
     * @param messageResId string resource describing the problem to the user
     * @param messageArgs  format arguments for the string resource
     */
    public ImportFormatException(Throwable cause, @StringRes int messageResId, Object... messageArgs) {
        super("Invalid import data: " + Arrays.toString(messageArgs), cause);
        mMessageResId = messageResId;
        mMessageArgs = messageArgs;
    }

    /**
     * Gets the description to show to the user, in their language
     *
     * @param res used to look up the string
     * @return the description
     */
    public String getUserMessage(Resources res) {
        return res.getString(mMessageResId, mMessageArgs);
    }
}
