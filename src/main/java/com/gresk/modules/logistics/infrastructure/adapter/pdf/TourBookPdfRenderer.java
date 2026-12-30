package com.gresk.modules.logistics.infrastructure.adapter.pdf;

import com.gresk.modules.logistics.domain.model.TourBook;
import com.gresk.modules.logistics.domain.port.out.TourBookPdfPort;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Entities;
import org.springframework.stereotype.Component;
import org.xhtmlrenderer.pdf.ITextRenderer;

import java.io.ByteArrayOutputStream;

/** Convierte el libro de gira en PDF con Flying Saucer. */
@Component
public class TourBookPdfRenderer implements TourBookPdfPort {

    @Override
    public byte[] render(TourBook tourBook) {
        Document document = Jsoup.parse(TourBookHtml.of(tourBook));
        document.outputSettings().syntax(Document.OutputSettings.Syntax.xml).escapeMode(Entities.EscapeMode.xhtml);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ITextRenderer renderer = new ITextRenderer();
        renderer.setDocumentFromString(document.html());
        renderer.layout();
        renderer.createPDF(out);
        return out.toByteArray();
    }
}
