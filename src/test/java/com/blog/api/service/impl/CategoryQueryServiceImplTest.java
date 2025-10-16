package com.blog.api.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.blog.api.dto.viewer.category.ViewerCategoryResponse;
import com.blog.api.entity.Category;
import com.blog.api.entity.PostStatus;
import com.blog.api.repository.CategoryRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CategoryQueryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryQueryServiceImpl categoryQueryService;

    @Test
    void getAllWithPublishedCountShouldMapResults() {
        Category category = new Category("Tech", "tech", null);
        category.setId(1L);
        when(categoryRepository.findAllWithPostCount(PostStatus.PUBLISHED))
                .thenReturn(java.util.Collections.singletonList(new Object[] {category, 3L}));

        List<ViewerCategoryResponse> responses = categoryQueryService.getAllWithPublishedCount();

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).postCount()).isEqualTo(3L);
        assertThat(responses.get(0).slug()).isEqualTo("tech");
    }
}
