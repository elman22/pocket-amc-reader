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

import androidx.annotation.NonNull;

/**
 * Typing of decimal numbers (e.g. in the value of a filter). The catalog stores numbers with a decimal point, but the
 * keyboard of many languages offers a decimal comma, so both are accepted and converted.
 */
public final class DecimalInput {

    /**
     * Characters accepted when a number is typed: digits and both decimal separators.
     */
    public static final String ACCEPTED_CHARS = "0123456789.,";

    private DecimalInput() {
    }

    /**
     * Converts typed text to the format of the catalog: surrounding spaces are removed and the decimal comma is
     * replaced by a decimal point.
     *
     * @param text the typed number, e.g. {@code "7,5"}
     * @return the number with a decimal point, e.g. {@code "7.5"}
     */
    @NonNull
    public static String normalize(@NonNull String text) {
        return text.trim().replace(',', '.');
    }
}
