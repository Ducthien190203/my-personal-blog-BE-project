package com.blog.api.service.interfaces;

import com.blog.api.dto.post.PostListItem;
import com.blog.api.dto.post.PostRequest;
import com.blog.api.dto.post.PostResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PostService {

    PostResponse create(PostRequest request);

    PostResponse update(Long id, PostRequest request);

    void softDelete(Long id);

    void deletePermanently(Long id);

    PostResponse restore(Long id);

    PostResponse getById(Long id);

    Page<PostListItem> getAll(Pageable pageable);
}
