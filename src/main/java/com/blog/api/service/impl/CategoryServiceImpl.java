package com.blog.api.service.impl;

import com.blog.api.dto.category.CategoryListItem;
import com.blog.api.dto.category.CategoryRequest;
import com.blog.api.dto.category.CategoryResponse;
import com.blog.api.entity.Category;
import com.blog.api.exception.BadRequestException;
import com.blog.api.exception.ResourceNotFoundException;
import com.blog.api.repository.CategoryRepository;
import com.blog.api.repository.PostRepository;
import com.blog.api.service.interfaces.CategoryService;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final PostRepository postRepository;

    @Override
    @Transactional
    @CacheEvict(value = {"viewerCategories", "viewerPosts", "viewerPostDetail"}, allEntries = true)
    public CategoryResponse create(CategoryRequest request) {
        validateUniqueFields(null, request.name(), request.slug());
        Category category = new Category(request.name(), request.slug(), request.description());
        return mapToResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    @CacheEvict(value = {"viewerCategories", "viewerPosts", "viewerPostDetail"}, allEntries = true)
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = categoryRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id " + id));
        validateUniqueFields(id, request.name(), request.slug());
        category.setName(request.name());
        category.setSlug(request.slug());
        category.setDescription(request.description());
        return mapToResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    @CacheEvict(value = {"viewerCategories", "viewerPosts", "viewerPostDetail"}, allEntries = true)
    public void delete(Long id) {
        Category category = categoryRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id " + id));
        long postCount = postRepository.countByCategoryId(id);
        if (postCount > 0) {
            throw new BadRequestException("Cannot delete category because it is associated with " + postCount + " post(s).");
        }
        categoryRepository.delete(category);
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getById(Long id) {
        return categoryRepository
                .findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CategoryListItem> getAll(Pageable pageable) {
        Page<Category> page = categoryRepository.findAll(pageable);
        return new PageImpl<>(
                page.stream()
                        .map(category -> new CategoryListItem(
                                category.getId(),
                                category.getName(),
                                category.getSlug(),
                                category.getDescription(),
                                category.getCreatedAt(),
                                category.getUpdatedAt(),
                                postRepository.countByCategoryId(category.getId())))
                        .collect(Collectors.toList()),
                pageable,
                page.getTotalElements());
    }

    private void validateUniqueFields(Long id, String name, String slug) {
        categoryRepository
                .findBySlug(slug)
                .filter(existing -> id == null || !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new BadRequestException("Category slug already exists: " + slug);
                });

        categoryRepository
                .findByNameIgnoreCase(name)
                .filter(existing -> id == null || !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new BadRequestException("Category name already exists: " + name);
                });
    }

    private CategoryResponse mapToResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getSlug(),
                category.getDescription(),
                category.getCreatedAt(),
                category.getUpdatedAt());
    }
}
