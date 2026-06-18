package com.pfm.backend.category.web;

import com.pfm.backend.category.service.CategoryService;
import com.pfm.backend.category.web.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public List<CategoryResponse> list(@RequestHeader("X-User-Id") Long userId) {
        return categoryService.list(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse create(@RequestHeader("X-User-Id") Long userId,
                                   @Valid @RequestBody CreateCategoryRequest req) {
        return categoryService.create(userId, req);
    }

    @PutMapping("/{id}")
    public CategoryResponse update(@RequestHeader("X-User-Id") Long userId,
                                   @PathVariable Long id,
                                   @Valid @RequestBody UpdateCategoryRequest req) {
        return categoryService.update(userId, id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@RequestHeader("X-User-Id") Long userId, @PathVariable Long id) {
        categoryService.delete(userId, id);
    }
}
