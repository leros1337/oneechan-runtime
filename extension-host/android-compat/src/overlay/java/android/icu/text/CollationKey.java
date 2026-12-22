/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * android.icu is ICU4J under another name: this class hands the calls to the com.ibm.icu class it
 * stands for. Members that take or return other android.icu types (ULocale, UnicodeSet, VersionInfo,
 * bounds and merging) are left out.
 */

package android.icu.text;

public final class CollationKey implements Comparable<CollationKey> {
    private final String source;
    private final com.ibm.icu.text.CollationKey icu;

    public CollationKey(String source, byte[] key) {
        this.source = source;
        this.icu = new com.ibm.icu.text.CollationKey(source, key);
    }

    public String getSourceString() {
        return source;
    }

    public byte[] toByteArray() {
        return icu.toByteArray();
    }

    @Override
    public int compareTo(CollationKey target) {
        return icu.compareTo(target.icu);
    }

    public boolean equals(CollationKey target) {
        return target != null && icu.equals(target.icu);
    }

    @Override
    public boolean equals(Object target) {
        return target instanceof CollationKey && equals((CollationKey) target);
    }

    @Override
    public int hashCode() {
        return icu.hashCode();
    }
}
