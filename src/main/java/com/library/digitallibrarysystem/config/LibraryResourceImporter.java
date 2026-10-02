package com.library.digitallibrarysystem.config;

import com.library.digitallibrarysystem.entity.Author;
import com.library.digitallibrarysystem.entity.Category;
import com.library.digitallibrarysystem.entity.Resource;
import com.library.digitallibrarysystem.repository.AuthorRepository;
import com.library.digitallibrarysystem.repository.CategoryRepository;
import com.library.digitallibrarysystem.repository.ResourceRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class LibraryResourceImporter implements CommandLineRunner {

    private final ResourceRepository resourceRepository;
    private final CategoryRepository categoryRepository;
    private final AuthorRepository authorRepository;

    public LibraryResourceImporter(ResourceRepository resourceRepository,
                                   CategoryRepository categoryRepository,
                                   AuthorRepository authorRepository) {
        this.resourceRepository = resourceRepository;
        this.categoryRepository = categoryRepository;
        this.authorRepository = authorRepository;
    }

    @Override
    public void run(String... args) {

        File folder = new File("uploads/library");

        if (folder.exists() == false) {
            folder.mkdirs();
            return;
        }

        File[] files = folder.listFiles();

        if (files == null) {
            return;
        }

        for (File file : files) {

            if (file.isFile()) {

                String fileName = file.getName();

                if (fileName.toLowerCase().endsWith(".pdf")) {
                    importPdf(file);
                }
            }
        }
    }

    private void importPdf(File file) {

        String fileName = file.getName();

        String fileUrl = "/uploads/library/" + fileName;

        if (resourceExists(fileUrl)) {
            return;
        }

        String nameWithoutExtension =
                fileName.substring(0, fileName.length() - 4);

        String[] parts = nameWithoutExtension.split("__");

        if (parts.length != 4) {
            return;
        }

        String title = parts[0].trim();
        String authorName = parts[1].trim();
        String categoryName = parts[2].trim();
        String priceText = parts[3].trim();

        BigDecimal price;

        try {
            price = new BigDecimal(priceText);
        } catch (Exception e) {
            return;
        }

        Category category = findCategory(categoryName);

        if (category == null) {
            category = new Category();
            category.setName(categoryName);
            category = categoryRepository.save(category);
        }

        Author author = findAuthor(authorName);

        if (author == null) {
            author = new Author();
            author.setName(authorName);
            author = authorRepository.save(author);
        }

        Resource resource = new Resource();

        resource.setTitle(title);
        resource.setDescription("Digital library resource: " + title);
        resource.setResourceType("PDF");
        resource.setPrice(price);
        resource.setPublishDate(LocalDate.now());
        resource.setUploadDate(LocalDateTime.now());
        resource.setFileUrl(fileUrl);
        resource.setCategory(category);
        resource.setAuthor(author);

        resourceRepository.save(resource);
    }

    private boolean resourceExists(String fileUrl) {

        List<Resource> resourceList = resourceRepository.findAll();

        for (Resource resource : resourceList) {

            if (fileUrl.equals(resource.getFileUrl())) {
                return true;
            }
        }

        return false;
    }

    private Category findCategory(String categoryName) {

        List<Category> categoryList = categoryRepository.findAll();

        for (Category category : categoryList) {

            if (category.getName().equalsIgnoreCase(categoryName)) {
                return category;
            }
        }

        return null;
    }

    private Author findAuthor(String authorName) {

        List<Author> authorList = authorRepository.findAll();

        for (Author author : authorList) {

            if (author.getName().equalsIgnoreCase(authorName)) {
                return author;
            }
        }

        return null;
    }
}