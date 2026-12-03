package ch.joelbytes.runstack.connectapi;

import java.io.IOException;
import java.io.OutputStream;

final class SizeLimitedOutputStream extends OutputStream {
    private final OutputStream delegate;
    private final long maximumSize;
    private long size;

    SizeLimitedOutputStream(OutputStream delegate, long maximumSize) {
        this.delegate = delegate;
        this.maximumSize = maximumSize;
    }

    @Override
    public void write(int value) throws IOException {
        ensureCapacity(1);
        delegate.write(value);
        size++;
    }

    @Override
    public void write(byte[] values, int offset, int length) throws IOException {
        ensureCapacity(length);
        delegate.write(values, offset, length);
        size += length;
    }

    private void ensureCapacity(int additionalBytes) throws IOException {
        if (size + additionalBytes > maximumSize) {
            throw new IOException("The extracted FIT file exceeds 100 MB");
        }
    }
}
