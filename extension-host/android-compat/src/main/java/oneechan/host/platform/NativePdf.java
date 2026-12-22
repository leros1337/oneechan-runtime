package oneechan.host.platform;

/**
 * JNI entry points of the app's CGPDFDocument reader (OneechanJVM, oneechan_graphics.c). They are
 * registered apart from {@link NativeGraphics}: an app without them only lacks PDFs.
 */
final class NativePdf {
    private NativePdf() {}

    /** The document's handle, 0 when the file is not a readable PDF, or -1 when it needs a password. */
    static native long open(String path);

    static native void close(long document);

    static native int pageCount(long document);

    /** Width and height of a page (from 0) in points into out. */
    static native void pageSize(long document, int index, float[] out);

    static native void draw(long document, int index, long bitmap, float[] matrix, float[] clips, int clipCount);
}
