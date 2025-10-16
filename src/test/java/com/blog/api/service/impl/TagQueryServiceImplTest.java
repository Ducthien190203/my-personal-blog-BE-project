package com.blog.api.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.blog.api.dto.viewer.tag.ViewerTagResponse;
import com.blog.api.entity.PostStatus;
import com.blog.api.entity.Tag;
import com.blog.api.repository.TagRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TagQueryServiceImplTest {

    @Mock
    private TagRepository tagRepository;

    @InjectMocks
    private TagQueryServiceImpl tagQueryService;

    @Test
    void getAllWithPublishedCountShouldMapResults() {
        Tag tag = new Tag("Spring", "spring", null);
        tag.setId(1L);
        when(tagRepository.findAllWithPostCount(PostStatus.PUBLISHED))
                .thenReturn(java.util.Collections.singletonList(new Object[] {tag, 5L}));

        List<ViewerTagResponse> responses = tagQueryService.getAllWithPublishedCount();

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).postCount()).isEqualTo(5L);
        assertThat(responses.get(0).slug()).isEqualTo("spring");
    }
}
