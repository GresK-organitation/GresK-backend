package com.gresk.modules.musicdna.infrastructure.persistence.adapter;

import com.gresk.modules.musicdna.domain.model.MusicDnaCardId;
import com.gresk.modules.musicdna.domain.model.ShareChannel;
import com.gresk.modules.musicdna.domain.port.out.MusicDnaCardShareRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Locale;
import java.util.UUID;

/** Sin entidad: solo se añaden filas, y PostgreSQL descarta las repetidas aunque lleguen a la vez. */
@Repository
@RequiredArgsConstructor
public class MusicDnaCardSharePersistenceAdapter implements MusicDnaCardShareRepository {

    private final JdbcClient jdbc;

    @Override
    @Transactional
    public void record(MusicDnaCardId cardId, ShareChannel channel, LocalDate day) {
        jdbc.sql("""
                        INSERT INTO music_dna_card_share_event (id, card_id, channel, shared_at, shared_on)
                        VALUES (:id, :cardId, :channel, now(), :day)
                        ON CONFLICT (card_id, channel, shared_on) DO NOTHING""")
                .param("id", UUID.randomUUID())
                .param("cardId", cardId.value())
                .param("channel", channel.name().toLowerCase(Locale.ROOT))
                .param("day", day)
                .update();
    }
}
