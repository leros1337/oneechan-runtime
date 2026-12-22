/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * android.icu is ICU4J under another name: this class hands the calls to the com.ibm.icu class it
 * stands for. Members that take or return other android.icu types (ULocale, UnicodeSet, VersionInfo,
 * break iterators) are left out.
 */

package android.icu.text;

import java.text.CharacterIterator;
import java.util.Locale;

public final class StringSearch extends SearchIterator {
    private final com.ibm.icu.text.StringSearch icu;
    private RuleBasedCollator collator;

    public StringSearch(String pattern, CharacterIterator target, RuleBasedCollator collator) {
        this(new com.ibm.icu.text.StringSearch(pattern, target, collator.icu), collator);
    }

    public StringSearch(String pattern, CharacterIterator target, Locale locale) {
        this(pattern, target, (RuleBasedCollator) Collator.getInstance(locale));
    }

    public StringSearch(String pattern, String target) {
        this(pattern, new java.text.StringCharacterIterator(target), (RuleBasedCollator) Collator.getInstance());
    }

    private StringSearch(com.ibm.icu.text.StringSearch icu, RuleBasedCollator collator) {
        super(icu);
        this.icu = icu;
        this.collator = collator;
    }

    public RuleBasedCollator getCollator() {
        return collator;
    }

    public void setCollator(RuleBasedCollator collator) {
        icu.setCollator(collator.icu);
        this.collator = collator;
    }

    public String getPattern() {
        return icu.getPattern();
    }

    public void setPattern(String pattern) {
        icu.setPattern(pattern);
    }

    public boolean isCanonical() {
        return icu.isCanonical();
    }

    public void setCanonical(boolean allowCanonical) {
        icu.setCanonical(allowCanonical);
    }

    @Override
    public int getIndex() {
        return icu.getIndex();
    }
}
