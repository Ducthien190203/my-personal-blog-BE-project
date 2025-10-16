package com.blog.api.service.interfaces;

import com.blog.api.dto.about.AboutRequest;
import com.blog.api.dto.about.AboutResponse;

public interface AboutService {

    AboutResponse getAbout();

    AboutResponse updateAbout(AboutRequest request);
}
