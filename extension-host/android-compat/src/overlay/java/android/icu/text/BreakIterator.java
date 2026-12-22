/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * android.icu is ICU4J under another name: this class hands the calls to the com.ibm.icu class it
 * stands for. Members that take or return other android.icu types (ULocale, UnicodeSet, VersionInfo,
 * rule sets) are left out.
 */

package android.icu.text;

import java.text.CharacterIterator;
import java.text.StringCharacterIterator;
import java.util.Locale;

public abstract class BreakIterator implements Cloneable {
    public static final int DONE = -1;
    public static final int WORD_NONE = 0;
    public static final int WORD_NONE_LIMIT = 100;
    public static final int WORD_NUMBER = 100;
    public static final int WORD_NUMBER_LIMIT = 200;
    public static final int WORD_LETTER = 200;
    public static final int WORD_LETTER_LIMIT = 300;
    public static final int WORD_KANA = 300;
    public static final int WORD_KANA_LIMIT = 400;
    public static final int WORD_IDEO = 400;
    public static final int WORD_IDEO_LIMIT = 500;
    public static final int KIND_CHARACTER = 0;
    public static final int KIND_WORD = 1;
    public static final int KIND_LINE = 2;
    public static final int KIND_SENTENCE = 3;
    public static final int KIND_TITLE = 4;

    protected BreakIterator() {}

    public static BreakIterator getCharacterInstance() {
        return new Icu(com.ibm.icu.text.BreakIterator.getCharacterInstance());
    }

    public static BreakIterator getCharacterInstance(Locale locale) {
        return new Icu(com.ibm.icu.text.BreakIterator.getCharacterInstance(locale));
    }

    public static BreakIterator getWordInstance() {
        return new Icu(com.ibm.icu.text.BreakIterator.getWordInstance());
    }

    public static BreakIterator getWordInstance(Locale locale) {
        return new Icu(com.ibm.icu.text.BreakIterator.getWordInstance(locale));
    }

    public static BreakIterator getLineInstance() {
        return new Icu(com.ibm.icu.text.BreakIterator.getLineInstance());
    }

    public static BreakIterator getLineInstance(Locale locale) {
        return new Icu(com.ibm.icu.text.BreakIterator.getLineInstance(locale));
    }

    public static BreakIterator getSentenceInstance() {
        return new Icu(com.ibm.icu.text.BreakIterator.getSentenceInstance());
    }

    public static BreakIterator getSentenceInstance(Locale locale) {
        return new Icu(com.ibm.icu.text.BreakIterator.getSentenceInstance(locale));
    }

    public static BreakIterator getTitleInstance() {
        return new Icu(com.ibm.icu.text.BreakIterator.getTitleInstance());
    }

    public static BreakIterator getTitleInstance(Locale locale) {
        return new Icu(com.ibm.icu.text.BreakIterator.getTitleInstance(locale));
    }

    public static Locale[] getAvailableLocales() {
        return com.ibm.icu.text.BreakIterator.getAvailableLocales();
    }

    public abstract int first();

    public abstract int last();

    public abstract int next(int n);

    public abstract int next();

    public abstract int previous();

    public abstract int following(int offset);

    public abstract int current();

    public abstract CharacterIterator getText();

    public abstract void setText(CharacterIterator newText);

    public void setText(String newText) {
        setText(new StringCharacterIterator(newText));
    }

    public void setText(CharSequence newText) {
        setText(newText.toString());
    }

    public int preceding(int offset) {
        int position = following(offset);
        while (position >= offset && position != DONE) position = previous();
        return position;
    }

    public boolean isBoundary(int offset) {
        return offset == 0 || following(offset - 1) == offset;
    }

    public int getRuleStatus() {
        return 0;
    }

    public int getRuleStatusVec(int[] fillInArray) {
        if (fillInArray != null && fillInArray.length > 0) fillInArray[0] = 0;
        return 1;
    }

    @Override
    public Object clone() {
        try {
            return super.clone();
        } catch (CloneNotSupportedException e) {
            throw new IllegalStateException(e);
        }
    }

    private static final class Icu extends BreakIterator {
        private final com.ibm.icu.text.BreakIterator icu;

        Icu(com.ibm.icu.text.BreakIterator icu) {
            this.icu = icu;
        }

        @Override
        public int first() {
            return icu.first();
        }

        @Override
        public int last() {
            return icu.last();
        }

        @Override
        public int next(int n) {
            return icu.next(n);
        }

        @Override
        public int next() {
            return icu.next();
        }

        @Override
        public int previous() {
            return icu.previous();
        }

        @Override
        public int following(int offset) {
            return icu.following(offset);
        }

        @Override
        public int current() {
            return icu.current();
        }

        @Override
        public java.text.CharacterIterator getText() {
            return icu.getText();
        }

        @Override
        public void setText(CharacterIterator newText) {
            icu.setText(newText);
        }

        @Override
        public int preceding(int offset) {
            return icu.preceding(offset);
        }

        @Override
        public boolean isBoundary(int offset) {
            return icu.isBoundary(offset);
        }

        @Override
        public int getRuleStatus() {
            return icu.getRuleStatus();
        }

        @Override
        public int getRuleStatusVec(int[] fillInArray) {
            return icu.getRuleStatusVec(fillInArray);
        }

        @Override
        public Object clone() {
            return new Icu((com.ibm.icu.text.BreakIterator) icu.clone());
        }
    }
}
