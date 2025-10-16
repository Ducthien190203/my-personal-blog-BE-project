package com.blog.api.service.interfaces;

import com.blog.api.dto.viewer.post.ViewerPostDetail;
import com.blog.api.dto.viewer.post.ViewerPostListItem;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PostQueryService {

    Page<ViewerPostListItem> search(String keyword, String categorySlug, String tagSlug, Pageable pageable);

    ViewerPostDetail getBySlug(String slug);

    List<ViewerPostListItem> getFeatured(int limit);

    void incrementViewCount(String slug);
}
