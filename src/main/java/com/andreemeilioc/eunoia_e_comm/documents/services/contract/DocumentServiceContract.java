package com.andreemeilioc.eunoia_e_comm.documents.services.contract;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;

public interface DocumentServiceContract {

    Path uploadFileDocument(MultipartFile file, String uploadLocation, String fileName) throws IOException;

    void deleteFileDocument(String pathFiles) throws  IOException;

    Resource viewFileDocument(String pathFile) throws IOException;
}
