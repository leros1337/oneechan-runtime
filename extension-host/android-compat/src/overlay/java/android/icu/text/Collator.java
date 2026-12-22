/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * android.icu is ICU4J under another name: this class hands the calls to the com.ibm.icu class it
 * stands for. Members that take or return other android.icu types (ULocale, UnicodeSet, VersionInfo,
 * the element iterators) are left out.
 */

package android.icu.text;

import android.icu.util.Freezable;
import java.util.Comparator;
import java.util.Locale;

public abstract class Collator implements Comparator<Object>, Freezable<Collator>, Cloneable {
    public static final int PRIMARY = 0;
    public static final int SECONDARY = 1;
    public static final int TERTIARY = 2;
    public static final int QUATERNARY = 3;
    public static final int IDENTICAL = 15;
    public static final int FULL_DECOMPOSITION = 15;
    public static final int NO_DECOMPOSITION = 16;
    public static final int CANONICAL_DECOMPOSITION = 17;

    protected Collator() {}

    /** ICU's collators are all rule based, so every instance can be cast to {@link RuleBasedCollator} as on Android. */
    public static final Collator getInstance() {
        return new RuleBasedCollator((com.ibm.icu.text.RuleBasedCollator) com.ibm.icu.text.Collator.getInstance());
    }

    public static final Collator getInstance(Locale locale) {
        return new RuleBasedCollator((com.ibm.icu.text.RuleBasedCollator) com.ibm.icu.text.Collator.getInstance(locale));
    }

    public static Locale[] getAvailableLocales() {
        return com.ibm.icu.text.Collator.getAvailableLocales();
    }

    public static String getDisplayName(Locale locale) {
        return com.ibm.icu.text.Collator.getDisplayName(locale);
    }

    public static String getDisplayName(Locale locale, Locale displayLocale) {
        return com.ibm.icu.text.Collator.getDisplayName(locale, displayLocale);
    }

    public abstract int compare(String source, String target);

    @Override
    public int compare(Object source, Object target) {
        return compare(source.toString(), target.toString());
    }

    public boolean equals(String source, String target) {
        return compare(source, target) == 0;
    }

    public abstract CollationKey getCollationKey(String source);

    public int getStrength() {
        return TERTIARY;
    }

    public void setStrength(int strength) {
        throw new UnsupportedOperationException();
    }

    public int getDecomposition() {
        return NO_DECOMPOSITION;
    }

    public void setDecomposition(int decomposition) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isFrozen() {
        return false;
    }

    @Override
    public Collator freeze() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Collator cloneAsThawed() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}
