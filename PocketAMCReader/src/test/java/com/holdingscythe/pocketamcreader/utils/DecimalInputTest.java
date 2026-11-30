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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class DecimalInputTest {

    @Test
    public void commaBecomesPoint() {
        assertEquals("7.5", DecimalInput.normalize("7,5"));
    }

    @Test
    public void pointAndIntegerStayAsTyped() {
        assertEquals("7.5", DecimalInput.normalize("7.5"));
        assertEquals("120", DecimalInput.normalize("120"));
    }

    @Test
    public void surroundingSpacesAreRemoved() {
        assertEquals("0.25", DecimalInput.normalize(" 0,25 "));
    }

    @Test
    public void emptyStaysEmpty() {
        assertEquals("", DecimalInput.normalize(""));
    }

    @Test
    public void bothSeparatorsAreAccepted() {
        assertTrue(DecimalInput.ACCEPTED_CHARS.contains(".") && DecimalInput.ACCEPTED_CHARS.contains(","));
    }
}
