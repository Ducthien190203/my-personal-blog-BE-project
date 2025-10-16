package com.blog.api.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.blog.api.dto.category.CategoryRequest;
import com.blog.api.dto.category.CategoryResponse;
import com.blog.api.entity.Category;
import com.blog.api.exception.BadRequestException;
import com.blog.api.exception.ResourceNotFoundException;
import com.blog.api.repository.CategoryRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    private CategoryRequest request;

    @BeforeEach
    void setUp() {
        request = new CategoryRequest("Tech", "tech", "Technology");
    }

    @Test
    void createShouldPersistCategory() {
        when(categoryRepository.findBySlug(request.slug())).thenReturn(Optional.empty());
        when(categoryRepository.findByNameIgnoreCase(request.name())).thenReturn(Optional.empty());
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> {
            Category category = invocation.getArgument(0);
            category.setId(1L);
            return category;
        });

        CategoryResponse response = categoryService.create(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Tech");
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void createShouldThrowWhenSlugExists() {
        Category existing = new Category("Other", request.slug(), null);
        existing.setId(10L);
        when(categoryRepository.findBySlug(request.slug())).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> categoryService.create(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("slug");
    }

    @Test
    void deleteShouldThrowWhenNotFound() {
        when(categoryRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.delete(5L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
