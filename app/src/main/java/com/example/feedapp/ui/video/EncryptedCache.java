package com.example.feedapp.ui.video;

import com.google.android.exoplayer2.upstream.cache.Cache;
import com.google.android.exoplayer2.upstream.cache.CacheSpan;
import com.google.android.exoplayer2.upstream.cache.ContentMetadata;
import com.google.android.exoplayer2.upstream.cache.NavigableSet;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import java.io.*;
import java.security.SecureRandom;
import java.util.Set;

public class EncryptedCache implements Cache {
    private final Cache delegate;
    private final SecretKey encryptionKey;
    private final SecureRandom random = new SecureRandom();

    public EncryptedCache(Cache delegate) {
        this.delegate = delegate;
        this.encryptionKey = generateKey();
    }

    private SecretKey generateKey() {
        try {
            KeyGenerator keyGen = KeyGenerator.getInstance("AES");
            keyGen.init(256);
            return keyGen.generateKey();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate encryption key", e);
        }
    }

    @Override
    public CacheSpan startReadWrite(String key, long position, long length) throws InterruptedException {
        return delegate.startReadWrite(key, position, length);
    }

    @Override
    public File startFile(String key, long position, long length) throws Cache.CacheException {
        return delegate.startFile(key, position, length);
    }

    @Override
    public void commitFile(File file, long length) throws Cache.CacheException {
        try {
            encryptFile(file);
            delegate.commitFile(file, length);
        } catch (Exception e) {
            throw new Cache.CacheException("Encryption failed", e);
        }
    }

    @Override
    public void releaseHoleSpan(CacheSpan holeSpan) {
        delegate.releaseHoleSpan(holeSpan);
    }

    @Override
    public void removeResource(String key) {
        delegate.removeResource(key);
    }

    @Override
    public void removeSpan(CacheSpan span) {
        delegate.removeSpan(span);
    }

    @Override
    public boolean isCached(String key, long position, long length) {
        return delegate.isCached(key, position, length);
    }

    @Override
    public long getCachedLength(String key, long position, long length) {
        return delegate.getCachedLength(key, position, length);
    }

    @Override
    public Set<String> getKeys() {
        return delegate.getKeys();
    }

    @Override
    public long getCacheSpace() {
        return delegate.getCacheSpace();
    }

    @Override
    public NavigableSet<CacheSpan> addListener(String key, Listener listener) {
        return delegate.addListener(key, listener);
    }

    @Override
    public void removeListener(String key, Listener listener) {
        delegate.removeListener(key, listener);
    }

    @Override
    public NavigableSet<CacheSpan> getCachedSpans(String key) {
        return delegate.getCachedSpans(key);
    }

    @Override
    public ContentMetadata getContentMetadata(String key) {
        return delegate.getContentMetadata(key);
    }

    @Override
    public void applyContentMetadataMutations(String key, ContentMetadataMutations mutations) {
        delegate.applyContentMetadataMutations(key, mutations);
    }

    @Override
    public void release() {
        delegate.release();
    }

    private void encryptFile(File file) throws Exception {
        byte[] iv = new byte[16];
        random.nextBytes(iv);
        
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, encryptionKey, new IvParameterSpec(iv));
        
        byte[] originalData = readFile(file);
        byte[] encryptedData = cipher.doFinal(originalData);
        
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(iv);
            fos.write(encryptedData);
        }
    }

    private byte[] readFile(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                baos.write(buffer, 0, bytesRead);
            }
            return baos.toByteArray();
        }
    }
}