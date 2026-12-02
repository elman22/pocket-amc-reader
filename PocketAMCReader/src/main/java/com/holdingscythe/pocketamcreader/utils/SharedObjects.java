/*
    This file is part of Pocket AMC Reader.
    Copyright © 2010-2026 Elman <holdingscythe@zoznam.sk>

    Pocket AMC Reader is free software: you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation, either version 3 of the License, or
    (at your option) any later version.

    Pocket AMC Reader is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with Pocket AMC Reader.  If not, see <http://www.gnu.org/licenses/>.
 */

package com.holdingscythe.pocketamcreader.utils;

import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;

import com.holdingscythe.pocketamcreader.MovieListFragment;
import com.holdingscythe.pocketamcreader.catalog.Movies;
import com.holdingscythe.pocketamcreader.catalog.MoviesAdapter;
import com.holdingscythe.pocketamcreader.filters.Filters;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class SharedObjects {
    // Singleton instance
    private static SharedObjects instance = null;

    // Static reference to opened database
    public SQLiteDatabase db;
    public SQLiteStatement dbInsertStatement;
    public SQLiteStatement dbInsertCustomStatement;
    public SQLiteStatement dbInsertExtraStatement;
    public int dbReferences = 0;

    // Global variables
    public String[] moviesProjection = Movies.MOVIES_PROJECTION;
    public SharedPreferences preferences;
    public final SimpleDateFormat dateAddedFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    private DateFormat dateFormat;
    private Locale dateFormatLocale;
    public int deviceWidthPixels = 0;
    public int actionBarHeight = 0;
    public int heroImageHeight = 0;

    // References between intents
    public boolean twoPane = false;

    /**
     * Position in the list of the movie which is displayed in the detail (NO_POSITION: none). It survives a change of
     * the layout (e.g. a foldable is folded or unfolded), when the list or the detail screen is created again.
     */
    public int selectedPosition = -1;
    public MoviesAdapter recyclerMovieAdapter;
    public MovieListFragment movieListFragment;
    /**
     * The filters of the list, always the latest ones. The list gets its state from the system when it is created
     * again (e.g. after a screen rotation), but that state is saved when the list is stopped, so it does not contain a
     * filter added later from the detail screen. The list takes the filters from here instead.
     */
    public Filters filters;
    public boolean moviesListActivityRefreshRequested = false;
    public boolean restartAppRequested = false;

    protected SharedObjects() {
        // Exists only to defeat instantiation.
    }

    /**
     * Returns the format used to show dates to the user. The format follows the language of the application, so it is
     * created again when the language is changed (see {@link LanguageManager}), instead of being created only once
     * when the application starts. Not thread-safe, use it from the UI thread.
     *
     * @return the date format for the current locale
     */
    public DateFormat getDateFormat() {
        Locale locale = Locale.getDefault();
        if (dateFormat == null || !locale.equals(dateFormatLocale)) {
            dateFormat = DateFormat.getDateInstance(DateFormat.DEFAULT, locale);
            dateFormatLocale = locale;
        }
        return dateFormat;
    }

    public static SharedObjects getInstance() {
        if (instance == null) {
            instance = new SharedObjects();
        }
        return instance;
    }

}
