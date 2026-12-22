/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * android.text.util.Linkify for the texts of an extension's preferences: web and e-mail addresses
 * and custom patterns become URLSpans. Phone numbers and map addresses are not recognised.
 */

package android.text.util;

import android.text.Spannable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.URLSpan;
import android.widget.TextView;
import java.util.Locale;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Linkify {
    public static final int WEB_URLS = 0x01;
    public static final int EMAIL_ADDRESSES = 0x02;
    public static final int PHONE_NUMBERS = 0x04;
    public static final int MAP_ADDRESSES = 0x08;
    public static final int ALL = WEB_URLS | EMAIL_ADDRESSES | PHONE_NUMBERS | MAP_ADDRESSES;

    /** Leaves out the domain of an e-mail address. */
    public static final MatchFilter sUrlMatchFilter = (s, start, end) -> start == 0 || s.charAt(start - 1) != '@';

    /** Five digits or more. */
    public static final MatchFilter sPhoneNumberMatchFilter =
            (s, start, end) -> s.subSequence(start, end).chars().filter(Character::isDigit).count() >= 5;

    public static final TransformFilter sPhoneNumberTransformFilter = (match, url) -> url.replaceAll("[^0-9+]", "");

    // An address with a scheme, or a host whose last label is letters; closing punctuation stays outside.
    private static final Pattern WEB_URL = Pattern.compile(
            "(?:(?:https?|rtsp|ftp)://[^\\s<>\"]*[^\\s<>\".,;:!?'()\\[\\]]/?"
                    + "|\\b(?:[\\p{L}\\p{N}](?:[\\p{L}\\p{N}-]*[\\p{L}\\p{N}])?\\.)+\\p{L}{2,}\\b(?::\\d{1,5})?(?:/(?:[^\\s<>\"]*[^\\s<>\".,;:!?'()\\[\\]])?)?)",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern EMAIL = Pattern.compile("[\\w.+%-]{1,256}@[A-Za-z0-9][A-Za-z0-9-]{0,64}(?:\\.[A-Za-z0-9][A-Za-z0-9-]{0,25})+");

    public interface MatchFilter {
        boolean acceptMatch(CharSequence s, int start, int end);
    }

    public interface TransformFilter {
        String transformUrl(Matcher match, String url);
    }

    public static final boolean addLinks(Spannable text, int mask) {
        return addLinks(text, mask, null);
    }

    /** Like Android, replaces the text's links; false when nothing matched. */
    public static final boolean addLinks(Spannable text, int mask, Function<String, URLSpan> urlSpanFactory) {
        if (mask == 0) return false;
        for (URLSpan old : text.getSpans(0, text.length(), URLSpan.class)) text.removeSpan(old);
        boolean found = false;
        if ((mask & EMAIL_ADDRESSES) != 0) found = link(text, EMAIL, "mailto:", null, null, null, urlSpanFactory);
        if ((mask & WEB_URLS) != 0) {
            found |= link(text, WEB_URL, "http://", new String[] {"http://", "https://", "rtsp://", "ftp://"}, sUrlMatchFilter, null, urlSpanFactory);
        }
        return found;
    }

    public static final boolean addLinks(TextView text, int mask) {
        CharSequence current = text.getText();
        Spannable spannable = current instanceof Spannable ? (Spannable) current : SpannableString.valueOf(current);
        if (!addLinks(spannable, mask)) return false;
        if (spannable != current) text.setText(spannable);
        return true;
    }

    public static final void addLinks(TextView text, Pattern pattern, String scheme) {
        addLinks(text, pattern, scheme, null, null, null);
    }

    public static final void addLinks(TextView text, Pattern pattern, String scheme, MatchFilter matchFilter, TransformFilter transformFilter) {
        addLinks(text, pattern, scheme, null, matchFilter, transformFilter);
    }

    public static final void addLinks(
            TextView text, Pattern pattern, String defaultScheme, String[] schemes, MatchFilter matchFilter, TransformFilter transformFilter) {
        SpannableString spannable = SpannableString.valueOf(text.getText());
        if (addLinks(spannable, pattern, defaultScheme, schemes, matchFilter, transformFilter)) text.setText(spannable);
    }

    public static final boolean addLinks(Spannable text, Pattern pattern, String scheme) {
        return addLinks(text, pattern, scheme, null, null, null);
    }

    public static final boolean addLinks(Spannable text, Pattern pattern, String scheme, MatchFilter matchFilter, TransformFilter transformFilter) {
        return addLinks(text, pattern, scheme, null, matchFilter, transformFilter);
    }

    public static final boolean addLinks(
            Spannable text, Pattern pattern, String defaultScheme, String[] schemes, MatchFilter matchFilter, TransformFilter transformFilter) {
        return addLinks(text, pattern, defaultScheme, schemes, matchFilter, transformFilter, null);
    }

    public static final boolean addLinks(
            Spannable text, Pattern pattern, String defaultScheme, String[] schemes, MatchFilter matchFilter, TransformFilter transformFilter,
            Function<String, URLSpan> urlSpanFactory) {
        return link(text, pattern, defaultScheme, schemes, matchFilter, transformFilter, urlSpanFactory);
    }

    private static boolean link(
            Spannable text, Pattern pattern, String defaultScheme, String[] schemes, MatchFilter matchFilter, TransformFilter transformFilter,
            Function<String, URLSpan> factory) {
        String prefix = defaultScheme == null ? "" : defaultScheme;
        boolean found = false;
        Matcher matcher = pattern.matcher(text);
        while (matcher.find()) {
            int start = matcher.start();
            int end = matcher.end();
            if (start == end || (matchFilter != null && !matchFilter.acceptMatch(text, start, end))) continue;
            if (text.getSpans(start, end, URLSpan.class).length > 0) continue;
            String url = matcher.group();
            if (transformFilter != null) url = transformFilter.transformUrl(matcher, url);
            url = withScheme(url, prefix, schemes);
            text.setSpan(factory == null ? new URLSpan(url) : factory.apply(url), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            found = true;
        }
        return found;
    }

    /** The address with its scheme in lower case, or with the default one when it has none of [schemes]. */
    private static String withScheme(String url, String defaultScheme, String[] schemes) {
        if (schemes != null) {
            for (String scheme : schemes) {
                if (scheme != null && url.regionMatches(true, 0, scheme, 0, scheme.length())) {
                    return scheme.toLowerCase(Locale.ROOT) + url.substring(scheme.length());
                }
            }
        }
        if (url.regionMatches(true, 0, defaultScheme, 0, defaultScheme.length())) return defaultScheme + url.substring(defaultScheme.length());
        return defaultScheme + url;
    }
}
