package com.example.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.*;

import java.util.List;

@Entity
public class Book {

    @Id
    private String id;
    private String title;
    private List<String> author;
    private Integer pageCount;

    public Book(){

    }

    public Book(String id, String title, List<String> author) {
        this.id = id;
        this.title = title;
        this.author = author;
    }

    public Book(String id, String title, List<String> author, Integer pageCount) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.pageCount = pageCount;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setAuthor(List<String> author) {
        this.author = author;
    }

    public void setPageCount(Integer pageCount) {
        this.pageCount = pageCount;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public List<String> getAuthor() { return author; }
    public Integer getPageCount() { return pageCount; }
}


