/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * android.os.ParcelFileDescriptor over a file of the app's sandbox: open, the auto-close streams and
 * the size work. There are no descriptor numbers, pipes, sockets or other processes on the JVM.
 */

package android.os;

import java.io.Closeable;
import java.io.File;
import java.io.FileDescriptor;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;

public class ParcelFileDescriptor implements Parcelable, Closeable {
    public static final int MODE_WORLD_READABLE = 0x00000001;
    public static final int MODE_WORLD_WRITEABLE = 0x00000002;
    public static final int MODE_READ_ONLY = 0x10000000;
    public static final int MODE_WRITE_ONLY = 0x20000000;
    public static final int MODE_READ_WRITE = 0x30000000;
    public static final int MODE_CREATE = 0x08000000;
    public static final int MODE_TRUNCATE = 0x04000000;
    public static final int MODE_APPEND = 0x02000000;

    public static final Parcelable.Creator<ParcelFileDescriptor> CREATOR = new Parcelable.Creator<ParcelFileDescriptor>() {
        @Override
        public ParcelFileDescriptor createFromParcel(Parcel in) {
            throw new UnsupportedOperationException("File descriptors cannot be read from a Parcel");
        }

        @Override
        public ParcelFileDescriptor[] newArray(int size) {
            return new ParcelFileDescriptor[size];
        }
    };

    public interface OnCloseListener {
        void onClose(IOException e);
    }

    private final File mFile;
    private final RandomAccessFile mAccess;
    private final OnCloseListener mListener;
    private boolean mClosed;

    private ParcelFileDescriptor(File file, RandomAccessFile access, OnCloseListener listener) {
        mFile = file;
        mAccess = access;
        mListener = listener;
    }

    /** Shares the wrapped descriptor: closing either closes both. */
    public ParcelFileDescriptor(ParcelFileDescriptor wrapped) {
        this(wrapped.mFile, wrapped.mAccess, wrapped.mListener);
    }

    public static ParcelFileDescriptor open(File file, int mode) throws FileNotFoundException {
        return open(file, mode, (OnCloseListener) null);
    }

    public static ParcelFileDescriptor open(File file, int mode, Handler handler, OnCloseListener listener) throws IOException {
        if (handler == null) throw new IllegalArgumentException("Handler must not be null");
        if (listener == null) throw new IllegalArgumentException("Listener must not be null");
        return open(file, mode, e -> handler.post(() -> listener.onClose(e)));
    }

    private static ParcelFileDescriptor open(File file, int mode, OnCloseListener listener) throws FileNotFoundException {
        if ((mode & MODE_READ_WRITE) == 0) throw new IllegalArgumentException("Must specify MODE_READ_ONLY, MODE_WRITE_ONLY, or MODE_READ_WRITE");
        boolean write = (mode & MODE_WRITE_ONLY) != 0;
        // RandomAccessFile would create the file on its own.
        if (write && (mode & MODE_CREATE) == 0 && !file.exists()) throw new FileNotFoundException(file + ": open failed: ENOENT (No such file or directory)");
        RandomAccessFile access = new RandomAccessFile(file, write ? "rw" : "r");
        try {
            if (write && (mode & MODE_TRUNCATE) != 0) access.setLength(0);
            if (write && (mode & MODE_APPEND) != 0) access.seek(access.length());
        } catch (IOException e) {
            try {
                access.close();
            } catch (IOException ignored) {
            }
            throw (FileNotFoundException) new FileNotFoundException(file + ": " + e.getMessage()).initCause(e);
        }
        return new ParcelFileDescriptor(file, access, listener);
    }

    public static int parseMode(String mode) {
        switch (mode) {
            case "r":
                return MODE_READ_ONLY;
            case "w":
            case "wt":
                return MODE_WRITE_ONLY | MODE_CREATE | MODE_TRUNCATE;
            case "wa":
                return MODE_WRITE_ONLY | MODE_CREATE | MODE_APPEND;
            case "rw":
                return MODE_READ_WRITE | MODE_CREATE;
            case "rwt":
                return MODE_READ_WRITE | MODE_CREATE | MODE_TRUNCATE;
            default:
                throw new IllegalArgumentException("Bad mode '" + mode + "'");
        }
    }

    /** Not Android API: the open file, for PdfRenderer. */
    public File openFile() {
        if (mClosed) throw new IllegalStateException("Already closed");
        return mFile;
    }

    public FileDescriptor getFileDescriptor() {
        try {
            return mAccess.getFD();
        } catch (IOException e) {
            throw new IllegalStateException("Already closed", e);
        }
    }

    public long getStatSize() {
        try {
            return mAccess.length();
        } catch (IOException e) {
            return -1;
        }
    }

    public boolean canDetectErrors() {
        return false;
    }

    public void checkError() throws IOException {}

    @Override
    public void close() throws IOException {
        close(null);
    }

    public void closeWithError(String msg) throws IOException {
        if (msg == null) throw new IllegalArgumentException("Message must not be null");
        close(new IOException(msg));
    }

    private void close(IOException error) throws IOException {
        synchronized (this) {
            if (mClosed) return;
            mClosed = true;
        }
        mAccess.close();
        if (mListener != null) mListener.onClose(error);
    }

    @Override
    public int describeContents() {
        return CONTENTS_FILE_DESCRIPTOR;
    }

    @Override
    public void writeToParcel(Parcel out, int flags) {
        throw new UnsupportedOperationException("File descriptors cannot be written to a Parcel");
    }

    @Override
    public String toString() {
        return "{ParcelFileDescriptor: " + mFile + "}";
    }

    public static class AutoCloseInputStream extends FileInputStream {
        private final ParcelFileDescriptor mPfd;

        public AutoCloseInputStream(ParcelFileDescriptor pfd) {
            super(pfd.getFileDescriptor());
            mPfd = pfd;
        }

        @Override
        public void close() throws IOException {
            try {
                super.close();
            } finally {
                mPfd.close();
            }
        }
    }

    public static class AutoCloseOutputStream extends FileOutputStream {
        private final ParcelFileDescriptor mPfd;

        public AutoCloseOutputStream(ParcelFileDescriptor pfd) {
            super(pfd.getFileDescriptor());
            mPfd = pfd;
        }

        @Override
        public void close() throws IOException {
            try {
                super.close();
            } finally {
                mPfd.close();
            }
        }
    }
}
