package com.example.malladmin.service.impl;

import com.example.malladmin.dto.CategoryRequest;
import com.example.malladmin.entity.Category;
import com.example.malladmin.enums.OperationType;
import com.example.malladmin.exception.BusinessException;
import com.example.malladmin.repository.CategoryRepository;
import com.example.malladmin.repository.GoodsRepository;
import com.example.malladmin.security.AuthContext;
import com.example.malladmin.service.CategoryService;
import com.example.malladmin.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final GoodsRepository goodsRepository;
    private final OperationLogService operationLogService;

    @Override
    public List<Category> list() {
        return categoryRepository.findAllByOrderByLevelAscSortOrderAscIdAsc();
    }

    @Override
    public Category create(CategoryRequest request) {
        Category category = new Category();
        fill(category, request);
        Category saved = categoryRepository.save(category);
        operationLogService.log(AuthContext.getUser().getUsername(), OperationType.CATEGORY_CREATE, "创建分类:" + saved.getName(), null);
        return saved;
    }

    @Override
    public Category update(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new BusinessException("分类不存在"));
        fill(category, request);
        Category saved = categoryRepository.save(category);
        operationLogService.log(AuthContext.getUser().getUsername(), OperationType.CATEGORY_UPDATE, "更新分类:" + saved.getName(), null);
        return saved;
    }

    @Override
    public void delete(Long id) {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new BusinessException("分类不存在"));
        if (categoryRepository.countByParentId(id) > 0) {
            throw new BusinessException("请先删除子分类");
        }
        if (!goodsRepository.findByCategoryIdAndDeletedFalse(id).isEmpty()) {
            throw new BusinessException("该分类已被商品引用，无法删除");
        }
        categoryRepository.delete(category);
        operationLogService.log(AuthContext.getUser().getUsername(), OperationType.CATEGORY_DELETE, "删除分类:" + category.getName(), null);
    }

    private void fill(Category category, CategoryRequest request) {
        category.setName(request.getName());
        category.setParentId(request.getParentId());
        category.setLevel(Optional.ofNullable(request.getLevel()).orElse(1));
        category.setSortOrder(Optional.ofNullable(request.getSortOrder()).orElse(0));
        category.setEnabled(Optional.ofNullable(request.getEnabled()).orElse(Boolean.TRUE));
    }
}
