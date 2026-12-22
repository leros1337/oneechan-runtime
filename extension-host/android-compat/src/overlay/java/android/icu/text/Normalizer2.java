/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * android.icu is ICU4J under another name: this class hands the calls to the com.ibm.icu class it
 * stands for. Members that take or return other android.icu types (ULocale, UnicodeSet, VersionInfo,
 * quick-check results) are left out.
 */

package android.icu.text;

public abstract class Normalizer2 {
    Normalizer2() {}

    public static Normalizer2 getNFCInstance() {
        return new Icu(com.ibm.icu.text.Normalizer2.getNFCInstance());
    }

    public static Normalizer2 getNFDInstance() {
        return new Icu(com.ibm.icu.text.Normalizer2.getNFDInstance());
    }

    public static Normalizer2 getNFKCInstance() {
        return new Icu(com.ibm.icu.text.Normalizer2.getNFKCInstance());
    }

    public static Normalizer2 getNFKDInstance() {
        return new Icu(com.ibm.icu.text.Normalizer2.getNFKDInstance());
    }

    public static Normalizer2 getNFKCCasefoldInstance() {
        return new Icu(com.ibm.icu.text.Normalizer2.getNFKCCasefoldInstance());
    }

    public String normalize(CharSequence src) {
        return normalize(src, new StringBuilder()).toString();
    }

    public abstract StringBuilder normalize(CharSequence src, StringBuilder dest);

    public abstract Appendable normalize(CharSequence src, Appendable dest);

    public abstract StringBuilder normalizeSecondAndAppend(StringBuilder first, CharSequence second);

    public abstract StringBuilder append(StringBuilder first, CharSequence second);

    public abstract String getDecomposition(int c);

    public abstract boolean isNormalized(CharSequence s);

    public abstract int spanQuickCheckYes(CharSequence s);

    public abstract boolean hasBoundaryBefore(int c);

    public abstract boolean hasBoundaryAfter(int c);

    public abstract boolean isInert(int c);

    public String getRawDecomposition(int c) {
        return null;
    }

    public int composePair(int a, int b) {
        return -1;
    }

    public int getCombiningClass(int c) {
        return 0;
    }

    private static final class Icu extends Normalizer2 {
        private final com.ibm.icu.text.Normalizer2 icu;

        Icu(com.ibm.icu.text.Normalizer2 icu) {
            this.icu = icu;
        }

        @Override
        public String normalize(CharSequence src) {
            return icu.normalize(src);
        }

        @Override
        public StringBuilder normalize(CharSequence src, StringBuilder dest) {
            return icu.normalize(src, dest);
        }

        @Override
        public Appendable normalize(CharSequence src, Appendable dest) {
            return icu.normalize(src, dest);
        }

        @Override
        public StringBuilder normalizeSecondAndAppend(StringBuilder first, CharSequence second) {
            return icu.normalizeSecondAndAppend(first, second);
        }

        @Override
        public StringBuilder append(StringBuilder first, CharSequence second) {
            return icu.append(first, second);
        }

        @Override
        public String getDecomposition(int c) {
            return icu.getDecomposition(c);
        }

        @Override
        public boolean isNormalized(CharSequence s) {
            return icu.isNormalized(s);
        }

        @Override
        public int spanQuickCheckYes(CharSequence s) {
            return icu.spanQuickCheckYes(s);
        }

        @Override
        public boolean hasBoundaryBefore(int c) {
            return icu.hasBoundaryBefore(c);
        }

        @Override
        public boolean hasBoundaryAfter(int c) {
            return icu.hasBoundaryAfter(c);
        }

        @Override
        public boolean isInert(int c) {
            return icu.isInert(c);
        }

        @Override
        public String getRawDecomposition(int c) {
            return icu.getRawDecomposition(c);
        }

        @Override
        public int composePair(int a, int b) {
            return icu.composePair(a, b);
        }

        @Override
        public int getCombiningClass(int c) {
            return icu.getCombiningClass(c);
        }
    }
}
