/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * A link in a text. The app shows preference texts itself, so a click does nothing here.
 */

package android.text.style;

import android.os.Parcel;
import android.text.ParcelableSpan;
import android.view.View;

public class URLSpan extends ClickableSpan implements ParcelableSpan {
    /** android.text.TextUtils.URL_SPAN */
    private static final int SPAN_TYPE = 11;

    private final String mURL;

    public URLSpan(String url) {
        mURL = url;
    }

    public URLSpan(Parcel src) {
        mURL = src.readString();
    }

    public String getURL() {
        return mURL;
    }

    @Override
    public void onClick(View widget) {}

    @Override
    public int getSpanTypeId() {
        return SPAN_TYPE;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mURL);
    }

    @Override
    public String toString() {
        return "URLSpan{URL='" + mURL + "'}";
    }
}
