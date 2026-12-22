/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * The base of the text spans. Nothing here draws spans; they only travel with the text.
 */

package android.text.style;

import android.text.TextPaint;

public abstract class CharacterStyle {
    public abstract void updateDrawState(TextPaint tp);

    public static CharacterStyle wrap(CharacterStyle cs) {
        return new CharacterStyle() {
            @Override
            public void updateDrawState(TextPaint tp) {
                cs.updateDrawState(tp);
            }

            @Override
            public CharacterStyle getUnderlying() {
                return cs.getUnderlying();
            }
        };
    }

    public CharacterStyle getUnderlying() {
        return this;
    }
}
