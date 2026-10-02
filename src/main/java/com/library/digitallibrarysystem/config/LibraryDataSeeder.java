package com.library.digitallibrarysystem.config;

import com.library.digitallibrarysystem.entity.Author;
import com.library.digitallibrarysystem.entity.Category;
import com.library.digitallibrarysystem.entity.Resource;
import com.library.digitallibrarysystem.repository.AuthorRepository;
import com.library.digitallibrarysystem.repository.CategoryRepository;
import com.library.digitallibrarysystem.repository.ResourceRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
public class LibraryDataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final AuthorRepository authorRepository;
    private final ResourceRepository resourceRepository;

    public LibraryDataSeeder(CategoryRepository categoryRepository,
                             AuthorRepository authorRepository,
                             ResourceRepository resourceRepository) {
        this.categoryRepository = categoryRepository;
        this.authorRepository = authorRepository;
        this.resourceRepository = resourceRepository;
    }

    @Override
    public void run(String... args) {

        String[] categories = {
                "Computer Science",
                "Science",
                "Mathematics",
                "History",
                "Literature",
                "Journals",
                "Question Papers",
                "Notes"
        };

        for (String categoryName : categories) {
            addCategory(categoryName);
        }

        String[] authors = {
                "Library Department",
                "Jane Austen",
                "Arthur Conan Doyle",
                "Mary Shelley",
                "Charles Dickens",
                "Lewis Carroll",
                "H. G. Wells"
        };

        for (String authorName : authors) {
            addAuthor(authorName);
        }

        addResource(
                "Java Programming Basics",
                "Beginner friendly introduction to Java programming.",
                "E-Book",
                "Computer Science",
                "Library Department",
                149
        );

        addResource(
                "Database Management Systems",
                "Introduction to databases, SQL and database design.",
                "E-Book",
                "Computer Science",
                "Library Department",
                199
        );

        addResource(
                "Introduction to Physics",
                "Basic concepts of physics for students.",
                "E-Book",
                "Science",
                "Library Department",
                120
        );

        addResource(
                "General Science Handbook",
                "A collection of important general science topics.",
                "PDF",
                "Science",
                "Library Department",
                99
        );

        addResource(
                "Basic Mathematics",
                "Core mathematics concepts and practice material.",
                "E-Book",
                "Mathematics",
                "Library Department",
                99
        );

        addResource(
                "Statistics Fundamentals",
                "Introduction to statistics and data analysis.",
                "PDF",
                "Mathematics",
                "Library Department",
                129
        );

        addResource(
                "History of India",
                "Overview of major periods and events in Indian history.",
                "E-Book",
                "History",
                "Library Department",
                149
        );

        addResource(
                "World History Essentials",
                "Important events and developments in world history.",
                "PDF",
                "History",
                "Library Department",
                129
        );

        addResource(
                "Pride and Prejudice",
                "Classic English literature by Jane Austen.",
                "E-Book",
                "Literature",
                "Jane Austen",
                99
        );

        addResource(
                "A Christmas Carol",
                "Classic literary work by Charles Dickens.",
                "E-Book",
                "Literature",
                "Charles Dickens",
                79
        );

        addResource(
                "Computer Science Journal 2026",
                "Academic journal containing computer science topics.",
                "Journal",
                "Journals",
                "Library Department",
                0
        );

        addResource(
                "Science Research Journal 2026",
                "Collection of academic science articles.",
                "Journal",
                "Journals",
                "Library Department",
                0
        );

        addResource(
                "Java Programming Question Paper",
                "Practice question paper for Java programming.",
                "Question Paper",
                "Question Papers",
                "Library Department",
                0
        );

        addResource(
                "Database Systems Question Paper",
                "Practice question paper for database systems.",
                "Question Paper",
                "Question Papers",
                "Library Department",
                0
        );

        addResource(
                "Software Engineering Notes",
                "Study notes covering software engineering concepts.",
                "Notes",
                "Notes",
                "Library Department",
                0
        );

        addResource(
                "Data Structures Notes",
                "Study notes covering important data structure concepts.",
                "Notes",
                "Notes",
                "Library Department",
                0
        );
    }

    private void addCategory(String categoryName) {

        List<Category> categoryList = categoryRepository.findAll();

        boolean exists = false;

        for (Category category : categoryList) {
            if (category.getName().equalsIgnoreCase(categoryName)) {
                exists = true;
                break;
            }
        }

        if (exists == false) {
            Category category = new Category();
            category.setName(categoryName);
            categoryRepository.save(category);
        }
    }

    private void addAuthor(String authorName) {

        List<Author> authorList = authorRepository.findAll();

        boolean exists = false;

        for (Author author : authorList) {
            if (author.getName().equalsIgnoreCase(authorName)) {
                exists = true;
                break;
            }
        }

        if (exists == false) {
            Author author = new Author();
            author.setName(authorName);
            authorRepository.save(author);
        }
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

    private boolean resourceExists(String title) {

        List<Resource> resourceList = resourceRepository.findAll();

        for (Resource resource : resourceList) {
            if (resource.getTitle().equalsIgnoreCase(title)) {
                return true;
            }
        }

        return false;
    }

    private void addResource(String title,
                             String description,
                             String resourceType,
                             String categoryName,
                             String authorName,
                             int price) {

        if (resourceExists(title)) {
            return;
        }

        Category category = findCategory(categoryName);
        Author author = findAuthor(authorName);

        Resource resource = new Resource();

        resource.setTitle(title);
        resource.setDescription(description);
        resource.setResourceType(resourceType);
        resource.setPrice(BigDecimal.valueOf(price));
        resource.setPublishDate(LocalDate.now());
        resource.setCategory(category);
        resource.setAuthor(author);
        resource.setFileUrl(null);

        resourceRepository.save(resource);
    }
}