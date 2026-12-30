package com.gresk.modules.journal.domain.model;

import com.gresk.modules.journal.domain.exception.InvalidJournalEntryException;
import com.gresk.shared.domain.valueobject.AssetId;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JournalMediaTest {

    @Test
    void unVideoDuraEntre1Y15Segundos() {
        assertThat(media(JournalMediaType.VIDEO, "clip", 15).durationSeconds()).isEqualTo(15);
        for (Integer seconds : new Integer[] {null, 0, 16}) {
            assertThatThrownBy(() -> media(JournalMediaType.VIDEO, "clip", seconds)).isInstanceOf(InvalidJournalEntryException.class);
        }
    }

    @Test
    void unaFotoNoTieneDuracion() {
        assertThat(media(JournalMediaType.PHOTO, "foto", null).durationSeconds()).isNull();
        assertThatThrownBy(() -> media(JournalMediaType.PHOTO, "foto", 5)).isInstanceOf(InvalidJournalEntryException.class);
    }

    @Test
    void elArchivoEsObligatorio() {
        assertThatThrownBy(() -> media(JournalMediaType.PHOTO, "", null)).isInstanceOf(InvalidJournalEntryException.class);
    }

    private static JournalMedia media(JournalMediaType type, String asset, Integer seconds) {
        return new JournalMedia(JournalMediaId.generate(), type, AssetId.of(asset), 0, seconds);
    }
}
