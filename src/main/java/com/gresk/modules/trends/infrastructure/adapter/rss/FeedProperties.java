package com.gresk.modules.trends.infrastructure.adapter.rss;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.util.unit.DataSize;

import java.time.Duration;

/**
 * Límites al leer un feed.
 *
 * @param maxEntries   cuántas entradas se miran cada vez, desde la primera
 * @param readTimeout  cuánto se espera sin recibir nada
 * @param totalTimeout cuánto puede tardar en bajar entero, aunque vaya llegando
 */
@ConfigurationProperties(prefix = "gresk.trends.feeds")
public record FeedProperties(@DefaultValue("30") int maxEntries, @DefaultValue("3s") Duration connectTimeout,
                             @DefaultValue("5s") Duration readTimeout, @DefaultValue("15s") Duration totalTimeout,
                             @DefaultValue("5MB") DataSize maxSize) {}
