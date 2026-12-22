/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * Extensions set a movement method on a dialog text. The app draws those texts itself, so it reacts
 * to nothing here.
 */

package android.text.method;

public class ScrollingMovementMethod extends BaseMovementMethod implements MovementMethod {
    private static final ScrollingMovementMethod INSTANCE = new ScrollingMovementMethod();

    public static MovementMethod getInstance() {
        return INSTANCE;
    }
}
