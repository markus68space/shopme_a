package org.mea.shopme.core.product;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.stereotype.Service;

@Service
public class ImageStorageService {

    private final Path root = Paths.get("/Users/Shared/shopmePictures");

    public ImageStorageService() throws IOException {
        if (!Files.exists(root)) {
            Files.createDirectories(root);
        }
    }
    
    public String save(InputStream inputStream, String originalFilename) throws IOException {

        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String filename = System.currentTimeMillis() + "_" + UUID.randomUUID() + extension;

        Path target = root.resolve(filename);

        Files.copy(inputStream, target);

        return filename;
    }

    
}
