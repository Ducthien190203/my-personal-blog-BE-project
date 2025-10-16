package com.blog.api.service.interfaces;

import com.blog.api.dto.viewer.category.ViewerCategoryResponse;
import java.util.List;

public interface CategoryQueryService {

    List<ViewerCategoryResponse> getAllWithPublishedCount();
}
