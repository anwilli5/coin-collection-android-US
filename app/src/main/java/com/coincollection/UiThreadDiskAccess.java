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

import android.os.StrictMode;

/**
 * Allows disk access on the current thread until closed, for the few places where
 * the UI thread has to wait for the disk. Use it with try-with-resources around
 * just the disk access, so that StrictMode keeps reporting any other
 * <p>
 * This is for small updates that must be stored before the screen shows them.
 * Loading something to display goes through {@link BaseActivity#loadFromDatabase}
 */
final class UiThreadDiskAccess implements AutoCloseable {

    // allowThreadDiskWrites() allows reads too
    private final StrictMode.ThreadPolicy mPreviousPolicy = StrictMode.allowThreadDiskWrites();

    @Override
    public void close() {
        StrictMode.setThreadPolicy(mPreviousPolicy);
    }
}
