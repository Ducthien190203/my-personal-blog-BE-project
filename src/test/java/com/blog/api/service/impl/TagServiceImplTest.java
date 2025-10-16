package com.blog.api.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.blog.api.dto.tag.TagRequest;
import com.blog.api.dto.tag.TagResponse;
import com.blog.api.entity.Tag;
import com.blog.api.exception.BadRequestException;
import com.blog.api.exception.ResourceNotFoundException;
import com.blog.api.repository.TagRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TagServiceImplTest {

    @Mock
    private TagRepository tagRepository;

    @InjectMocks
    private TagServiceImpl tagService;

    private TagRequest request;

    @BeforeEach
    void setUp() {
        request = new TagRequest("Spring", "spring", "Spring Framework");
    }

    @Test
    void createShouldPersistTag() {
        when(tagRepository.findBySlug(request.slug())).thenReturn(Optional.empty());
        when(tagRepository.findByNameIgnoreCase(request.name())).thenReturn(Optional.empty());
        when(tagRepository.save(any(Tag.class))).thenAnswer(invocation -> {
            Tag tag = invocation.getArgument(0);
            tag.setId(1L);
            return tag;
        });

        TagResponse response = tagService.create(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.slug()).isEqualTo("spring");
        verify(tagRepository).save(any(Tag.class));
    }

    @Test
    void updateShouldThrowWhenNameExists() {
        Long id = 5L;
        Tag existing = new Tag("Old", "old", null);
        existing.setId(id);

        when(tagRepository.findById(id)).thenReturn(Optional.of(existing));
        when(tagRepository.findBySlug(request.slug())).thenReturn(Optional.empty());
        Tag other = new Tag(request.name(), request.slug() + "-other", null);
        other.setId(99L);
        when(tagRepository.findByNameIgnoreCase(request.name())).thenReturn(Optional.of(other));

        assertThatThrownBy(() -> tagService.update(id, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Tag name already exists");
    }

    @Test
    void deleteShouldThrowWhenNotFound() {
        when(tagRepository.findById(100L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tagService.delete(100L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
