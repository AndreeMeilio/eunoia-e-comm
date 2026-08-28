package com.andreemeilioc.eunoia_e_comm.documents.controllers;

import com.andreemeilioc.eunoia_e_comm.documents.services.contract.DocumentServiceContract;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.servlet.autoconfigure.MultipartProperties;
import org.springframework.data.repository.query.Param;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    @Autowired
    private DocumentServiceContract documentServiceContract;

    @Autowired
    private MultipartProperties properties;

    @Value("${spring.app.review-documents.resource.location}")
    private String reviewDocumentsLocationFolder;

    @PostMapping
    public String test(
            @RequestPart("documents") List<MultipartFile> documents,
            @RequestPart("username") String username
    ) throws IOException {

        for (MultipartFile file : documents){
            documentServiceContract.uploadFileDocument(file, reviewDocumentsLocationFolder, UUID.randomUUID().toString().concat(LocalDateTime.now().toString()));
        }

        return "test";
    }

}
