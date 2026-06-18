package com.pfm.backend.category.service;

import com.pfm.backend.category.domain.Category;
import com.pfm.backend.category.mapper.CategoryMapper;
import com.pfm.backend.category.web.dto.*;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CategoryService {
    private final CategoryMapper categoryMapper;

    public CategoryService(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    public CategoryResponse create(Long userId, CreateCategoryRequest req) {
        Category cat = new Category(null, userId, req.name(), req.type(), req.icon(), req.sortOrder() != null ? req.sortOrder() : 0, null);
        categoryMapper.insert(cat);
        return toResponse(cat);
    }

    public List<CategoryResponse> list(Long userId) {
        return categoryMapper.findByUserId(userId).stream().map(this::toResponse).toList();
    }

    public CategoryResponse update(Long userId, Long id, UpdateCategoryRequest req) {
        Category cat = categoryMapper.findByIdAndUserId(id, userId);
        if (cat == null) throw new IllegalArgumentException("Category not found");
        if (req.name() != null) cat.setName(req.name());
        if (req.icon() != null) cat.setIcon(req.icon());
        if (req.sortOrder() != null) cat.setSortOrder(req.sortOrder());
        categoryMapper.update(cat);
        return toResponse(cat);
    }

    public void delete(Long userId, Long id) {
        categoryMapper.delete(id, userId);
    }

    private CategoryResponse toResponse(Category c) {
        return new CategoryResponse(c.getId(), c.getName(), c.getType(), c.getIcon(), c.getSortOrder());
    }
}
