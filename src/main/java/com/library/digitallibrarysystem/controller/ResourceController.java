package com.library.digitallibrarysystem.controller;

import com.library.digitallibrarysystem.entity.Resource;
import com.library.digitallibrarysystem.service.ResourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/api/resources")
public class ResourceController {

    @Autowired
    private ResourceService resourceService;

    @PostMapping("/add")
    public Resource addResource(@RequestBody Resource resource) {
        return resourceService.addResource(resource);
    }

    @GetMapping("/all")
    public List<Resource> getAllResources() {
        return resourceService.getAllResources();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resource> getResourceById(@PathVariable Long id) {

        Resource resource = resourceService.getResourceById(id);

        if (resource == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(resource);
    }

    @PutMapping("/update/{id}")
    public HashMap<String, Object> updateResource(
            @PathVariable Long id,
            @RequestBody Resource resource) {

        HashMap<String, Object> response = new HashMap<>();

        Resource updatedResource =
                resourceService.updateResource(id, resource);

        if (updatedResource == null) {
            response.put("success", false);
            response.put("message", "Resource not found with id " + id);
        } else {
            response.put("success", true);
            response.put("message", "Resource updated successfully");
            response.put("resource", updatedResource);
        }

        return response;
    }

    @DeleteMapping("/delete/{id}")
    public HashMap<String, Object> deleteResource(@PathVariable Long id) {

        HashMap<String, Object> response = new HashMap<>();

        boolean deleted =
                resourceService.deleteResource(id);

        if (deleted == true) {
            response.put("success", true);
            response.put("message", "Resource deleted successfully");
        } else {
            response.put("success", false);
            response.put("message", "Resource not found with id " + id);
        }

        return response;
    }

    @PostMapping("/upload")
    public ResponseEntity<HashMap<String, String>> uploadFile(
            @RequestParam("file") MultipartFile file) {

        HashMap<String, String> response = new HashMap<>();

        try {
            String fileUrl =
                    resourceService.savePdfFile(file);

            response.put("fileUrl", fileUrl);

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            response.put("error", e.getMessage());

            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/files/{fileName}")
    public ResponseEntity<byte[]> getFile(
            @PathVariable String fileName) {

        try {
            byte[] fileData =
                    resourceService.getPdfFile(fileName);

            HttpHeaders headers = new HttpHeaders();

            headers.add(
                    HttpHeaders.CONTENT_DISPOSITION,
                    "inline; filename=\"" + fileName + "\""
            );

            headers.add(
                    HttpHeaders.CONTENT_TYPE,
                    "application/pdf"
            );

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(fileData);

        } catch (Exception e) {

            return ResponseEntity.notFound().build();
        }
    }
}