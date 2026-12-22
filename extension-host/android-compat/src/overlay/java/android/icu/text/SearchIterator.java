/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * android.icu is ICU4J under another name: this class hands the calls to the com.ibm.icu class it
 * stands for. Members that take or return other android.icu types (ULocale, UnicodeSet, VersionInfo,
 * element comparison types) are left out.
 * Android's subclassing hooks (handleNext, handlePrevious) are left out too: StringSearch is the only subclass.
 */

package android.icu.text;

import java.text.CharacterIterator;

public abstract class SearchIterator {
    public static final int DONE = -1;

    private final com.ibm.icu.text.SearchIterator icu;
    protected BreakIterator breakIterator;

    SearchIterator(com.ibm.icu.text.SearchIterator icu) {
        this.icu = icu;
    }

    public int getMatchStart() {
        return icu.getMatchStart();
    }

    public int getMatchLength() {
        return icu.getMatchLength();
    }

    public String getMatchedText() {
        return icu.getMatchedText();
    }

    public CharacterIterator getTarget() {
        return icu.getTarget();
    }

    public void setTarget(CharacterIterator text) {
        icu.setTarget(text);
    }

    public void setIndex(int position) {
        icu.setIndex(position);
    }

    public boolean isOverlapping() {
        return icu.isOverlapping();
    }

    public void setOverlapping(boolean allowOverlap) {
        icu.setOverlapping(allowOverlap);
    }

    public void reset() {
        icu.reset();
    }

    public int next() {
        return icu.next();
    }

    public int previous() {
        return icu.previous();
    }

    public final int first() {
        return icu.first();
    }

    public final int last() {
        return icu.last();
    }

    public final int following(int position) {
        return icu.following(position);
    }

    public final int preceding(int position) {
        return icu.preceding(position);
    }

    public abstract int getIndex();
}
