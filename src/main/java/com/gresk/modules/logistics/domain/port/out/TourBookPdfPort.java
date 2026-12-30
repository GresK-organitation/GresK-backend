package com.gresk.modules.logistics.domain.port.out;

import com.gresk.modules.logistics.domain.model.TourBook;

/** Pinta un libro de gira en PDF. */
public interface TourBookPdfPort {

    byte[] render(TourBook tourBook);
}
