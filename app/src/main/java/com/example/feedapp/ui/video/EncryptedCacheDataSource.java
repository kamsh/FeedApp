package com.example.feedapp.ui.video;

import android.net.Uri;
import com.google.android.exoplayer2.upstream.DataSource;
import com.google.android.exoplayer2.upstream.DataSpec;
import com.google.android.exoplayer2.upstream.cache.CacheDataSource;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import java.io.*;

public class EncryptedCacheDataSource implements DataSource {
    private final CacheDataSource delegate;
    private final SecretKey decryptionKey;
    private byte[] decryptedBuffer;
    private int bufferPosition;
    private int bufferLength;

    public EncryptedCacheDataSource(CacheDataSource delegate, SecretKey decryptionKey) {
        this.delegate = delegate;
        this.decryptionKey = decryptionKey;
    }

    @Override
    public void addTransferListener(TransferListener transferListener) {
        delegate.addTransferListener(transferListener);
    }

    @Override
    public long open(DataSpec dataSpec) throws IOException {
        long result = delegate.open(dataSpec);
        prepareDecryptedBuffer();
        return result;
    }

    @Override
    public int read(byte[] buffer, int offset, int readLength) throws IOException {
        if (decryptedBuffer == null) {
            return delegate.read(buffer, offset, readLength);
        }

        int bytesToRead = Math.min(readLength, bufferLength - bufferPosition);
        if (bytesToRead <= 0) {
            return -1;
        }

        System.arraycopy(decryptedBuffer, bufferPosition, buffer, offset, bytesToRead);
        bufferPosition += bytesToRead;
        return bytesToRead;
    }

    @Override
    public Uri getUri() {
        return delegate.getUri();
    }

    @Override
    public void close() throws IOException {
        delegate.close();
        decryptedBuffer = null;
        bufferPosition = 0;
        bufferLength = 0;
    }

    private void prepareDecryptedBuffer() throws IOException {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] tempBuffer = new byte[8192];
            int bytesRead;
            
            while ((bytesRead = delegate.read(tempBuffer, 0, tempBuffer.length)) != -1) {
                baos.write(tempBuffer, 0, bytesRead);
            }
            
            byte[] encryptedData = baos.toByteArray();
            if (encryptedData.length < 16) {
                decryptedBuffer = encryptedData;
                bufferLength = encryptedData.length;
                return;
            }

            byte[] iv = new byte[16];
            System.arraycopy(encryptedData, 0, iv, 0, 16);
            
            byte[] cipherText = new byte[encryptedData.length - 16];
            System.arraycopy(encryptedData, 16, cipherText, 0, cipherText.length);
            
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, decryptionKey, new IvParameterSpec(iv));
            
            decryptedBuffer = cipher.doFinal(cipherText);
            bufferLength = decryptedBuffer.length;
            bufferPosition = 0;
            
        } catch (Exception e) {
            throw new IOException("Decryption failed", e);
        }
    }
}