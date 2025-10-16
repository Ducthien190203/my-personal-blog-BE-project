package com.blog.api.service.interfaces;

import com.blog.api.dto.category.CategoryListItem;
import com.blog.api.dto.category.CategoryRequest;
import com.blog.api.dto.category.CategoryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CategoryService {

    CategoryResponse create(CategoryRequest request);

    CategoryResponse update(Long id, CategoryRequest request);

    void delete(Long id);

    CategoryResponse getById(Long id);

    Page<CategoryListItem> getAll(Pageable pageable);
}
