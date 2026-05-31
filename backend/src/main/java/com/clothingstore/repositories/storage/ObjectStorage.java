package com.clothingstore.repositories.storage;

import java.io.InputStream;
import java.nio.file.Path;

public interface ObjectStorage {
    void ensureBucket();

    String upload(Path source, String objectKey, String contentType);

    String upload(InputStream source, long size, String objectKey, String contentType);

    void delete(String objectKey);
}
