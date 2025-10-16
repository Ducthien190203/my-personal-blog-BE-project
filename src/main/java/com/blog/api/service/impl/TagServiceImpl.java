package com.blog.api.service.impl;

import com.blog.api.dto.tag.TagListItem;
import com.blog.api.dto.tag.TagRequest;
import com.blog.api.dto.tag.TagResponse;
import com.blog.api.entity.Tag;
import com.blog.api.exception.BadRequestException;
import com.blog.api.exception.ResourceNotFoundException;
import com.blog.api.repository.PostRepository;
import com.blog.api.repository.TagRepository;
import com.blog.api.service.interfaces.TagService;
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
public class TagServiceImpl implements TagService {

    private final TagRepository tagRepository;
    private final PostRepository postRepository;

    @Override
    @Transactional
    @CacheEvict(value = {"viewerTags", "viewerPosts", "viewerPostDetail"}, allEntries = true)
    public TagResponse create(TagRequest request) {
        validateUniqueFields(null, request.name(), request.slug());
        Tag tag = new Tag(request.name(), request.slug(), request.description());
        return mapToResponse(tagRepository.save(tag));
    }

    @Override
    @Transactional
    @CacheEvict(value = {"viewerTags", "viewerPosts", "viewerPostDetail"}, allEntries = true)
    public TagResponse update(Long id, TagRequest request) {
        Tag tag = tagRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag not found with id " + id));
        validateUniqueFields(id, request.name(), request.slug());
        tag.setName(request.name());
        tag.setSlug(request.slug());
        tag.setDescription(request.description());
        return mapToResponse(tagRepository.save(tag));
    }

    @Override
    @Transactional
    @CacheEvict(value = {"viewerTags", "viewerPosts", "viewerPostDetail"}, allEntries = true)
    public void delete(Long id) {
        Tag tag = tagRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag not found with id " + id));
        long postCount = postRepository.countByTag(tag);
        if (postCount > 0) {
            throw new BadRequestException("Cannot delete tag because it is associated with " + postCount + " post(s).");
        }
        tagRepository.delete(tag);
    }

    @Override
    @Transactional(readOnly = true)
    public TagResponse getById(Long id) {
        return tagRepository
                .findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Tag not found with id " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TagListItem> getAll(Pageable pageable) {
        Page<Tag> page = tagRepository.findAll(pageable);
        return new PageImpl<>(
                page.stream()
                        .map(tag -> new TagListItem(
                                tag.getId(), 
                                tag.getName(), 
                                tag.getSlug(), 
                                tag.getCreatedAt(), 
                                tag.getUpdatedAt(),
                                postRepository.countByTag(tag)))
                        .collect(Collectors.toList()),
                pageable,
                page.getTotalElements());
    }

    private void validateUniqueFields(Long id, String name, String slug) {
        tagRepository
                .findBySlug(slug)
                .filter(existing -> id == null || !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new BadRequestException("Tag slug already exists: " + slug);
                });

        tagRepository
                .findByNameIgnoreCase(name)
                .filter(existing -> id == null || !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new BadRequestException("Tag name already exists: " + name);
                });
    }

    private TagResponse mapToResponse(Tag tag) {
        return new TagResponse(
                tag.getId(), tag.getName(), tag.getSlug(), tag.getDescription(), tag.getCreatedAt(), tag.getUpdatedAt());
    }
}
