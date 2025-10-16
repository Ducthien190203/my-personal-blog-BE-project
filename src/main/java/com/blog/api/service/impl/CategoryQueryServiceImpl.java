package com.blog.api.service.impl;

import com.blog.api.dto.viewer.category.ViewerCategoryResponse;
import com.blog.api.entity.Category;
import com.blog.api.entity.PostStatus;
import com.blog.api.repository.CategoryRepository;
import com.blog.api.service.interfaces.CategoryQueryService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoryQueryServiceImpl implements CategoryQueryService {

    private final CategoryRepository categoryRepository;

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "viewerCategories")
    public List<ViewerCategoryResponse> getAllWithPublishedCount() {
        return categoryRepository.findAllWithPostCount(PostStatus.PUBLISHED).stream()
                .map(result -> {
                    Category category = (Category) result[0];
                    long count = (long) result[1];
                    return new ViewerCategoryResponse(category.getName(), category.getSlug(), count);
                })
                .collect(Collectors.toList());
    }
}
