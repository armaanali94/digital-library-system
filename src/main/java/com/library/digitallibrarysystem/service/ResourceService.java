package com.library.digitallibrarysystem.service;

import com.library.digitallibrarysystem.entity.Resource;
import com.library.digitallibrarysystem.repository.ResourceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

@Service
public class ResourceService {

    @Autowired
    private ResourceRepository resourceRepository;

    private final String UPLOAD_DIR = "uploads/";

    public Resource addResource(Resource resource) {
        return resourceRepository.save(resource);
    }

    public List<Resource> getAllResources() {
        return resourceRepository.findAll();
    }

    public Resource getResourceById(Long id) {
        Optional<Resource> resource = resourceRepository.findById(id);

        if (resource.isPresent()) {
            return resource.get();
        }

        return null;
    }

    public Resource updateResource(Long id, Resource updatedResource) {
        Optional<Resource> resourceData = resourceRepository.findById(id);

        if (resourceData.isPresent() == false) {
            return null;
        }

        Resource existingResource = resourceData.get();

        existingResource.setTitle(updatedResource.getTitle());
        existingResource.setDescription(updatedResource.getDescription());
        existingResource.setFileUrl(updatedResource.getFileUrl());
        existingResource.setResourceType(updatedResource.getResourceType());
        existingResource.setPublishDate(updatedResource.getPublishDate());
        existingResource.setPrice(updatedResource.getPrice());
        existingResource.setCategory(updatedResource.getCategory());
        existingResource.setAuthor(updatedResource.getAuthor());

        return resourceRepository.save(existingResource);
    }

    public boolean deleteResource(Long id) {
        boolean exists = resourceRepository.existsById(id);

        if (exists == false) {
            return false;
        }

        resourceRepository.deleteById(id);

        return true;
    }

    public String savePdfFile(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        String contentType = file.getContentType();

        if (contentType == null || contentType.equals("application/pdf") == false) {
            throw new IllegalArgumentException("Only PDF files are allowed");
        }

        File uploadFolder = new File(UPLOAD_DIR);

        if (uploadFolder.exists() == false) {
            uploadFolder.mkdirs();
        }

        String originalFileName = file.getOriginalFilename();

        if (originalFileName == null || originalFileName.isEmpty()) {
            originalFileName = "resource.pdf";
        }

        originalFileName = new File(originalFileName).getName();

        String fileName =
                System.currentTimeMillis() + "_" + originalFileName;

        Path filePath =
                Paths.get(UPLOAD_DIR + fileName);

        Files.copy(
                file.getInputStream(),
                filePath,
                StandardCopyOption.REPLACE_EXISTING
        );

        return "/api/resources/files/" + fileName;
    }

    public byte[] getPdfFile(String fileName) throws IOException {
        Path filePath =
                Paths.get(UPLOAD_DIR + fileName);

        return Files.readAllBytes(filePath);
    }
}