package com.example.malladmin.repository;

import com.example.malladmin.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findAllByOrderByLevelAscSortOrderAscIdAsc();
    long countByParentId(Long parentId);
}
