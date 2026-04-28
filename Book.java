package org.example;

public class Book {
    private int id;
    private String title;
    private String author;
    private String publisher;
    private String language;
    private String category;

    public Book(int id, String title, String author, String publisher, String language, String category) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.publisher = publisher;
        this.language = language;
        this.category = category;
    }

    public int getId() {
        return id;
    }
    public String getTitle() {
        return title;
    }
    public String getAuthor() {
        return author;
    }
    public String getPublisher() {
        return publisher;
    }
    public String getLanguage() {
        return language;
    }
    public String getCategory() {
        return category;
    }
}
