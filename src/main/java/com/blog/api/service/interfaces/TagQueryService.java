package com.blog.api.service.interfaces;

import com.blog.api.dto.viewer.tag.ViewerTagResponse;
import java.util.List;

public interface TagQueryService {

    List<ViewerTagResponse> getAllWithPublishedCount();
}
