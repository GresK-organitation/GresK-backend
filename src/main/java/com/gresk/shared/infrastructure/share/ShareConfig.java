package com.gresk.shared.infrastructure.share;

import com.gresk.shared.domain.port.out.ShareLinkRepository;
import com.gresk.shared.domain.share.ShareLinks;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class ShareConfig {

    @Bean
    ShareLinks shareLinks(ShareLinkRepository links) {
        return new ShareLinks(links);
    }
}
