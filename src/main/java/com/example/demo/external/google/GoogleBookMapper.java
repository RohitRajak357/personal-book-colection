package com.example.demo.external.google;



import com.example.demo.entity.Book;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface GoogleBookMapper {

    @Mapping(source = "id", target = "id")
    @Mapping(source = "volumeInfo.title", target = "title")
    @Mapping(source = "volumeInfo.authors", target = "author")
    @Mapping(source = "volumeInfo.pageCount", target = "pageCount")
    Book toBook(GoogleBookResponse item);
}