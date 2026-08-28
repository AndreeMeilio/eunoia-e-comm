package com.andreemeilioc.eunoia_e_comm.documents.services.implement;

import com.andreemeilioc.eunoia_e_comm.documents.services.contract.DocumentServiceContract;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.servlet.autoconfigure.MultipartProperties;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.random.RandomGenerator;

@Service
public class DocumentServiceImpl implements DocumentServiceContract {
    @Autowired
    private MultipartProperties multipartProperties;

    @Override
    public Path uploadFileDocument(MultipartFile file, String uploadLocation, String fileName) throws IOException {
        fileName = generateFileName(fileName);
        if (file.isEmpty()) return null;

        Path pathForUpload = checkForFolderExistment(uploadLocation);

        String extensionFile = List.of(Objects.requireNonNull(file.getOriginalFilename()).split("\\.")).getLast();
        Path fileLocationDestination = pathForUpload.resolve(Paths.get(fileName + "." + extensionFile)).normalize().toAbsolutePath();

        boolean isUploadDocumentSuccess = false;

        try (InputStream input = file.getInputStream()) {
            Files.copy(input, fileLocationDestination, StandardCopyOption.REPLACE_EXISTING);
            isUploadDocumentSuccess = true;
        } catch (IOException e){
            System.out.println(e);
            isUploadDocumentSuccess = false;
        }

        return isUploadDocumentSuccess ? fileLocationDestination : null;
    }

    @Override
    public void deleteFileDocument(String pathFiles) throws IOException {
        Path path = Paths.get(Objects.requireNonNull(multipartProperties.getLocation())).resolve(Paths.get(pathFiles)).normalize().toAbsolutePath();

        Files.deleteIfExists(path);
    }

    @Override
    public Resource viewFileDocument(String pathFile) throws IOException {
        Path path = Paths.get(Objects.requireNonNull(multipartProperties.getLocation())).resolve(Paths.get(pathFile)).normalize().toAbsolutePath();

        return new UrlResource(path.toUri());
    }

    private Path checkForFolderExistment(String location) throws IOException {
        Path path = Paths.get(Objects.requireNonNull(multipartProperties.getLocation()));
        if (Files.notExists(path)) Files.createDirectory(path);

        path = path.resolve(Paths.get(location));
        if (Files.notExists((path))) Files.createDirectory(path);

        path = path.normalize().toAbsolutePath();
        return path;
    }

    private String generateFileName(String preText){
        LocalDateTime now = LocalDateTime.now();
        String addRandomName = String.valueOf(now.getNano()) + UUID.randomUUID();

        return preText + "-" + addRandomName;
    }
}
