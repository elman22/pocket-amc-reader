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

package com.holdingscythe.pocketamcreader;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.database.Cursor;
import android.os.Bundle;
import android.text.InputType;
import android.text.method.DigitsKeyListener;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.google.android.material.appbar.AppBarLayout;
import com.holdingscythe.pocketamcreader.catalog.Movies;
import com.holdingscythe.pocketamcreader.catalog.MoviesAdapter;
import com.holdingscythe.pocketamcreader.catalog.MoviesDataProvider;
import com.holdingscythe.pocketamcreader.filters.Filter;
import com.holdingscythe.pocketamcreader.filters.FilterField;
import com.holdingscythe.pocketamcreader.filters.FilterOperator;
import com.holdingscythe.pocketamcreader.filters.Filters;
import com.holdingscythe.pocketamcreader.settings.SettingsActivity;
import com.holdingscythe.pocketamcreader.settings.SettingsConstants;
import com.holdingscythe.pocketamcreader.utils.DecimalInput;
import com.holdingscythe.pocketamcreader.utils.FragmentUtils;
import com.holdingscythe.pocketamcreader.utils.SharedObjects;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.SearchView;
import androidx.core.os.BundleCompat;
import androidx.core.view.MenuProvider;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.Lifecycle;
import androidx.preference.PreferenceManager;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


/**
 * A list fragment representing a list of Movies. This fragment
 * also supports tablet devices by allowing list items to be given an
 * 'activated' state upon selection. This helps indicate which item is
 * currently being viewed in a {@link MovieDetailFragment}.
 * Activities containing this fragment MUST implement the {@link Callbacks}
 * interface.
 */
public class MovieListFragment extends androidx.fragment.app.Fragment implements View.OnClickListener {

    /**
         * Items of the sort menu: sort order and the field the list is sorted by. Resource ids are not constants, so
         * they can't be used in a switch.
         */
        private record SortOption(String order, String field) {
    }

    private static final Map<Integer, SortOption> SORT_OPTIONS = new HashMap<>();

    static {
        SORT_OPTIONS.put(R.id.menu_sort_formattedtitle_asc,
                new SortOption(Movies.SORT_ORDER_TITLE_ASC, Movies.FORMATTED_TITLE));
        SORT_OPTIONS.put(R.id.menu_sort_formattedtitle_desc,
                new SortOption(Movies.SORT_ORDER_TITLE_DESC, Movies.FORMATTED_TITLE));
        SORT_OPTIONS.put(R.id.menu_sort_number_asc, new SortOption(Movies.SORT_ORDER_NUMBER_ASC, Movies.NUMBER));
        SORT_OPTIONS.put(R.id.menu_sort_number_desc, new SortOption(Movies.SORT_ORDER_NUMBER_DESC, Movies.NUMBER));
        SORT_OPTIONS.put(R.id.menu_sort_rating_asc, new SortOption(Movies.SORT_ORDER_RATING_ASC, Movies.RATING));
        SORT_OPTIONS.put(R.id.menu_sort_rating_desc, new SortOption(Movies.SORT_ORDER_RATING_DESC, Movies.RATING));
        SORT_OPTIONS.put(R.id.menu_sort_medialabel_asc,
                new SortOption(Movies.SORT_ORDER_MEDIALABEL_ASC, Movies.MEDIA_LABEL));
        SORT_OPTIONS.put(R.id.menu_sort_medialabel_desc,
                new SortOption(Movies.SORT_ORDER_MEDIALABEL_DESC, Movies.MEDIA_LABEL));
        SORT_OPTIONS.put(R.id.menu_sort_length_asc, new SortOption(Movies.SORT_ORDER_LENGTH_ASC, Movies.LENGTH));
        SORT_OPTIONS.put(R.id.menu_sort_length_desc, new SortOption(Movies.SORT_ORDER_LENGTH_DESC, Movies.LENGTH));
        SORT_OPTIONS.put(R.id.menu_sort_year_asc, new SortOption(Movies.SORT_ORDER_YEAR_ASC, Movies.YEAR));
        SORT_OPTIONS.put(R.id.menu_sort_year_desc, new SortOption(Movies.SORT_ORDER_YEAR_DESC, Movies.YEAR));
        SORT_OPTIONS.put(R.id.menu_sort_date_asc, new SortOption(Movies.SORT_ORDER_DATE_ASC, Movies.DATE));
        SORT_OPTIONS.put(R.id.menu_sort_date_desc, new SortOption(Movies.SORT_ORDER_DATE_DESC, Movies.DATE));
        SORT_OPTIONS.put(R.id.menu_sort_borrower_asc, new SortOption(Movies.SORT_ORDER_BORROWER_ASC, Movies.BORROWER));
        SORT_OPTIONS.put(R.id.menu_sort_borrower_desc,
                new SortOption(Movies.SORT_ORDER_BORROWER_DESC, Movies.BORROWER));
        SORT_OPTIONS.put(R.id.menu_sort_color_tag_asc,
                new SortOption(Movies.SORT_ORDER_COLOR_TAG_ASC, Movies.COLOR_TAG));
        SORT_OPTIONS.put(R.id.menu_sort_color_tag_desc,
                new SortOption(Movies.SORT_ORDER_COLOR_TAG_DESC, Movies.COLOR_TAG));
        SORT_OPTIONS.put(R.id.menu_sort_originaltitle_asc,
                new SortOption(Movies.SORT_ORDER_ORIGINAL_TITLE_ASC, Movies.ORIGINAL_TITLE));
        SORT_OPTIONS.put(R.id.menu_sort_originaltitle_desc,
                new SortOption(Movies.SORT_ORDER_ORIGINAL_TITLE_DESC, Movies.ORIGINAL_TITLE));
        SORT_OPTIONS.put(R.id.menu_sort_translatedtitle_asc,
                new SortOption(Movies.SORT_ORDER_TRANSLATED_TITLE_ASC, Movies.TRANSLATED_TITLE));
        SORT_OPTIONS.put(R.id.menu_sort_translatedtitle_desc,
                new SortOption(Movies.SORT_ORDER_TRANSLATED_TITLE_DESC, Movies.TRANSLATED_TITLE));
        SORT_OPTIONS.put(R.id.menu_sort_datewatched_asc,
                new SortOption(Movies.SORT_ORDER_DATE_WATCHED_ASC, Movies.DATE_WATCHED));
        SORT_OPTIONS.put(R.id.menu_sort_datewatched_desc,
                new SortOption(Movies.SORT_ORDER_DATE_WATCHED_DESC, Movies.DATE_WATCHED));
        SORT_OPTIONS.put(R.id.menu_sort_userrating_asc,
                new SortOption(Movies.SORT_ORDER_USER_RATING_ASC, Movies.USER_RATING));
        SORT_OPTIONS.put(R.id.menu_sort_userrating_desc,
                new SortOption(Movies.SORT_ORDER_USER_RATING_DESC, Movies.USER_RATING));
        SORT_OPTIONS.put(R.id.menu_sort_certification_asc,
                new SortOption(Movies.SORT_ORDER_CERTIFICATION_ASC, Movies.CERTIFICATION));
        SORT_OPTIONS.put(R.id.menu_sort_certification_desc,
                new SortOption(Movies.SORT_ORDER_CERTIFICATION_DESC, Movies.CERTIFICATION));
    }

    /**
     * The serialization (saved instance state) Bundle key representing the activated item position. Only used on
     * tablets.
     */
    private static final String STATE_ACTIVATED_POSITION = "activated_position";

    // Saved current state of filters
    private static final String STATE_FILTERS = "active_filters";
    private static final String STATE_FILTER_QUERY = "active_filter_query";

    /**
     * The fragment's current callback object, which is notified of list item clicks.
     */
    private Callbacks mCallbacks = sDummyCallbacks;

    /**
     * The current activated item position. Only used on tablets.
     */
    private int mActivatedPosition = RecyclerView.NO_POSITION;

    /**
     * Is the movie displayed in the detail pane highlighted in the list? Only in the two-pane layout.
     */
    private boolean mActivateOnItemClick = false;

    /**
     * The cursor of the movies which are displayed in the detail pane (two-pane layout).
     */
    private Cursor mDetailCursor;

    private MoviesDataProvider mMoviesDataProvider;
    private MoviesAdapter mMoviesAdapter;
    private Filters mFilters;
    private String mFilterQuery;
    private RecyclerView mRecyclerView;
    private RecyclerView.LayoutManager mGridLayoutManager, mLinearLayoutManager;
    private TextView mHeaderListCountView;
    private TextView mFilterHeaderLabelText;
    private TextView mFilterHeaderText;
    private MenuItem mSearchMenuItem;
    private Menu mMenu;

    // Date picker variables
    private int mDpYear;
    private int mDpMonth;
    private int mDpDay;

    // Recycler views
    private final int GRID = 0;
    private final int LIST = 1;
    private int mViewType;
    private CursorAdapterObserver mAdapterObserver;

    protected class CursorAdapterObserver extends RecyclerView.AdapterDataObserver {
        CursorAdapterObserver() {
        }

        private boolean mUpdateScheduled = false;
        private final Runnable mUpdate = () -> {
            mUpdateScheduled = false;
            if (isAdded()) {
                updateHeaderInfo();
                // Other movies than the displayed ones (a new cursor): show the first one. Changes of the items, e.g.
                // of the highlighted one, are no reason to change the movie in the detail pane.
                if (mMoviesAdapter.getCursor() != mDetailCursor) {
                    resetDetailPager(false);
                }
            }
        };

        /**
         * A new cursor is reported by several range events, update the screen once
         */
        private void scheduleUpdate() {
            if (!mUpdateScheduled && mRecyclerView != null) {
                mUpdateScheduled = true;
                mRecyclerView.post(mUpdate);
            }
        }

        @Override
        public void onChanged() {
            scheduleUpdate();
        }

        @Override
        public void onItemRangeChanged(int positionStart, int itemCount) {
            scheduleUpdate();
        }

        @Override
        public void onItemRangeInserted(int positionStart, int itemCount) {
            scheduleUpdate();
        }

        @Override
        public void onItemRangeRemoved(int positionStart, int itemCount) {
            scheduleUpdate();
        }
    }

    protected class FilterDatePickerListener implements DatePickerDialog.OnDateSetListener {
        private final FilterField mFilterField;
        private final FilterOperator mFilterOperator;
        private boolean mIsFilterSet = false; // workaround because Android calls onDateSet twice

        FilterDatePickerListener(FilterField filterField, FilterOperator filterOperator) {
            mFilterField = filterField;
            mFilterOperator = filterOperator;
        }

        @Override
        public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
            if (!mIsFilterSet) {
                // Same format as the dates in the catalog (yyyy-MM-dd), independent of the application language
                String filterValue = String.format(Locale.US, "%04d-%02d-%02d", year, monthOfYear + 1, dayOfMonth);
                mFilters.addFilter(new Filter(mFilterField, mFilterOperator, filterValue));
                mIsFilterSet = true;
                refreshList();
            }
        }
    }

    /**
     * A callback interface that all activities containing this fragment must
     * implement. This mechanism allows activities to be notified of item selections.
     */
    public interface Callbacks {
        /**
         * Callback for when an item has been selected.
         */
        void onItemSelected(String id);

        /**
         * Callback for when there is no movie to be displayed in the detail pane (the list is empty).
         */
        default void onSelectionCleared() {
        }
    }

    /**
     * A dummy implementation of the {@link Callbacks} interface that does
     * nothing. Used only when this fragment is not attached to an activity.
     */
    private static final Callbacks sDummyCallbacks = id -> {
    };

    /**
     * Mandatory empty constructor for the fragment manager to instantiate the
     * fragment (e.g. upon screen orientation changes).
     */
    public MovieListFragment() {
        mFilterQuery = "";
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Prepare date picker
        final Calendar c = Calendar.getInstance();
        mDpYear = c.get(Calendar.YEAR);
        mDpMonth = c.get(Calendar.MONTH);
        mDpDay = c.get(Calendar.DAY_OF_MONTH);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_movie_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Menu of the list. It is shown while the view is resumed.
        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                createMenu(menu, menuInflater);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                return handleMenuItem(menuItem);
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);

        // Preparation which needs the views of the activity
        FragmentUtils.runWhenActivityCreated(this, () -> onActivityReady(savedInstanceState));

        // Restore the previously serialized activated item position.
        if (savedInstanceState != null && savedInstanceState.containsKey(STATE_ACTIVATED_POSITION)) {
            // Only remembered here: the position which is shared by the screens is newer (see resetDetailPager)
            mActivatedPosition = savedInstanceState.getInt(STATE_ACTIVATED_POSITION);
        }
    }

    @SuppressLint("StringFormatInvalid")
    private void onActivityReady(Bundle savedInstanceState) {
        // Read preferences
        if (SharedObjects.getInstance().preferences == null) {
            // Prepare Shared Objects
            SharedObjects.getInstance().preferences = PreferenceManager.getDefaultSharedPreferences
                    (requireActivity().getApplicationContext());
        }

        // Setup filters: when the screen is created again, take the latest filters (a filter may have been added in
        // the detail while the saved state of this screen was already taken), or the saved ones when the process was
        // restarted in the meantime
        if (savedInstanceState != null && SharedObjects.getInstance().filters != null) {
            mFilters = SharedObjects.getInstance().filters;
        } else if (savedInstanceState != null && savedInstanceState.containsKey(STATE_FILTERS)) {
            try {
                mFilters = BundleCompat.getSerializable(savedInstanceState, STATE_FILTERS, Filters.class);
            } catch (Exception ex) {
                Log.w(S.TAG, "Error de-serializing mFilters: " + ex);
                mFilters = new Filters();
            }
        } else {
            mFilters = new Filters();
        }
        assert mFilters != null;
        mFilters.setContext(getActivity());
        SharedObjects.getInstance().filters = mFilters;

        // Setup filter query from bundle
        if (savedInstanceState != null && savedInstanceState.containsKey(STATE_FILTER_QUERY)) {
            mFilterQuery = savedInstanceState.getString(STATE_FILTER_QUERY);
        }

        // Setup database and filters
        mMoviesDataProvider = new MoviesDataProvider(getActivity());
        mMoviesDataProvider.setFilters(mFilters);

        // Prepare recycler view
        mRecyclerView = requireView().findViewById(R.id.movie_list_recycler);

        // Define layout managers
        mLinearLayoutManager = new LinearLayoutManager(requireActivity().getApplicationContext());
        // The number of columns depends on the screen (res/values*/integers.xml)
        Resources resources = requireActivity().getResources();
        int gridSpan = resources.getInteger(resources.getConfiguration().orientation == Configuration
                .ORIENTATION_PORTRAIT ? R.integer.grid_span : R.integer.grid_span_landscape);
        mGridLayoutManager = new GridLayoutManager(requireActivity().getApplicationContext(), gridSpan);

        // Setting view preference or list as default view
        mViewType = SharedObjects.getInstance().preferences.getInt(SettingsConstants.KEY_PREF_MOVIE_LIST_VIEW_ID, LIST);

        // Add counter header
        mHeaderListCountView = requireActivity().findViewById(R.id.nowShowing);
        LinearLayout headerView = requireActivity().findViewById(R.id.showing_info_layout);
        headerView.setOnClickListener(this);

        // Add filter header
        mFilterHeaderLabelText = requireActivity().findViewById(R.id.filter_label);
        mFilterHeaderText = requireActivity().findViewById(R.id.filter_detail);
        RelativeLayout headerViewFilter = requireActivity().findViewById(R.id.filter_info_layout);
        headerViewFilter.setOnClickListener(this);

        // Prepare adapter to list
        prepareMoviesAdapter();

        mRecyclerView.setNestedScrollingEnabled(true);

        // Prepare recycler view
        if (mViewType == GRID) {
            mRecyclerView.setLayoutManager(mGridLayoutManager);
        } else {
            mRecyclerView.setLayoutManager(mLinearLayoutManager);
        }
        mRecyclerView.setAdapter(mMoviesAdapter);

        // Update list header views info
        updateHeaderInfo();

        // Store references
        SharedObjects.getInstance().movieListFragment = this;

        // Show welcome screen if zero movies are displayed
        if (mMoviesAdapter.getItemCount() == 0 && mFilters.getCount() == 0) {
            AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
            builder.setTitle(getString(R.string.welcome_title));
            builder.setMessage(String.format(getString(R.string.welcome_message), getString(R.string.menu_settings),
                    getString(R.string.pref_setting_catalog), getString(R.string.pref_setting_encoding)));
            builder.setNeutralButton(getString(R.string.welcome_dialog_dismiss), (dialog, id) -> {
                dialog.cancel();
                startActivity(new Intent(getActivity(), SettingsActivity.class));
            });
            AlertDialog alertDialog = builder.create();
            alertDialog.show();
        }

        resetDetailPager(true);
    }

    @Override
    public void onAttach(@NonNull Activity activity) {
        super.onAttach(activity);

        // Activities containing this fragment must implement its callbacks.
        if (!(activity instanceof Callbacks callbacks)) {
            throw new IllegalStateException("Activity must implement fragment's callbacks.");
        }

        mCallbacks = callbacks;
    }

    @Override
    public void onDetach() {
        super.onDetach();

        // Reset the active callbacks interface to the dummy implementation.
        mCallbacks = sDummyCallbacks;
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (mActivatedPosition != RecyclerView.NO_POSITION) {
            // Serialize and persist the activated item position.
            outState.putInt(STATE_ACTIVATED_POSITION, mActivatedPosition);
        }

        // Save filter status if some exist
        if (mFilters != null && mFilters.getCount() > 0) {
            try {
                outState.putSerializable(STATE_FILTERS, mFilters);
            } catch (Exception ex) {
                Log.w(S.TAG, "Error serializing mFilters: " + ex);
            }
        }

        // Save filter query
        if (!mFilterQuery.isEmpty()) {
            outState.putString(STATE_FILTER_QUERY, mFilterQuery);
        }
    }

    /**
     * Create menu for main activity. The search in the menu is restored (expanded with the previous text) when the
     * menu is created again, e.g. after coming back from the detail of a movie.
     *
     * @param menu     the menu to fill
     * @param inflater inflater of the menu resources
     */
    private void createMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        // Store reference for future use
        mMenu = menu;

        // Inflate menu
        inflater.inflate(R.menu.main_menu, menu);

        // Set correct movie order
        int settingMovieListOrderId =
                SharedObjects.getInstance().preferences.getInt(SettingsConstants.KEY_PREF_MOVIE_LIST_ORDER_ID, 0);
        try {
            menu.findItem(settingMovieListOrderId).setChecked(true);
        } catch (NullPointerException e) {
            if (S.INFO)
                Log.i(S.TAG, "Preferred list order not found.");
        }

        // Set correct icon for layout view
        changeMenuLayoutIcon();

        // Add search widget
        mSearchMenuItem = menu.findItem(R.id.menu_search);
        SearchView searchView = (SearchView) mSearchMenuItem.getActionView();

        // If filter query was set via bundle, apply it
        if (!mFilterQuery.isEmpty() && mMoviesAdapter != null) {
            mSearchMenuItem.expandActionView();
            Objects.requireNonNull(searchView).setQuery(mFilterQuery, false);
            mMoviesAdapter.getFilter().filter(mFilterQuery);
            // Show the restored search without opening the keyboard
            searchView.clearFocus();
        }

        Objects.requireNonNull(searchView).setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // The search view empties its text when the menu is removed, which happens when the list is paused
                // (e.g. a movie is opened). That is not a change made by the user and must not clear the search,
                // otherwise it would be lost when coming back from the detail.
                if (!getViewLifecycleOwner().getLifecycle().getCurrentState().isAtLeast(Lifecycle.State.RESUMED))
                    return true;

                mMoviesAdapter.getFilter().filter(newText);
                mFilterQuery = newText;
                return true;
            }
        });
    }

    /**
     * Catch menu clicked actions
     */
    private boolean handleMenuItem(@NonNull MenuItem item) {
        // Settings and About items are handled in MovieListActivity
        int itemId = item.getItemId();

        if (itemId == R.id.menu_add_filter) {
            addFilter();
            return true;
        }

        if (itemId == R.id.menu_switch_view) {
            if (mViewType == GRID) {
                // Change to list view
                mViewType = LIST;
                prepareMoviesAdapter();
                mRecyclerView.setLayoutManager(mLinearLayoutManager);
            } else {
                // Change to grid view
                mViewType = GRID;
                prepareMoviesAdapter();
                mRecyclerView.setLayoutManager(mGridLayoutManager);
            }
            mRecyclerView.setAdapter(mMoviesAdapter);

            // Set filter query from previous view
            if (!mFilterQuery.isEmpty())
                mMoviesAdapter.getFilter().filter(mFilterQuery);

            // Save preferences
            SharedPreferences.Editor editor = SharedObjects.getInstance().preferences.edit();
            editor.putInt(SettingsConstants.KEY_PREF_MOVIE_LIST_VIEW_ID, mViewType);
            editor.apply();

            // Change menu icon
            changeMenuLayoutIcon();

            return true;
        }

        SortOption sortOption = SORT_OPTIONS.get(itemId);
        if (sortOption != null) {
            setSortOrder(itemId, sortOption.order, sortOption.field);
            return true;
        }

        return false;
    }

    /**
     * Click on filter list header
     */
    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.filter_info_layout || viewId == R.id.showing_info_layout) {
            removeFilters();
        }
    }

    /**
     * Called when the activity is resumed.
     */
    @Override
    public void onResume() {
        super.onResume();

        // Restart if activity is not available
        if (!isAdded())
            SharedObjects.getInstance().restartAppRequested = true;

        // Restart if adapter is not available
        if (mMoviesAdapter == null && mRecyclerView != null)
            SharedObjects.getInstance().restartAppRequested = true;

        // Restart if preferences are not available
        if (SharedObjects.getInstance().preferences == null)
            SharedObjects.getInstance().restartAppRequested = true;

        // Restart
        if (SharedObjects.getInstance().restartAppRequested) {
            if (S.INFO)
                Log.i(S.TAG, "App restarting...");

            SharedObjects.getInstance().restartAppRequested = false;
            SharedObjects.getInstance().moviesListActivityRefreshRequested = false;

            Intent importIntent = new Intent(getActivity(), ImportActivity.class);
            if (getActivity() != null)
                getActivity().finish();
            startActivity(importIntent);

        } else if (SharedObjects.getInstance().moviesListActivityRefreshRequested) {
            // Refresh list
            if (S.INFO)
                Log.i(S.TAG, "List refreshing...");

            SharedObjects.getInstance().moviesListActivityRefreshRequested = false;
            refreshList();
        }
    }

    /**
     * Called when the activity is destroyed.
     */
    @Override
    public void onDestroy() {
        // Don't keep the destroyed fragment and its adapter (with closed cursor) for other screens
        SharedObjects shared = SharedObjects.getInstance();
        if (shared.movieListFragment == this)
            shared.movieListFragment = null;
        if (shared.recyclerMovieAdapter == mMoviesAdapter)
            shared.recyclerMovieAdapter = null;
        // Kept while the screen is only created again (rotation), released when it is closed for good
        if (shared.filters == mFilters && (getActivity() == null || getActivity().isFinishing()))
            shared.filters = null;

        if (mMoviesAdapter != null && mMoviesAdapter.getCursor() != null) {
            mMoviesAdapter.getCursor().close();
        }

        try {
            mRecyclerView.setAdapter(null);
        } catch (Exception e) {
            if (S.ERROR)
                Log.e(S.TAG, "Content view not yet created");
        }

        if (mMoviesDataProvider != null)
            mMoviesDataProvider.closeDatabase();

        super.onDestroy();
    }

    /**
     * Turns on activate-on-click mode. When this mode is on, the item of the movie which is displayed in the detail
     * pane (two-pane layout) is highlighted ('activated' state of the item).
     *
     * @param activateOnItemClick true to highlight the movie displayed in the detail pane
     */
    public void setActivateOnItemClick(boolean activateOnItemClick) {
        mActivateOnItemClick = activateOnItemClick;
        applyActivatedPosition();
    }

    /**
     * Remembers the position of the movie displayed in the detail pane and highlights it in the list when the
     * activate-on-click mode is on.
     *
     * @param position position of the movie in the list or {@link RecyclerView#NO_POSITION} for none
     */
    public void setActivatedPosition(int position) {
        mActivatedPosition = position;
        SharedObjects.getInstance().selectedPosition = position;
        applyActivatedPosition();
    }

    /**
     * Highlights the remembered position in the adapter (or nothing when the activate-on-click mode is off).
     */
    private void applyActivatedPosition() {
        if (mMoviesAdapter != null)
            mMoviesAdapter.setActivatedPosition(mActivateOnItemClick ? mActivatedPosition : RecyclerView.NO_POSITION);
    }

    /**
     * Updates list header about number of movies displayed
     */
    private void updateHeaderInfo() {
        mHeaderListCountView.setText(String.format(getResources().getQuantityString(R.plurals.list_showing,
                mMoviesAdapter.getItemCount()), mMoviesAdapter.getItemCount()));

        mFilterHeaderLabelText.setText(getResources().getQuantityString(R.plurals.filter_label, mFilters.getCount()));
        mFilterHeaderText.setText(mFilters.getFiltersHumanInfo());
    }

    /**
     * Set default order to preferences and sort list
     */
    private void setSortOrder(int menuId, String order, String field) {
        if (mMoviesDataProvider != null && mRecyclerView != null) {
            SharedPreferences.Editor editor = SharedObjects.getInstance().preferences.edit();
            editor.putInt(SettingsConstants.KEY_PREF_MOVIE_LIST_ORDER_ID, menuId);
            editor.putString(SettingsConstants.KEY_PREF_MOVIE_LIST_ORDER, order);
            editor.putString(SettingsConstants.KEY_PREF_MOVIE_LIST_ORDER_FIELD, field);
            editor.apply();
            mMenu.findItem(menuId).setChecked(true);
            refreshList();
        }
    }

    /**
     * Refresh list view. The list starts from the top again and the header (title bar, number of movies and summary
     * of the filters) is shown completely, also when it was scrolled away before, so the result of a change of the
     * filters is always visible together with the filters.
     */
    private void refreshList() {
        if (mMoviesDataProvider != null && mRecyclerView != null) {
            if (SharedObjects.getInstance().preferences == null) {
                SharedObjects.getInstance().preferences = PreferenceManager.getDefaultSharedPreferences
                        (requireActivity().getApplicationContext());
            }

            // Close search field. The query is cleared here and not only by the search view: it ignores the change
            // when the list is not on the screen (e.g. a filter set in the detail)
            if (mSearchMenuItem != null) {
                mFilterQuery = "";
                mSearchMenuItem.collapseActionView();
            }

            // Swap cursor
            mMoviesAdapter.loadConfiguration(requireActivity().getBaseContext());
            Cursor oldCursor = mMoviesAdapter.swapCursor(mMoviesDataProvider.fetchMovies(S.CONTENT_URI));
            if (oldCursor != null)
                oldCursor.close();

            // Scroll to top
            mRecyclerView.scrollToPosition(0);

            // Show the whole header, no animation when the list is not on the screen (e.g. a filter set in the detail)
            AppBarLayout appBarLayout = requireActivity().findViewById(R.id.list_app_bar);
            if (appBarLayout != null)
                appBarLayout.setExpanded(true, isResumed());
        }
    }

    /**
     * Fills the detail pane in the two-pane layout: shows a movie in the detail pager and highlights it in the list,
     * or clears the pane when there are no movies.
     *
     * @param keepSelection true when the screen is created (again): the movie which was displayed (see
     *                      {@link SharedObjects#selectedPosition}) is displayed again, when it still exists;
     *                      false when there are other movies (e.g. a filter was set): the first movie is displayed
     */
    private void resetDetailPager(boolean keepSelection) {
        if (!SharedObjects.getInstance().twoPane) {
            return;
        }

        mDetailCursor = mMoviesAdapter.getCursor();
        int count = mMoviesAdapter.getItemCount();
        if (count == 0) {
            setActivatedPosition(RecyclerView.NO_POSITION);
            mCallbacks.onSelectionCleared();
            return;
        }

        int position = 0;
        if (keepSelection) {
            int selected = SharedObjects.getInstance().selectedPosition;
            if (selected < 0) {
                selected = mActivatedPosition;
            }
            if (selected > 0 && selected < count) {
                position = selected;
                mRecyclerView.scrollToPosition(position);
            }
        }

        mMoviesAdapter.getCursor().moveToPosition(position);
        setActivatedPosition(position);
        mCallbacks.onItemSelected(position > 0 ? String.valueOf(position) : "");
    }

    /**
     * Function to add new filter from wizard - 1st step
     */
    private void addFilter() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle(getString(R.string.filter_add_first_step));
        builder.setItems(mFilters.getAvailableFilters(), (dialog, item) -> {
            // Shortcut for boolean type
            if (Movies.availableFilterFields[item].type() == Movies.FILTER_TYPE_BOOLEAN) {
                addFilterThirdStep(Movies.availableFilterFields[item], Movies.FILTER_OPERATOR_EQUALS);
            } else {
                addFilterSecondStep(Movies.availableFilterFields[item]);
            }
        });
        builder.setNegativeButton(getString(R.string.dialog_negative), (dialog, whichButton) -> {
        });
        AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }

    /**
     * Function to add new filter from wizard - 2nd step
     */
    private void addFilterSecondStep(final FilterField field) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle(mFilters.getFilterFieldHumanName(field.resId()));
        builder.setItems(mFilters.getAvailableOperators(field),
                (dialog, item) -> addFilterThirdStep(field, field.type().operators()[item]));
        builder.setNegativeButton(getString(R.string.dialog_negative), (dialog, whichButton) -> {
        });
        AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }

    /**
     * Function to add new filter from wizard - 3rd step. When the value is typed, the input is focused and the keyboard
     * is shown with the dialog, without tapping into the input. Numbers use the number keyboard.
     *
     * @param field    the field to filter by
     * @param operator the operator chosen in the previous step
     */
    private void addFilterThirdStep(final FilterField field, final FilterOperator operator) {
        // This step is not needed when operator equals "is (not) null"
        if (operator == Movies.FILTER_OPERATOR_IS_NULL || operator == Movies.FILTER_OPERATOR_IS_NULL_NOT) {
            mFilters.addFilter(new Filter(field, operator));
            refreshList();
            return;
        }

        // Date picker is handled different way
        if (field.type() == Movies.FILTER_TYPE_DATE) {
            new DatePickerDialog(requireActivity(), new FilterDatePickerListener(field, operator),
                    mDpYear, mDpMonth, mDpDay).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle(mFilters.getFilterFieldHumanName(field.resId()) + " " + getString(operator.resId()));

        final EditText filterValueView;
        if (field.type() == Movies.FILTER_TYPE_BOOLEAN) {
            filterValueView = null;
            // If filter type boolean show list yes/no
            final String[] booleanValues = new String[]{getString(R.string.details_boolean_true),
                    getString(R.string.details_boolean_false)};
            builder.setItems(booleanValues, (dialog, item) -> {
                mFilters.addFilter(new Filter(field, operator, booleanValues[item],
                        getString(R.string.details_boolean_true)));
                refreshList();
            });
        } else {
            // Prepare view with text input
            View filterView = requireActivity().getLayoutInflater().inflate(R.layout.filter_input, null);
            filterValueView = filterView.findViewById(R.id.filterValue);
            if (field.type() == Movies.FILTER_TYPE_NUMBER) {
                // Digits and both decimal separators (the comma is converted when the filter is added). A custom
                // list of characters has no number keyboard of its own, so the input type is set separately.
                filterValueView.setKeyListener(DigitsKeyListener.getInstance(DecimalInput.ACCEPTED_CHARS));
                filterValueView.setRawInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
            }
            builder.setView(filterView);

            // Prepare positive button
            builder.setPositiveButton(getString(R.string.dialog_positive), (dialog, button) -> {
                String filterValue = filterValueView.getText().toString();
                if (field.type() == Movies.FILTER_TYPE_NUMBER)
                    filterValue = DecimalInput.normalize(filterValue);
                mFilters.addFilter(new Filter(field, operator, filterValue));
                refreshList();
            });
        }

        // Negative button is for both options
        builder.setNegativeButton(getString(R.string.dialog_negative), (dialog, whichButton) -> {
        });

        AlertDialog alertDialog = builder.create();

        if (filterValueView != null) {
            // The keyboard is shown with the dialog and hidden when it is dismissed
            Window window = alertDialog.getWindow();
            if (window != null) {
                window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);

                // The window flag alone is not reliable (e.g. Android 11+, or after another dialog was closed), so
                // the input is focused and the keyboard is requested when the dialog is shown
                alertDialog.setOnShowListener(dialog -> {
                    filterValueView.requestFocus();
                    WindowCompat.getInsetsController(window, filterValueView).show(WindowInsetsCompat.Type.ime());
                });
            }
        }
        alertDialog.show();
    }

    /**
     * Add new filter from external fragments
     */
    public void addExternalFilter(Filter filter) {
        mFilters.addFilter(filter);
        refreshList();
    }

    /**
     * Function to remove one or all filters
     * If there is only one filter - clear it, if there is more, user chooses
     */
    private void removeFilters() {
        if (mFilters.getCount() == 1) {
            // if there is only one filter, remove and refresh
            mFilters.removeAllFilters();
            refreshList();
        } else if (mFilters.getCount() > 1) {
            // if there are more filters, let user decide
            // prepare array of all filters
            ArrayList<String> filtersList = new ArrayList<>();
            filtersList.add(getString(R.string.filter_remove_all));
            filtersList.addAll(mFilters.getFiltersHumanInfoList());

            // build alert dialog
            AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
            builder.setTitle(getString(R.string.filter_remove));
            builder.setItems(filtersList.toArray(new String[0]), (dialog, item) -> {
                if (item == 0) {
                    mFilters.removeAllFilters();
                } else {
                    mFilters.removeFilter(item - 1);
                }
                refreshList();
            });
            builder.setNegativeButton(getString(R.string.dialog_negative), (dialog, whichButton) -> {
            });
            AlertDialog alertDialog = builder.create();
            alertDialog.show();
        }
    }

    /**
     * Create or update movies adapter
     */
    private void prepareMoviesAdapter() {
        MoviesAdapter previousAdapter = mMoviesAdapter;
        CursorAdapterObserver previousObserver = mAdapterObserver;

        mMoviesAdapter = new MoviesAdapter(
                requireActivity().getBaseContext(),
                mMoviesDataProvider.query(S.CONTENT_URI, SharedObjects.getInstance().moviesProjection, null, null,
                        null),
                mViewType,
                (v, position) -> {
                    // Open movie detail when clicked on item
                    if (S.INFO)
                        Log.i(S.TAG, "List clicked position: " + position);

                    setActivatedPosition(position);
                    mCallbacks.onItemSelected(String.valueOf(position));
                }
        );

        // Highlight the movie displayed in the detail pane
        applyActivatedPosition();

        // Set filter query provider
        mMoviesAdapter.setFilterQueryProvider(mMoviesDataProvider);

        // Data change observer
        mAdapterObserver = new CursorAdapterObserver();
        mMoviesAdapter.registerAdapterDataObserver(mAdapterObserver);

        // Store references
        SharedObjects.getInstance().recyclerMovieAdapter = mMoviesAdapter;

        // The previous adapter (view type changed) is not used anymore, don't leave its cursor open. The caller sets
        // the new adapter to the RecyclerView right away, before the previous one could bind a closed cursor.
        if (previousAdapter != null) {
            if (previousObserver != null)
                previousAdapter.unregisterAdapterDataObserver(previousObserver);
            if (previousAdapter.getCursor() != null)
                previousAdapter.getCursor().close();
        }
    }

    /**
     * Change icon in menu according to used layout
     */
    public void changeMenuLayoutIcon() {
        if (mMenu != null) {
            MenuItem item = mMenu.findItem(R.id.menu_switch_view);
            if (item != null) {
                if (mViewType == LIST) {
                    item.setIcon(R.drawable.ic_grid_on_white_48dp);
                } else {
                    item.setIcon(R.drawable.ic_list_white_48dp);
                }
            }
        }
    }

}
