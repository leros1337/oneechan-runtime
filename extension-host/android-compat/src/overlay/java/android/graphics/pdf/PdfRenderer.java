/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * android.graphics.pdf.PdfRenderer on the graphics backend: CoreGraphics draws the pages on iOS. The
 * desktop host has no PDF engine, so opening a document fails there with an IOException.
 */

package android.graphics.pdf;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Rect;
import android.os.ParcelFileDescriptor;
import java.io.IOException;
import oneechan.host.platform.Graphics;
import oneechan.host.platform.PdfDocument;

public final class PdfRenderer implements AutoCloseable {
    private final Object lock = new Object();
    private final ParcelFileDescriptor input;
    private final int pageCount;
    private PdfDocument document;
    private Page currentPage;

    /** Takes ownership of the descriptor, like Android: it is closed with the renderer. */
    public PdfRenderer(ParcelFileDescriptor input) throws IOException {
        if (input == null) throw new NullPointerException("input cannot be null");
        this.input = input;
        this.document = Graphics.backend().openPdf(input.openFile().getPath());
        this.pageCount = document.getPageCount();
    }

    @Override
    public void close() {
        synchronized (lock) {
            throwIfClosed();
            if (currentPage != null) throw new IllegalStateException("Current page not closed");
            document.close();
            document = null;
        }
        try {
            input.close();
        } catch (IOException ignored) {
            // Nothing was written.
        }
    }

    public int getPageCount() {
        synchronized (lock) {
            throwIfClosed();
            return pageCount;
        }
    }

    public boolean shouldScaleForPrinting() {
        synchronized (lock) {
            throwIfClosed();
            return true;
        }
    }

    public Page openPage(int index) {
        synchronized (lock) {
            throwIfClosed();
            if (currentPage != null) throw new IllegalStateException("Current page not closed");
            if (index < 0 || index >= pageCount) throw new IllegalArgumentException("Invalid page index");
            currentPage = new Page(index);
            return currentPage;
        }
    }

    private void throwIfClosed() {
        if (document == null) throw new IllegalStateException("Already closed");
    }

    public final class Page implements AutoCloseable {
        public static final int RENDER_MODE_FOR_DISPLAY = 1;
        public static final int RENDER_MODE_FOR_PRINT = 2;

        private final int index;
        private final int width;
        private final int height;
        private boolean closed;

        private Page(int index) {
            float[] size = new float[2];
            document.pageSize(index, size);
            this.index = index;
            this.width = (int) size[0];
            this.height = (int) size[1];
        }

        public int getIndex() {
            return index;
        }

        /** In points (1/72 inch). */
        public int getWidth() {
            return width;
        }

        public int getHeight() {
            return height;
        }

        public void render(Bitmap destination, Rect destClip, Matrix transform, int renderMode) {
            if (destination == null) throw new NullPointerException("bitmap null");
            if (destination.getConfig() != Bitmap.Config.ARGB_8888) throw new IllegalArgumentException("Unsupported pixel format");
            if (destClip != null && (destClip.left < 0 || destClip.top < 0 || destClip.right > destination.getWidth() || destClip.bottom > destination.getHeight())) {
                throw new IllegalArgumentException("destBounds not in destination");
            }
            if (transform != null && !transform.isAffine()) throw new IllegalArgumentException("transform not affine");
            if (renderMode != RENDER_MODE_FOR_DISPLAY && renderMode != RENDER_MODE_FOR_PRINT) throw new IllegalArgumentException("Unsupported render mode");
            Rect area = destClip != null ? destClip : new Rect(0, 0, destination.getWidth(), destination.getHeight());
            Canvas canvas = new Canvas(destination);
            canvas.clipRect(area);
            if (transform != null) {
                canvas.concat(transform);
            } else {
                canvas.translate(area.left, area.top);
                canvas.scale(area.width() / (float) width, area.height() / (float) height);
            }
            synchronized (lock) {
                if (closed) throw new IllegalStateException("Already closed");
                canvas.drawPdfPage(document, index);
            }
        }

        @Override
        public void close() {
            synchronized (lock) {
                if (closed) throw new IllegalStateException("Already closed");
                closed = true;
                currentPage = null;
            }
        }
    }
}
