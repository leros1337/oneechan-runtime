/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * android.os.LocaleList on the JVM's locales: the default list is the app's preferred language
 * (Locale.getDefault()) unless an extension set one. ULocale and best-match scoring are left out;
 * getFirstMatch compares languages.
 */

package android.os;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Locale;

public final class LocaleList implements Parcelable {
    private static final LocaleList EMPTY = new LocaleList();
    private static volatile LocaleList sDefault;
    private static volatile Locale sDefaultLocale;

    public static final Parcelable.Creator<LocaleList> CREATOR = new Parcelable.Creator<LocaleList>() {
        @Override
        public LocaleList createFromParcel(Parcel source) {
            return forLanguageTags(source.readString());
        }

        @Override
        public LocaleList[] newArray(int size) {
            return new LocaleList[size];
        }
    };

    private final Locale[] mList;

    public LocaleList(Locale... list) {
        LinkedHashSet<Locale> seen = new LinkedHashSet<>();
        for (int i = 0; i < list.length; i++) {
            if (list[i] == null) throw new NullPointerException("list[" + i + "] is null");
            seen.add((Locale) list[i].clone());
        }
        mList = seen.toArray(new Locale[0]);
    }

    public Locale get(int index) {
        return 0 <= index && index < mList.length ? mList[index] : null;
    }

    public boolean isEmpty() {
        return mList.length == 0;
    }

    public int size() {
        return mList.length;
    }

    public int indexOf(Locale locale) {
        return Arrays.asList(mList).indexOf(locale);
    }

    public String toLanguageTags() {
        StringBuilder tags = new StringBuilder();
        for (Locale locale : mList) {
            if (tags.length() > 0) tags.append(',');
            tags.append(locale.toLanguageTag());
        }
        return tags.toString();
    }

    public Locale getFirstMatch(String[] supportedLocales) {
        for (Locale locale : mList) {
            for (String tag : supportedLocales) {
                if (Locale.forLanguageTag(tag).getLanguage().equals(locale.getLanguage())) return locale;
            }
        }
        return get(0);
    }

    public static LocaleList getEmptyLocaleList() {
        return EMPTY;
    }

    public static LocaleList forLanguageTags(String list) {
        if (list == null || list.isEmpty()) return EMPTY;
        String[] tags = list.split(",");
        Locale[] locales = new Locale[tags.length];
        for (int i = 0; i < tags.length; i++) locales[i] = Locale.forLanguageTag(tags[i].trim());
        return new LocaleList(locales);
    }

    public static LocaleList getDefault() {
        Locale locale = Locale.getDefault();
        LocaleList list = sDefault;
        // A later Locale.setDefault wins, as on Android.
        if (list == null || !locale.equals(sDefaultLocale)) {
            list = new LocaleList(locale);
            sDefaultLocale = locale;
            sDefault = list;
        }
        return list;
    }

    public static LocaleList getAdjustedDefault() {
        return getDefault();
    }

    public static void setDefault(LocaleList locales) {
        if (locales == null) throw new NullPointerException("locales is null");
        if (locales.isEmpty()) throw new IllegalArgumentException("locales is empty");
        Locale.setDefault(locales.get(0));
        sDefaultLocale = locales.get(0);
        sDefault = locales;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int parcelableFlags) {
        dest.writeString(toLanguageTags());
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof LocaleList && Arrays.equals(mList, ((LocaleList) other).mList);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(mList);
    }

    @Override
    public String toString() {
        return Arrays.toString(mList);
    }
}
