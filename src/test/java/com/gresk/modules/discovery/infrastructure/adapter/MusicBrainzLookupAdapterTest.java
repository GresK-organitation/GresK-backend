package com.gresk.modules.discovery.infrastructure.adapter;

import com.gresk.modules.discovery.domain.model.profile.MusicBrainzArtistInfo;
import com.gresk.modules.discovery.infrastructure.adapter.musicbrainz.MusicBrainzLookupAdapter;
import com.gresk.shared.infrastructure.musicbrainz.MusicBrainzClient;
import com.gresk.shared.infrastructure.musicbrainz.MusicBrainzDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MusicBrainzLookupAdapterTest {

    private final MusicBrainzClient client = mock(MusicBrainzClient.class);
    private final MusicBrainzLookupAdapter adapter = new MusicBrainzLookupAdapter(client);

    @ParameterizedTest
    @CsvSource({"1998,1998", "1998-05-12,1998", "98,", "????,"})
    void elAnoSaleDeLaFechaConLaPrecisionQueTenga(String begin, Integer year) throws Exception {
        when(client.searchArtists("Mourn", 1)).thenReturn(new ObjectMapper().readValue(
                "{\"artists\": [{\"id\": \"mb\", \"life-span\": {\"begin\": \"" + begin + "\"}}]}", MusicBrainzDto.ArtistSearchResponse.class));
        assertThat(adapter.searchByName("Mourn")).get().extracting(MusicBrainzArtistInfo::beginYear).isEqualTo(year);
    }

    @Test
    void siMusicBrainzFalla_noHayDatos() {
        when(client.searchArtists("Mourn", 1)).thenThrow(new IllegalStateException("503"));
        assertThat(adapter.searchByName("Mourn")).isEmpty();
    }
}
