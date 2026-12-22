/*
 * Copyright (C) Contributors to the Suwayomi project
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * Portions Copyright 2018 The Chromium Authors. Use of that source code is governed by a BSD-style
 * license (https://chromium.googlesource.com/chromium/src/+/main/LICENSE).
 *
 * Modified for Oneechan: overlay of Suwayomi AndroidCompat's SupportLibWebViewChromiumFactory
 * (Suwayomi-Server 4081b05f). Upstream's features and provider are KCEF's; these are those of the
 * app's WebViews (oneechan.host.platform.WebViewSupportLibrary).
 */

package org.chromium.support_lib_glue;

import android.webkit.WebView;

import androidx.annotation.VisibleForTesting;

import oneechan.host.platform.WebViewSupportLibrary;

import org.chromium.support_lib_boundary.WebViewProviderFactoryBoundaryInterface;
import org.chromium.support_lib_boundary.util.BoundaryInterfaceReflectionUtil;

import java.lang.reflect.InvocationHandler;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Support library glue version of WebViewChromiumFactoryProvider. */
public class SupportLibWebViewChromiumFactory implements WebViewProviderFactoryBoundaryInterface {
    // SupportLibWebkitToCompatConverterAdapter
    private final InvocationHandler mCompatConverterAdapter;

    public SupportLibWebViewChromiumFactory() {
        mCompatConverterAdapter =
                BoundaryInterfaceReflectionUtil.createInvocationHandlerFor(
                        new SupportLibWebkitToCompatConverterAdapter());
    }

    @Override
    public /* WebViewBuilderBoundaryInterface */ InvocationHandler getWebViewBuilder() {
        throw new RuntimeException("Not supported");
    }

    @Override
    public /* WebContentBoundaryInterface */ InvocationHandler buildWebContent(
            Consumer<BiConsumer<Integer, Object>> buildConfig) {
        throw new RuntimeException("Not supported");
    }

    @Override
    public /* WebViewProvider */ InvocationHandler createWebView(WebView webView) {
        return WebViewSupportLibrary.provider(webView);
    }

    @Override
    public InvocationHandler getWebkitToCompatConverter() {
        return mCompatConverterAdapter;
    }

    @Override
    public InvocationHandler getStatics() {
        throw new RuntimeException("Not supported");
    }

    @VisibleForTesting
    public static String[] assembleSupportedFeatures() {
        throw new RuntimeException("Not supported");
    }

    @Override
    public String[] getSupportedFeatures() {
        return WebViewSupportLibrary.supportedFeatures();
    }

    @Override
    public InvocationHandler getServiceWorkerController() {
        throw new RuntimeException("Not supported");
    }

    @Override
    public InvocationHandler getTracingController() {
        throw new RuntimeException("Not supported");
    }

    @Override
    public InvocationHandler getProxyController() {
        throw new RuntimeException("Not supported");
    }

    @Override
    public InvocationHandler getDropDataProvider() {
        throw new RuntimeException("Not supported");
    }

    @Override
    public InvocationHandler getProfileStore() {
        throw new RuntimeException("Not supported");
    }

    @Override
    public void startUpWebView(
            Consumer<BiConsumer<Integer, Object>> config,
            Consumer<Consumer<BiConsumer<Integer, Object>>> onSuccess,
            Consumer<Consumer<BiConsumer<Integer, Object>>> onFailure) {
        throw new RuntimeException("Not supported");
    }

    @Override
    public void startUpWebView(
            /* WebViewStartUpConfig */ InvocationHandler configInvoHandler,
            /* WebViewStartUpCallback */ InvocationHandler callbackInvoHandler) {
        throw new RuntimeException("Not supported");
    }
}
