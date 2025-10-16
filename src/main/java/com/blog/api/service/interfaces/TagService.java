package com.blog.api.service.interfaces;

import com.blog.api.dto.tag.TagListItem;
import com.blog.api.dto.tag.TagRequest;
import com.blog.api.dto.tag.TagResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TagService {

    TagResponse create(TagRequest request);

    TagResponse update(Long id, TagRequest request);

    void delete(Long id);

    TagResponse getById(Long id);

    Page<TagListItem> getAll(Pageable pageable);
}
