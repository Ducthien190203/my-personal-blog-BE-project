package com.blog.api.service.impl;

import com.blog.api.dto.viewer.tag.ViewerTagResponse;
import com.blog.api.entity.Tag;
import com.blog.api.entity.PostStatus;
import com.blog.api.repository.TagRepository;
import com.blog.api.service.interfaces.TagQueryService;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TagQueryServiceImpl implements TagQueryService {

    private final TagRepository tagRepository;

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "viewerTags")
    public List<ViewerTagResponse> getAllWithPublishedCount() {
        return tagRepository.findAllWithPostCount(PostStatus.PUBLISHED).stream()
                .map(result -> {
                    Tag tag = (Tag) result[0];
                    long count = (long) result[1];
                    return new ViewerTagResponse(tag.getName(), tag.getSlug(), count);
                })
                .collect(Collectors.toList());
    }
}
