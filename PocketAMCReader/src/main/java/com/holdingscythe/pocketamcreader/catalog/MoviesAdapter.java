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

package com.holdingscythe.pocketamcreader.catalog;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.holdingscythe.pocketamcreader.R;
import com.holdingscythe.pocketamcreader.S;
import com.holdingscythe.pocketamcreader.settings.SettingsConstants;
import com.holdingscythe.pocketamcreader.utils.SharedObjects;
import com.holdingscythe.pocketamcreader.utils.Utils;
import com.simplecityapps.recyclerview_fastscroll.views.FastScrollRecyclerView;

import java.io.File;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Objects;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

/**
 * Adapter for movies stored in database
 */
public class MoviesAdapter extends CursorRecyclerAdapter<MoviesAdapter.MovieHolder> implements FastScrollRecyclerView
        .SectionedAdapter {
    private final Context mContext;
    private boolean mShowThumbs;
    private boolean mShowTitle;
    private String mPicturesFolder;
    private String mSortedField;
    private String[] mListFieldsLine1;
    private String[] mListFieldsLine2;
    private String[] mListFieldsLine3;
    private boolean mSettingListForceSortField;
    private String mSettingMoviesListSeparator;
    private String mSettingMovieListOrderField;
    private RequestOptions mImageOptions;
    private Calendar mCalendar;
    private boolean mColorTagTitle;

    // Position of the movie which is displayed in the detail pane (two-pane layout), NO_POSITION when there is none
    private int mActivatedPosition = RecyclerView.NO_POSITION;
    private static final Object PAYLOAD_ACTIVATED = new Object();

    // Recycler views
    private final int GRID = 0;
    private final int LIST = 1;
    private final int mViewType;
    private final MoviesAdapterClickListener mListener;

    /**
     * Recycler view holder of a movie in the list or in the grid. The class is public, because it is the type of the
     * public methods of the adapter. Its fields are used only in this package.
     */
    public class MovieHolder extends RecyclerView.ViewHolder {
        final TextView FormattedTitle_text;
        final TextView movieShortDescription_text;
        final TextView movieShortDescription2_text;
        final TextView movieColorTag;
        final ImageView moviePictureView;

        /**
         * @param itemView itemView
         * @param viewType viewType
         */
        MovieHolder(View itemView, int viewType) {
            super(itemView);

            if (viewType == GRID) {
                FormattedTitle_text = itemView.findViewById(R.id.movieTitleGrid);
                movieShortDescription_text = null;
                movieShortDescription2_text = null;
                movieColorTag = itemView.findViewById(R.id.ListColorTagGrid);
                moviePictureView = itemView.findViewById(R.id.imageCoverGrid);
            } else {
                FormattedTitle_text = itemView.findViewById(R.id.movieTitle);
                movieShortDescription_text = itemView.findViewById(R.id.movieShortDescription);
                movieShortDescription2_text = itemView.findViewById(R.id.movieShortDescription2);
                movieColorTag = itemView.findViewById(R.id.ListColorTag);
                moviePictureView = itemView.findViewById(R.id.imageCover);
                if (!mShowThumbs) {
                    moviePictureView.setVisibility(View.GONE);
                }
            }
        }
    }

    /**
     * @param context  context
     * @param cursor   cursor
     * @param viewType viewType
     */
    public MoviesAdapter(Context context, Cursor cursor, int viewType, MoviesAdapterClickListener listener) {
        super(cursor);
        mContext = context;
        mViewType = viewType;
        mListener = listener;
        loadConfiguration(context);
    }

    // Inflating views if the existing layout items are not being recycled
    @NonNull
    @Override
    public MovieHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        final LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View itemView;
        if (viewType == GRID) {
            // Inflate the grid cell as a view item
            itemView = inflater.inflate(R.layout.grid_movie_item, parent, false);
        } else {
            // Inflate the list row as a view item
            itemView = inflater.inflate(R.layout.list_movie_item, parent, false);
        }

        final MovieHolder mMovieHolder = new MovieHolder(itemView, viewType);

        itemView.setOnClickListener(v -> {
            // The item can be without position while the list is changing
            int position = mMovieHolder.getBindingAdapterPosition();
            if (position != RecyclerView.NO_POSITION)
                mListener.onItemClick(v, position);
        });
        return mMovieHolder;
    }

    /**
     * Marks the movie which is displayed in the detail pane. The item gets the activated state (it is highlighted by
     * the foreground of the item), only the state of the two items is updated, they are not bound again.
     *
     * @param position position of the movie in the list or {@link RecyclerView#NO_POSITION} for none
     */
    public void setActivatedPosition(int position) {
        if (position == mActivatedPosition)
            return;

        int previous = mActivatedPosition;
        mActivatedPosition = position;

        int count = getItemCount();
        if (previous >= 0 && previous < count)
            notifyItemChanged(previous, PAYLOAD_ACTIVATED);
        if (position >= 0 && position < count)
            notifyItemChanged(position, PAYLOAD_ACTIVATED);
    }

    /**
     * Updates only the activated state of the item when it is the only change, otherwise binds the item.
     *
     * @param holder   view holder of the item
     * @param position position of the item
     * @param payloads changes of the item
     */
    @Override
    public void onBindViewHolder(@NonNull MovieHolder holder, int position, @NonNull List<Object> payloads) {
        if (payloads.contains(PAYLOAD_ACTIVATED)) {
            holder.itemView.setActivated(position == mActivatedPosition);
        } else {
            super.onBindViewHolder(holder, position, payloads);
        }
    }

    // Using the variable "mViewType" to check which layout is to be displayed
    @Override
    public int getItemViewType(int position) {
        if (mViewType == GRID) {
            return GRID;
        } else {
            return LIST;
        }
    }

    @Override
    public void onBindViewHolderCursor(@NonNull MovieHolder holder, Cursor cursor) {
        holder.itemView.setActivated(cursor.getPosition() == mActivatedPosition);

        boolean sortedFieldDisplayed = false;

        ArrayList<String> line1 = new ArrayList<>();
        ArrayList<String> line2 = new ArrayList<>();
        ArrayList<String> line3 = new ArrayList<>();

        if (!mListFieldsLine1[0].isEmpty()) {
            for (String field : mListFieldsLine1) {
                line1.add(getDBValue(field, cursor));
                if (field.equals(mSortedField))
                    sortedFieldDisplayed = true;
            }
        }

        if (holder.movieShortDescription_text != null) {
            if (!mListFieldsLine2[0].isEmpty()) {
                for (String field : mListFieldsLine2) {
                    line2.add(getDBValue(field, cursor));
                    if (field.equals(mSortedField))
                        sortedFieldDisplayed = true;
                }
            }
        }

        if (holder.movieShortDescription2_text != null) {
            if (!mListFieldsLine3[0].isEmpty()) {
                for (String field : mListFieldsLine3) {
                    line3.add(getDBValue(field, cursor));
                    if (field.equals(mSortedField))
                        sortedFieldDisplayed = true;
                }
            }
        }

        if (holder.FormattedTitle_text != null && !line1.isEmpty()) {
            holder.FormattedTitle_text.setText(Utils.arrayToString(line1.toArray(new String[0]),
                    mSettingMoviesListSeparator));
        }

        if (holder.movieShortDescription_text != null && !line2.isEmpty()) {
            holder.movieShortDescription_text.setText(Utils.arrayToString(line2.toArray(new String[0]),
                    mSettingMoviesListSeparator));
        }

        if (holder.movieShortDescription2_text != null) {
            if (mSettingListForceSortField && !sortedFieldDisplayed) {
                holder.movieShortDescription2_text.setText(getDBValue(mSortedField, cursor));
            } else if (!line3.isEmpty()) {
                holder.movieShortDescription2_text.setText(Utils.arrayToString(line3.toArray(new String[0]),
                        mSettingMoviesListSeparator));
            }
        }

        // Display thumbnail
        if (mShowThumbs) {
            // Keep null if picture is not present
            File pictureFile = null;
            String movieCatalogPicture = cursor.getString(cursor.getColumnIndexOrThrow(Movies.PICTURE));

            if (movieCatalogPicture != null && !movieCatalogPicture.isEmpty()) {
                File file = new File(mPicturesFolder + movieCatalogPicture);

                if (file.isFile()) {
                    pictureFile = file;

                    if (S.VERBOSE)
                        Log.v(S.TAG, "Requesting picture: " + file);
                } else if (S.VERBOSE) {
                    Log.v(S.TAG, "Missing picture: " + file);
                }
            }

            // Display image (starting a new request for the view cancels the previous one of a recycled view)
            if (pictureFile != null) {
                Glide.with(holder.moviePictureView)
                        .load(pictureFile)
                        .apply(mImageOptions)
                        .into(holder.moviePictureView);
            } else {
                Glide.with(holder.moviePictureView).clear(holder.moviePictureView);
                holder.moviePictureView.setImageResource(R.drawable.movie_thumb_stub);
            }

            // Hide view if preference is to hide title
            // But if image is not available, always show title
            if (!mShowTitle) {
                if (pictureFile == null) {
                    if (holder.FormattedTitle_text.getVisibility() == View.GONE)
                        holder.FormattedTitle_text.setVisibility(View.VISIBLE);
                } else {
                    if (holder.FormattedTitle_text.getVisibility() == View.VISIBLE)
                        holder.FormattedTitle_text.setVisibility(View.GONE);
                }
            }
        }

        //<editor-fold desc="Repaint color indicator to match Color tag">
        String colorTag = getDBValue(Movies.COLOR_TAG, cursor);
        int color = Utils.getColorFromColorTag(colorTag);
        boolean isCustomColorTagSet = Utils.isCustomColorTagSet(colorTag);

        if (S.VERBOSE)
            Log.v(S.TAG, "Setting color to: " + colorTag);

        // Set color according to color tag
        if (mColorTagTitle) {
            // Use colored title, but if title is hidden, show line
            if (!mShowTitle && isCustomColorTagSet) {
                holder.movieColorTag.setBackgroundResource(color);
                holder.movieColorTag.setVisibility(View.VISIBLE);
            } else {
                if (holder.movieColorTag.getVisibility() == View.VISIBLE)
                    holder.movieColorTag.setVisibility(View.GONE);

                if (holder.FormattedTitle_text.getVisibility() == View.VISIBLE)
                    holder.FormattedTitle_text.setTextColor(ContextCompat.getColor(mContext, color));
            }
        } else {
            // Use colored line
            if (isCustomColorTagSet) {
                holder.movieColorTag.setBackgroundResource(color);
                holder.movieColorTag.setVisibility(View.VISIBLE);
            } else {
                if (holder.movieColorTag.getVisibility() == View.VISIBLE)
                    holder.movieColorTag.setVisibility(View.GONE);
            }
        }
        //</editor-fold>
    }

    /**
     * Returns the text of the bubble of the fast scroller for the current sort field: the first letter of titles,
     * or the year of dates. The cursor is not always at {@code position}, this is intentional for performance.
     *
     * @param position position of the item in the list
     * @return section name, never {@code null}
     */
    @NonNull
    @Override
    public String getSectionName(int position) {
        String value;

        try {
            // Using cursor which is not always at "position"
            // This is intentional for performance reasons
            value = getDBValue(mSettingMovieListOrderField, getCursor());
        } catch (Exception e) {
            value = null;
        }

        if (value == null) {
            value = "";
        } else {
            switch (mSettingMovieListOrderField) {
                case Movies.FORMATTED_TITLE, Movies.BORROWER, Movies.ORIGINAL_TITLE, Movies.TRANSLATED_TITLE ->
                        value = value.isEmpty() ? "" : value.substring(0, 1).toUpperCase(Locale.getDefault());
                case Movies.DATE, Movies.DATE_WATCHED -> {
                    try {
                        Date date = SharedObjects.getInstance().dateAddedFormat.parse(value);
                        if (date != null) {
                            mCalendar.setTime(date);
                            value = String.valueOf(mCalendar.get(Calendar.YEAR));
                        } else {
                            value = "";
                        }
                    } catch (Exception e) {
                        // don't do anything, keep date as is
                    }
                }
            }
        }

        return value;
    }

    /**
     * Load configuration for current instance
     *
     * @param c context
     */
    public void loadConfiguration(Context c) {
        // Get preferences
        SharedPreferences preferences = SharedObjects.getInstance().preferences;

        // Always set to true if grid view is used
        mShowThumbs = preferences.getBoolean(SettingsConstants.KEY_PREF_SHOW_THUMBS, true);
        if (mViewType == GRID) mShowThumbs = true;

        // Always set to true if list view is used
        mShowTitle = preferences.getBoolean(SettingsConstants.KEY_PREF_SHOW_GRID_TITLE, true);
        if (mViewType == LIST) mShowTitle = true;

        mPicturesFolder = preferences.getString(SettingsConstants.KEY_PREF_PICTURES_FOLDER, "/");
        String sortOrder = preferences.getString(SettingsConstants.KEY_PREF_MOVIE_LIST_ORDER,
                Movies.DEFAULT_SORT_ORDER);
        mSortedField = Movies.SettingsSortFieldsMap.get(sortOrder);
        mListFieldsLine1 = Objects.requireNonNull(preferences.getString(SettingsConstants.KEY_PREF_MOVIES_LIST_LINE1,
                Movies.defaultListFieldsLine1)).split(",");
        mListFieldsLine2 = Objects.requireNonNull(preferences.getString(SettingsConstants.KEY_PREF_MOVIES_LIST_LINE2,
                Movies.defaultListFieldsLine2)).split(",");
        mListFieldsLine3 = Objects.requireNonNull(preferences.getString(SettingsConstants.KEY_PREF_MOVIES_LIST_LINE3,
                Movies.defaultListFieldsLine3)).split(",");
        mSettingListForceSortField = preferences.getBoolean(SettingsConstants.KEY_PREF_FORCE_SORT_FIELD, true);
        mSettingMoviesListSeparator = preferences.getString(SettingsConstants.KEY_PREF_LIST_SEPARATOR,
                c.getString(R.string.items_separator_default));
        mSettingMovieListOrderField = preferences.getString(SettingsConstants.KEY_PREF_MOVIE_LIST_ORDER_FIELD,
                Movies.DEFAULT_SORT_FIELD);
        mColorTagTitle = preferences.getBoolean(SettingsConstants.KEY_PREF_COLOR_TAG_TITLE, false);

        // Prepare image options if thumbs are displayed
        if (mShowThumbs && mImageOptions == null) {
            mImageOptions = new RequestOptions()
                    .placeholder(R.drawable.movie_thumb_stub)
                    .error(R.drawable.movie_thumb_stub);
        }

        // Prepare date conversion for section name
        mCalendar = new GregorianCalendar();
    }

    /**
     * Get field value from cursor
     *
     * @param fld field
     * @param c   cursor
     * @return value
     */
    private String getDBValue(String fld, Cursor c) {
        String value = c.getString(c.getColumnIndexOrThrow(fld));

        switch (fld) {
            case Movies.NUMBER -> {
                if (value != null)
                    value = mContext.getString(R.string.number_prefix) + value;
            }
            case Movies.LENGTH -> {
                if (value != null && !value.isEmpty())
                    value += " " + mContext.getString(R.string.display_minutes_suffix);
            }
            case Movies.RATING, Movies.USER_RATING -> {
                if (value != null && !value.isEmpty())
                    value += mContext.getString(R.string.rating_suffix_list);
            }
            case Movies.CHECKED -> {
                if (S.CATALOG_TRUE.equals(value))
                    value = mContext.getString(R.string.list_seen_true);
                else
                    value = mContext.getString(R.string.list_seen_false);
            }
            case Movies.DATE, Movies.DATE_WATCHED -> {
                if (value != null) {
                    try {
                        Date date = SharedObjects.getInstance().dateAddedFormat.parse(value);
                        if (date != null) {
                            value = SharedObjects.getInstance().getDateFormat().format(date);
                        } else {
                            value = "";
                        }
                    } catch (Exception e) {
                        // don't do anything, keep date as is
                    }
                }
            }
        }

        return value;
    }
}
