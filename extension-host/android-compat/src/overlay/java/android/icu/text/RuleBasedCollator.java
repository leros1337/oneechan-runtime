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

public final class RuleBasedCollator extends Collator {
    final com.ibm.icu.text.RuleBasedCollator icu;

    public RuleBasedCollator(String rules) throws Exception {
        this(new com.ibm.icu.text.RuleBasedCollator(rules));
    }

    RuleBasedCollator(com.ibm.icu.text.RuleBasedCollator icu) {
        this.icu = icu;
    }

    @Override
    public int compare(String source, String target) {
        return icu.compare(source, target);
    }

    @Override
    public CollationKey getCollationKey(String source) {
        return source == null ? null : new CollationKey(source, icu.getCollationKey(source).toByteArray());
    }

    @Override
    public int getStrength() {
        return icu.getStrength();
    }

    @Override
    public void setStrength(int strength) {
        icu.setStrength(strength);
    }

    @Override
    public int getDecomposition() {
        return icu.getDecomposition();
    }

    @Override
    public void setDecomposition(int decomposition) {
        icu.setDecomposition(decomposition);
    }

    @Override
    public boolean isFrozen() {
        return icu.isFrozen();
    }

    @Override
    public Collator freeze() {
        icu.freeze();
        return this;
    }

    @Override
    public RuleBasedCollator cloneAsThawed() {
        return new RuleBasedCollator(icu.cloneAsThawed());
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        return new RuleBasedCollator((com.ibm.icu.text.RuleBasedCollator) icu.clone());
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof RuleBasedCollator && icu.equals(((RuleBasedCollator) other).icu);
    }

    @Override
    public int hashCode() {
        return icu.hashCode();
    }

    public boolean isCaseLevel() {
        return icu.isCaseLevel();
    }

    public void setCaseLevel(boolean on) {
        icu.setCaseLevel(on);
    }

    public void setCaseLevelDefault() {
        icu.setCaseLevelDefault();
    }

    public boolean isUpperCaseFirst() {
        return icu.isUpperCaseFirst();
    }

    public void setUpperCaseFirst(boolean on) {
        icu.setUpperCaseFirst(on);
    }

    public boolean isLowerCaseFirst() {
        return icu.isLowerCaseFirst();
    }

    public void setLowerCaseFirst(boolean on) {
        icu.setLowerCaseFirst(on);
    }

    public void setCaseFirstDefault() {
        icu.setCaseFirstDefault();
    }

    public boolean isAlternateHandlingShifted() {
        return icu.isAlternateHandlingShifted();
    }

    public void setAlternateHandlingShifted(boolean shifted) {
        icu.setAlternateHandlingShifted(shifted);
    }

    public void setAlternateHandlingDefault() {
        icu.setAlternateHandlingDefault();
    }

    public boolean isFrenchCollation() {
        return icu.isFrenchCollation();
    }

    public void setFrenchCollation(boolean on) {
        icu.setFrenchCollation(on);
    }

    public void setFrenchCollationDefault() {
        icu.setFrenchCollationDefault();
    }

    public boolean getNumericCollation() {
        return icu.getNumericCollation();
    }

    public void setNumericCollation(boolean on) {
        icu.setNumericCollation(on);
    }

    public void setNumericCollationDefault() {
        icu.setNumericCollationDefault();
    }

    public void setDecompositionDefault() {
        icu.setDecompositionDefault();
    }

    public void setStrengthDefault() {
        icu.setStrengthDefault();
    }

    public String getRules() {
        return icu.getRules();
    }
}
