package com.example.malladmin.service;

import com.example.malladmin.dto.CategoryRequest;
import com.example.malladmin.entity.Category;

import java.util.List;

public interface CategoryService {
    List<Category> list();
    Category create(CategoryRequest request);
    Category update(Long id, CategoryRequest request);
    void delete(Long id);
}
