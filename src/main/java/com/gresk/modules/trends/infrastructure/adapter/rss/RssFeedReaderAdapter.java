package com.gresk.modules.trends.infrastructure.adapter.rss;

import com.gresk.modules.trends.domain.exception.FeedUnavailableException;
import com.gresk.modules.trends.domain.model.FeedEntry;
import com.gresk.modules.trends.domain.port.out.FeedReaderPort;
import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.FeedException;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Date;
import java.util.List;
import java.util.zip.GZIPInputStream;

/**
 * Baja y entiende feeds RSS y Atom. Pone límite al tiempo, al tamaño y a las redirecciones porque lo que hay al otro lado es ajeno. No
 * reintenta: el job vuelve a pasar al cabo de un rato.
 */
@Component
@RequiredArgsConstructor
class RssFeedReaderAdapter implements FeedReaderPort {

    private static final int MAX_REDIRECTS = 5;
    private static final int BUFFER_SIZE = 8192;

    private final FeedProperties limits;
    private final FeedAddressGuard guard;

    @Override
    public List<FeedEntry> read(String feedUrl) {
        try {
            return parse(download(new URI(feedUrl)));
        } catch (IOException | URISyntaxException | FeedException | IllegalArgumentException e) {
            throw new FeedUnavailableException("The feed could not be read: " + e.getMessage(), e);
        }
    }

    /** Rome no admite DOCTYPE por defecto, así que un feed no puede leer ficheros del servidor (XXE). */
    private List<FeedEntry> parse(Download download) throws IOException, FeedException {
        InputStream content = new ByteArrayInputStream(download.content());
        try (XmlReader reader = download.contentType() == null ? new XmlReader(content) : new XmlReader(content, download.contentType(), true)) {
            SyndFeed feed = new SyndFeedInput().build(reader);
            return feed.getEntries().stream().limit(limits.maxEntries()).map(RssFeedReaderAdapter::toEntry).toList();
        }
    }

    /** Del artículo solo se coge el resumen que enseña el propio feed, nunca el texto completo. */
    private static FeedEntry toEntry(SyndEntry entry) {
        Date published = entry.getPublishedDate() != null ? entry.getPublishedDate() : entry.getUpdatedDate();
        return new FeedEntry(entry.getUri(), FeedText.plain(entry.getTitle()),
                entry.getDescription() == null ? "" : FeedText.plain(entry.getDescription().getValue()), entry.getLink(),
                published == null ? null : published.toInstant());
    }

    private Download download(URI feed) throws IOException {
        long deadline = System.nanoTime() + limits.totalTimeout().toNanos();
        URI address = feed;
        for (int hop = 0; hop <= MAX_REDIRECTS; hop++) {
            guard.check(address);
            HttpURLConnection connection = open(address);
            try {
                int status = connection.getResponseCode();
                if (status == HttpURLConnection.HTTP_OK) return new Download(content(connection, deadline), connection.getContentType());
                String location = connection.getHeaderField("Location");
                if (status < 300 || status >= 400 || location == null) throw new IOException("The server answered " + status);
                address = address.resolve(location);
            } finally {
                connection.disconnect();
            }
        }
        throw new IOException("Too many redirects");
    }

    /** Las redirecciones se siguen a mano, para comprobar cada dirección. */
    private HttpURLConnection open(URI address) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) address.toURL().openConnection();
        connection.setInstanceFollowRedirects(false);
        connection.setConnectTimeout((int) limits.connectTimeout().toMillis());
        connection.setReadTimeout((int) limits.readTimeout().toMillis());
        connection.setRequestProperty("User-Agent", "GresK-FeedReader");
        connection.setRequestProperty("Accept", "application/rss+xml, application/atom+xml, application/xml, text/xml;q=0.9, */*;q=0.1");
        return connection;
    }

    private byte[] content(HttpURLConnection connection, long deadline) throws IOException {
        ByteArrayOutputStream content = new ByteArrayOutputStream();
        // Hay servidores que comprimen aunque no se les pida. El límite se mide ya descomprimido
        try (InputStream body = connection.getInputStream();
             InputStream in = "gzip".equalsIgnoreCase(connection.getContentEncoding()) ? new GZIPInputStream(body) : body) {
            byte[] buffer = new byte[BUFFER_SIZE];
            for (int read = in.read(buffer); read >= 0; read = in.read(buffer)) {
                content.write(buffer, 0, read);
                if (content.size() > limits.maxSize().toBytes()) throw new IOException("The feed is too big");
                if (System.nanoTime() - deadline > 0) throw new SocketTimeoutException("The feed takes too long to download");
            }
        }
        return content.toByteArray();
    }

    private record Download(byte[] content, String contentType) {}
}
