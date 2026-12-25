package com.gresk.modules.trends.infrastructure.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.gresk.modules.trends.domain.model.Period;
import com.gresk.modules.trends.infrastructure.adapter.rss.FeedProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
@EnableConfigurationProperties(FeedProperties.class)
public class TrendsConfig {

    /** Dura lo mismo que los tramos a los que se redondea {@link com.gresk.modules.trends.domain.model.Period}. */
    private static final Duration TTL = Duration.ofMinutes(5);
    /** Por clasificación. Son endpoints públicos: sin tope, cambiar las fechas en cada petición llenaría la memoria. */
    private static final int MAX_ENTRIES = 500;

    /** Las clasificaciones caducan mucho antes que el resto de cachés de la aplicación. */
    @Bean
    public CacheManager trendsCacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager("topRatedArtists", "mostReviewedArtists", "mostVisitedVenues",
                "mostDiscussedEvents", "highestSellThrough", "trendingGenres");
        manager.setCaffeine(Caffeine.newBuilder().maximumSize(MAX_ENTRIES).expireAfterWrite(TTL));
        return manager;
    }
}
