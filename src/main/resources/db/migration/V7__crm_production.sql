-- CRM de la promotora: producciones, reservas, agenda, riders, giras, proveedores y cotizaciones.

-- ── Producciones (show) ─────────────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE shows (
    id                           UUID             NOT NULL,
    promoter_id                  UUID             NOT NULL,
    name                         VARCHAR(255)     NOT NULL,
    scheduled_date               TIMESTAMPTZ,
    status                       VARCHAR(20)      NOT NULL DEFAULT 'BORRADOR',
    venue_id                     UUID,
    venue_name                   VARCHAR(255),
    capacity_config_code         VARCHAR(50),
    capacity_config_label        VARCHAR(255),
    confirmed_capacity           INTEGER,
    hold_placed_at               TIMESTAMPTZ,
    hold_expires_at              TIMESTAMPTZ,
    cost_line_items              JSONB,
    avg_ticket_price             NUMERIC(10, 2),
    expected_sellout_percent     INTEGER,
    simulation_currency          VARCHAR(10),
    settlement_actual_attendance INTEGER,
    settlement_actual_revenue    NUMERIC(12, 2),
    settlement_actual_costs      NUMERIC(12, 2),
    settlement_net_result        NUMERIC(12, 2),
    settlement_settled_at        TIMESTAMPTZ,
    linked_marketplace_event_id  UUID,
    cancellation_reason          TEXT,
    venue_street                 VARCHAR(255),
    venue_city                   VARCHAR(100),
    venue_country                VARCHAR(100),
    venue_latitude               DOUBLE PRECISION,
    venue_longitude              DOUBLE PRECISION,
    version                      BIGINT           NOT NULL DEFAULT 0,
    created_at                   TIMESTAMPTZ      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at                   TIMESTAMPTZ      NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_shows PRIMARY KEY (id),
    CONSTRAINT fk_shows_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE RESTRICT,
    CONSTRAINT ck_shows_status CHECK (status IN (
        'BORRADOR', 'OPCION_HOLD', 'CONFIRMADO', 'EN_VENTA', 'EN_EJECUCION', 'FINALIZADO', 'LIQUIDADO', 'CANCELADO')),
    CONSTRAINT ck_shows_expected_sellout_percent CHECK (expected_sellout_percent BETWEEN 0 AND 100),
    CONSTRAINT ck_shows_confirmed_capacity CHECK (confirmed_capacity >= 0),
    CONSTRAINT ck_shows_avg_ticket_price CHECK (avg_ticket_price >= 0),
    CONSTRAINT ck_shows_settlement_actual_attendance CHECK (settlement_actual_attendance >= 0),
    CONSTRAINT ck_shows_settlement_actual_revenue CHECK (settlement_actual_revenue >= 0),
    CONSTRAINT ck_shows_settlement_actual_costs CHECK (settlement_actual_costs >= 0)
);

CREATE INDEX idx_shows_expirable_holds ON shows (hold_expires_at) WHERE status = 'OPCION_HOLD';
CREATE INDEX idx_shows_linked_event ON shows (linked_marketplace_event_id);
CREATE INDEX idx_shows_promoter_latest ON shows (promoter_id, created_at DESC);

COMMENT ON TABLE shows IS 'Producciones de una promotora, desde el borrador hasta la liquidación. Copian la sala elegida.';

CREATE TABLE show_log_entries (
    id            UUID         NOT NULL,
    show_id       UUID         NOT NULL,
    type          VARCHAR(20)  NOT NULL,
    actor         VARCHAR(255),
    occurred_at   TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    description   TEXT         NOT NULL,
    related_party VARCHAR(255),
    attachments   JSONB        NOT NULL DEFAULT '[]',

    CONSTRAINT pk_show_log_entries PRIMARY KEY (id),
    CONSTRAINT fk_show_log_entries_show FOREIGN KEY (show_id) REFERENCES shows (id) ON DELETE CASCADE,
    CONSTRAINT ck_show_log_entries_type CHECK (type IN (
        'COMMUNICATION', 'DECISION', 'AGREEMENT', 'INCIDENT', 'STATUS_CHANGE', 'NOTE'))
);

CREATE INDEX idx_show_log_entries_show_id ON show_log_entries (show_id, occurred_at);

COMMENT ON TABLE show_log_entries IS 'Bitácora de una producción. Solo se añaden filas.';

-- ── Reservas de fecha (booking) ─────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE bookings (
    id                      UUID             NOT NULL,
    promoter_id             UUID             NOT NULL,
    artist_id               UUID             NOT NULL,
    venue_id                UUID,
    venue_name              VARCHAR(255)     NOT NULL,
    venue_country           VARCHAR(100)     NOT NULL,
    venue_region            VARCHAR(100),
    venue_city              VARCHAR(100)     NOT NULL,
    venue_radius_km         DOUBLE PRECISION,
    event_date              TIMESTAMPTZ      NOT NULL,
    status                  VARCHAR(20)      NOT NULL,
    hold_expires_at         TIMESTAMPTZ,
    exclusivity_country     VARCHAR(100),
    exclusivity_region      VARCHAR(100),
    exclusivity_city        VARCHAR(100),
    exclusivity_radius_km   DOUBLE PRECISION,
    exclusivity_days_before INTEGER,
    exclusivity_days_after  INTEGER,
    day_sheet_show_date     DATE,
    linked_event_id         UUID,
    linked_contract_id      UUID,
    notes                   TEXT,
    version                 BIGINT           NOT NULL DEFAULT 0,
    created_at              TIMESTAMPTZ      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at              TIMESTAMPTZ      NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_bookings PRIMARY KEY (id),
    CONSTRAINT ck_bookings_status CHECK (status IN ('HOLD_1', 'HOLD_2', 'CONFIRMED', 'CANCELLED', 'EXPIRED')),
    CONSTRAINT ck_bookings_venue_radius_km CHECK (venue_radius_km >= 0),
    CONSTRAINT ck_bookings_exclusivity_radius_km CHECK (exclusivity_radius_km >= 0),
    CONSTRAINT ck_bookings_exclusivity_days_before CHECK (exclusivity_days_before >= 0),
    CONSTRAINT ck_bookings_exclusivity_days_after CHECK (exclusivity_days_after >= 0)
);

CREATE INDEX idx_bookings_artist_promoter ON bookings (artist_id, promoter_id, event_date);
CREATE INDEX idx_bookings_hold_expiry ON bookings (hold_expires_at) WHERE status = ANY ((ARRAY['HOLD_1', 'HOLD_2']));
CREATE INDEX idx_bookings_promoter_date ON bookings (promoter_id, event_date);
CREATE INDEX idx_bookings_venue ON bookings (venue_id) WHERE venue_id IS NOT NULL;

COMMENT ON TABLE bookings IS 'Reservas de fecha de un artista: opciones, confirmaciones y exclusividad territorial.';

CREATE TABLE booking_milestones (
    id           UUID         NOT NULL,
    booking_id   UUID         NOT NULL,
    type         VARCHAR(30)  NOT NULL,
    title        VARCHAR(255) NOT NULL,
    offset_days  INTEGER      NOT NULL,
    due_date     TIMESTAMPTZ  NOT NULL,
    status       VARCHAR(20)  NOT NULL,
    completed_at TIMESTAMPTZ,
    notes        TEXT,

    CONSTRAINT pk_booking_milestones PRIMARY KEY (id),
    CONSTRAINT fk_booking_milestones_booking FOREIGN KEY (booking_id) REFERENCES bookings (id) ON DELETE CASCADE,
    CONSTRAINT ck_booking_milestones_type CHECK (type IN (
        'PAYMENT', 'LICENSE', 'RIDER_SUBMISSION', 'MARKETING_CAMPAIGN', 'CUSTOM')),
    CONSTRAINT ck_booking_milestones_status CHECK (status IN ('PENDING', 'COMPLETED', 'SKIPPED'))
);

CREATE INDEX idx_booking_milestones_booking ON booking_milestones (booking_id);
CREATE INDEX idx_booking_milestones_due ON booking_milestones (due_date) WHERE status = 'PENDING';

COMMENT ON TABLE booking_milestones IS 'Hitos de una reserva: pagos, licencias, rider, campaña.';

CREATE TABLE booking_day_sheet_entries (
    id         UUID         NOT NULL,
    booking_id UUID         NOT NULL,
    entry_time TIME         NOT NULL,
    type       VARCHAR(20)  NOT NULL,
    label      VARCHAR(255) NOT NULL,
    notes      TEXT,
    sort_order INTEGER      NOT NULL DEFAULT 0,

    CONSTRAINT pk_booking_day_sheet_entries PRIMARY KEY (id),
    CONSTRAINT fk_booking_day_sheet_entries_booking FOREIGN KEY (booking_id) REFERENCES bookings (id) ON DELETE CASCADE,
    CONSTRAINT ck_booking_day_sheet_entries_type CHECK (type IN (
        'LOAD_IN', 'SOUNDCHECK', 'CATERING', 'DOORS', 'SUPPORT_SET', 'HEADLINE_SET', 'CURFEW', 'LOAD_OUT', 'CUSTOM'))
);

CREATE INDEX idx_booking_day_sheet_entries_booking ON booking_day_sheet_entries (booking_id);

COMMENT ON TABLE booking_day_sheet_entries IS 'Horario del día del concierto.';

-- ── Agenda (agenda) ─────────────────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE agenda_entries (
    id                      UUID         NOT NULL,
    promoter_id             UUID         NOT NULL,
    type                    VARCHAR(20)  NOT NULL,
    title                   VARCHAR(255) NOT NULL,
    description             TEXT,
    start_at                TIMESTAMPTZ,
    end_at                  TIMESTAMPTZ,
    all_day                 BOOLEAN      NOT NULL DEFAULT FALSE,
    completed               BOOLEAN      NOT NULL DEFAULT FALSE,
    is_cancelled            BOOLEAN      NOT NULL DEFAULT FALSE,
    color                   VARCHAR(7),
    label                   VARCHAR(100),
    linked_entity_type      VARCHAR(20),
    linked_entity_id        UUID,
    recurrence_frequency    VARCHAR(10),
    recurrence_interval     INTEGER,
    recurrence_count        INTEGER,
    recurrence_until        TIMESTAMPTZ,
    recurrence_by_day       VARCHAR(70),
    recurrence_by_month_day INTEGER,
    series_id               UUID,
    exception_date          TIMESTAMPTZ,
    reminder_minutes_before INTEGER,
    reminder_sent           BOOLEAN      NOT NULL DEFAULT FALSE,
    version                 BIGINT       NOT NULL DEFAULT 0,
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at              TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_agenda_entries PRIMARY KEY (id),
    CONSTRAINT fk_agenda_entries_series FOREIGN KEY (series_id) REFERENCES agenda_entries (id) ON DELETE CASCADE,
    CONSTRAINT ck_agenda_entries_type CHECK (type IN ('TASK', 'APPOINTMENT', 'REMINDER')),
    CONSTRAINT ck_agenda_entries_linked_entity_type CHECK (linked_entity_type IN ('EVENT', 'ARTIST', 'VENUE')),
    CONSTRAINT ck_agenda_entries_recurrence_frequency CHECK (recurrence_frequency IN ('DAILY', 'WEEKLY', 'MONTHLY')),
    CONSTRAINT ck_agenda_entries_recurrence_interval CHECK (recurrence_interval >= 1),
    CONSTRAINT ck_agenda_entries_recurrence_count CHECK (recurrence_count >= 1),
    CONSTRAINT ck_agenda_entries_recurrence_by_month_day CHECK (recurrence_by_month_day BETWEEN 1 AND 31),
    CONSTRAINT ck_agenda_entries_reminder_minutes_before CHECK (reminder_minutes_before >= 0)
);

CREATE INDEX idx_agenda_entries_promoter_start_at ON agenda_entries (promoter_id, start_at);
CREATE INDEX idx_agenda_entries_reminders ON agenda_entries (start_at) WHERE reminder_minutes_before IS NOT NULL AND NOT reminder_sent;
CREATE INDEX idx_agenda_entries_series ON agenda_entries (series_id) WHERE series_id IS NOT NULL;

COMMENT ON TABLE agenda_entries IS 'Tareas, citas y recordatorios. Las repeticiones cuelgan de su serie (series_id).';

CREATE TABLE calendar_sync_accounts (
    id                       UUID         NOT NULL,
    promoter_id              UUID         NOT NULL,
    provider                 VARCHAR(20)  NOT NULL,
    external_account_email   VARCHAR(300),
    access_token_ciphertext  TEXT,
    refresh_token_ciphertext TEXT,
    token_expiry             TIMESTAMPTZ,
    status                   VARCHAR(20)  NOT NULL,
    sync_token               TEXT,
    last_synced_at           TIMESTAMPTZ,
    last_error               TEXT,
    watch_channel_id         VARCHAR(255),
    watch_resource_id        VARCHAR(255),
    watch_expiry             TIMESTAMPTZ,
    ms_subscription_id       VARCHAR(255),
    ms_subscription_expiry   TIMESTAMPTZ,
    client_state_secret      VARCHAR(255) NOT NULL,
    syncing_until            TIMESTAMPTZ,
    version                  BIGINT       NOT NULL DEFAULT 0,
    created_at               TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at               TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_calendar_sync_accounts PRIMARY KEY (id),
    CONSTRAINT ck_calendar_sync_accounts_provider CHECK (provider IN ('GOOGLE', 'OUTLOOK')),
    CONSTRAINT ck_calendar_sync_accounts_status CHECK (status IN (
        'CONNECTED', 'DISCONNECTED', 'ERROR', 'TOKEN_EXPIRED'))
);

CREATE INDEX idx_calendar_sync_accounts_ms_subscription ON calendar_sync_accounts (ms_subscription_id) WHERE ms_subscription_id IS NOT NULL;
CREATE INDEX idx_calendar_sync_accounts_promoter_provider ON calendar_sync_accounts (promoter_id, provider);
CREATE INDEX idx_calendar_sync_accounts_watch_channel ON calendar_sync_accounts (watch_channel_id) WHERE watch_channel_id IS NOT NULL;
CREATE UNIQUE INDEX uq_calendar_sync_accounts_connected ON calendar_sync_accounts (promoter_id, provider) WHERE status = 'CONNECTED';

COMMENT ON TABLE calendar_sync_accounts IS 'Cuentas de Google Calendar y Outlook conectadas. Los tokens van cifrados.';

CREATE TABLE calendar_event_mappings (
    id                UUID         NOT NULL,
    sync_account_id   UUID         NOT NULL,
    local_entry_id    UUID         NOT NULL,
    local_type        VARCHAR(20)  NOT NULL,
    external_event_id VARCHAR(255) NOT NULL,
    external_etag     VARCHAR(255),
    last_pushed_at    TIMESTAMPTZ,
    last_pulled_at    TIMESTAMPTZ,

    CONSTRAINT pk_calendar_event_mappings PRIMARY KEY (id),
    CONSTRAINT uq_calendar_event_mappings_sync_account_local_entry_local_type UNIQUE (sync_account_id, local_entry_id, local_type),
    CONSTRAINT fk_calendar_event_mappings_sync_account FOREIGN KEY (sync_account_id) REFERENCES calendar_sync_accounts (id) ON DELETE CASCADE,
    CONSTRAINT ck_calendar_event_mappings_local_type CHECK (local_type IN ('AGENDA_ENTRY', 'BOOKING'))
);

CREATE INDEX idx_calendar_event_mappings_external ON calendar_event_mappings (sync_account_id, external_event_id);

COMMENT ON TABLE calendar_event_mappings IS 'Qué evento externo corresponde a cada entrada de la agenda o reserva.';

-- ── Riders (rider) ──────────────────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE technical_riders (
    id                           UUID          NOT NULL,
    artist_id                    UUID          NOT NULL,
    promoter_id                  UUID          NOT NULL,
    name                         VARCHAR(255)  NOT NULL,
    status                       VARCHAR(20)   NOT NULL DEFAULT 'DRAFT',
    sound_check_duration_minutes INTEGER,
    sound_check_notes            TEXT,
    stage_width_meters           NUMERIC(6, 2),
    stage_depth_meters           NUMERIC(6, 2),
    stage_min_height_meters      NUMERIC(6, 2),
    power_outlets                INTEGER,
    has_drum_riser               BOOLEAN       NOT NULL DEFAULT FALSE,
    stage_elements               JSONB,
    additional_notes             TEXT,
    share_token                  VARCHAR(36),
    hospitality_notes            TEXT,
    archived                     BOOLEAN       NOT NULL DEFAULT FALSE,
    version                      BIGINT        NOT NULL DEFAULT 0,
    created_at                   TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at                   TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_technical_riders PRIMARY KEY (id),
    CONSTRAINT uq_technical_riders_share_token UNIQUE (share_token),
    CONSTRAINT fk_technical_riders_artist FOREIGN KEY (artist_id) REFERENCES artists (id) ON DELETE CASCADE,
    CONSTRAINT fk_technical_riders_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE CASCADE,
    CONSTRAINT ck_technical_riders_status CHECK (status IN ('DRAFT', 'PUBLISHED')),
    CONSTRAINT ck_technical_riders_sound_check_duration_minutes CHECK (sound_check_duration_minutes >= 0),
    CONSTRAINT ck_technical_riders_stage_width_meters CHECK (stage_width_meters >= 0),
    CONSTRAINT ck_technical_riders_stage_depth_meters CHECK (stage_depth_meters >= 0),
    CONSTRAINT ck_technical_riders_stage_min_height_meters CHECK (stage_min_height_meters >= 0),
    CONSTRAINT ck_technical_riders_power_outlets CHECK (power_outlets >= 0)
);

CREATE INDEX idx_technical_riders_artist_updated ON technical_riders (artist_id, updated_at DESC, id DESC);
CREATE INDEX idx_technical_riders_promoter_updated ON technical_riders (promoter_id, updated_at DESC, id DESC);
CREATE INDEX idx_technical_riders_status ON technical_riders (status);

COMMENT ON TABLE technical_riders IS 'Riders de un artista: técnica y hospitalidad. El nombre es anterior a que reuniera las dos.';

CREATE TABLE technical_rider_line_items (
    id                         UUID         NOT NULL,
    rider_id                   UUID         NOT NULL,
    category                   VARCHAR(20)  NOT NULL,
    description                VARCHAR(255) NOT NULL,
    quantity                   INTEGER      NOT NULL DEFAULT 1,
    required                   BOOLEAN      NOT NULL DEFAULT TRUE,
    attributes                 JSONB,
    fulfillment_source         VARCHAR(20)  NOT NULL DEFAULT 'UNRESOLVED',
    equiv_requested_spec       VARCHAR(255),
    equiv_proposed_alternative VARCHAR(255),
    equiv_status               VARCHAR(20),
    equiv_proposed_by          VARCHAR(20),
    equiv_notes                TEXT,
    equiv_proposed_at          TIMESTAMPTZ,
    equiv_decided_at           TIMESTAMPTZ,
    notes                      TEXT,
    position                   INTEGER      NOT NULL DEFAULT 0,

    CONSTRAINT pk_technical_rider_line_items PRIMARY KEY (id),
    CONSTRAINT fk_technical_rider_line_items_rider FOREIGN KEY (rider_id) REFERENCES technical_riders (id) ON DELETE CASCADE,
    CONSTRAINT ck_technical_rider_line_items_category CHECK (category IN (
        'SOUND_PA', 'MICROPHONE', 'BACKLINE', 'LIGHTING', 'STAGE', 'CATERING', 'DRESSING_ROOM', 'DIET',
        'ACCOMMODATION', 'TRANSPORT', 'OTHER')),
    CONSTRAINT ck_technical_rider_line_items_fulfillment_source CHECK (fulfillment_source IN (
        'UNRESOLVED', 'VENUE_STOCK', 'RENTAL_EXTERNAL', 'ARTIST_PROVIDED')),
    CONSTRAINT ck_technical_rider_line_items_equiv_status CHECK (equiv_status IN ('PROPOSED', 'APPROVED', 'REJECTED')),
    CONSTRAINT ck_technical_rider_line_items_equiv_proposed_by CHECK (equiv_proposed_by IN (
        'PROMOTER', 'ARTIST_MANAGEMENT')),
    CONSTRAINT ck_technical_rider_line_items_quantity CHECK (quantity >= 0)
);

CREATE INDEX idx_technical_rider_line_items_rider ON technical_rider_line_items (rider_id);

COMMENT ON TABLE technical_rider_line_items IS 'Lo que pide un rider y, si se propone otra cosa, en qué punto está la sustitución.';

CREATE TABLE rider_staff (
    rider_id UUID         NOT NULL,
    role     VARCHAR(100) NOT NULL,
    name     VARCHAR(100) NOT NULL,
    position INTEGER      NOT NULL DEFAULT 0,

    CONSTRAINT fk_rider_staff_rider FOREIGN KEY (rider_id) REFERENCES technical_riders (id) ON DELETE CASCADE
);

CREATE INDEX idx_rider_staff_rider_id ON rider_staff (rider_id);

COMMENT ON TABLE rider_staff IS 'Personal técnico que pide un rider.';

CREATE TABLE event_rider_checklists (
    id            UUID        NOT NULL,
    event_id      UUID        NOT NULL,
    rider_id      UUID        NOT NULL,
    alert_sent_at TIMESTAMPTZ,
    version       BIGINT      NOT NULL DEFAULT 0,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_event_rider_checklists PRIMARY KEY (id),
    CONSTRAINT uq_event_rider_checklists_event UNIQUE (event_id),
    CONSTRAINT fk_event_rider_checklists_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE CASCADE,
    CONSTRAINT fk_event_rider_checklists_rider FOREIGN KEY (rider_id) REFERENCES technical_riders (id) ON DELETE RESTRICT
);

CREATE INDEX idx_event_rider_checklists_rider ON event_rider_checklists (rider_id);

COMMENT ON TABLE event_rider_checklists IS 'Lista de comprobación del rider de un concierto.';

CREATE TABLE checklist_entries (
    entry_id        UUID         NOT NULL,
    checklist_id    UUID         NOT NULL,
    category        VARCHAR(20)  NOT NULL,
    description     VARCHAR(255) NOT NULL,
    required        BOOLEAN      NOT NULL DEFAULT TRUE,
    confirmed       BOOLEAN      NOT NULL DEFAULT FALSE,
    confirmed_at    TIMESTAMPTZ,
    confirmed_notes TEXT,
    item_id         UUID,
    quantity        INTEGER      NOT NULL DEFAULT 1,
    position        INTEGER      NOT NULL DEFAULT 0,

    CONSTRAINT pk_checklist_entries PRIMARY KEY (entry_id),
    CONSTRAINT fk_checklist_entries_checklist FOREIGN KEY (checklist_id) REFERENCES event_rider_checklists (id) ON DELETE CASCADE,
    CONSTRAINT ck_checklist_entries_category CHECK (category IN (
        'SOUND_PA', 'MICROPHONE', 'BACKLINE', 'LIGHTING', 'STAGE', 'CATERING', 'DRESSING_ROOM', 'DIET',
        'ACCOMMODATION', 'TRANSPORT', 'OTHER')),
    CONSTRAINT ck_checklist_entries_quantity CHECK (quantity >= 0)
);

CREATE INDEX idx_checklist_entries_checklist_id ON checklist_entries (checklist_id);

COMMENT ON TABLE checklist_entries IS 'Cada punto que hay que confirmar de un rider.';

CREATE TABLE rider_alerts (
    id          UUID        NOT NULL,
    promoter_id UUID        NOT NULL,
    event_id    UUID        NOT NULL,
    rider_id    UUID        NOT NULL,
    message     TEXT        NOT NULL,
    read        BOOLEAN     NOT NULL DEFAULT FALSE,
    version     BIGINT      NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_rider_alerts PRIMARY KEY (id),
    CONSTRAINT fk_rider_alerts_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE CASCADE,
    CONSTRAINT fk_rider_alerts_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE CASCADE,
    CONSTRAINT fk_rider_alerts_rider FOREIGN KEY (rider_id) REFERENCES technical_riders (id) ON DELETE CASCADE
);

CREATE INDEX idx_rider_alerts_event ON rider_alerts (event_id);
CREATE INDEX idx_rider_alerts_promoter_id ON rider_alerts (promoter_id);
CREATE INDEX idx_rider_alerts_rider ON rider_alerts (rider_id);
CREATE INDEX idx_rider_alerts_unread ON rider_alerts (promoter_id, created_at DESC) WHERE NOT read;

COMMENT ON TABLE rider_alerts IS 'Avisos de riders sin confirmar.';

-- ── Giras (logistics) ───────────────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE crew_members (
    id            UUID         NOT NULL,
    promoter_id   UUID         NOT NULL,
    name          VARCHAR(100) NOT NULL,
    default_role  VARCHAR(100) NOT NULL,
    contact_phone VARCHAR(50),
    contact_email VARCHAR(255),
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    version       BIGINT       NOT NULL DEFAULT 0,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_crew_members PRIMARY KEY (id)
);

CREATE INDEX idx_crew_members_promoter_name ON crew_members (promoter_id, name, id);

COMMENT ON TABLE crew_members IS 'Equipo técnico de la promotora.';

CREATE TABLE crew_member_document (
    crew_member_id  UUID         NOT NULL,
    doc_type        VARCHAR(20)  NOT NULL,
    document_number VARCHAR(100) NOT NULL,
    issuing_country VARCHAR(100) NOT NULL,
    expiry_date     DATE,

    CONSTRAINT fk_crew_member_document_crew_member FOREIGN KEY (crew_member_id) REFERENCES crew_members (id) ON DELETE CASCADE,
    CONSTRAINT ck_crew_member_document_doc_type CHECK (doc_type IN (
        'NATIONAL_ID', 'PASSPORT', 'WORK_VISA', 'RESIDENCE_PERMIT'))
);

CREATE INDEX idx_crew_member_document_member ON crew_member_document (crew_member_id);

COMMENT ON TABLE crew_member_document IS 'Documentos de identidad y visados del equipo.';

CREATE TABLE tours (
    id          UUID         NOT NULL,
    promoter_id UUID         NOT NULL,
    artist_id   UUID         NOT NULL,
    name        VARCHAR(255) NOT NULL,
    start_date  DATE         NOT NULL,
    end_date    DATE         NOT NULL,
    status      VARCHAR(20)  NOT NULL,
    notes       TEXT,
    version     BIGINT       NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_tours PRIMARY KEY (id),
    CONSTRAINT ck_tours_status CHECK (status IN ('PLANNED', 'ACTIVE', 'COMPLETED', 'CANCELLED'))
);

CREATE INDEX idx_tours_artist ON tours (artist_id);
CREATE INDEX idx_tours_promoter_start ON tours (promoter_id, start_date DESC, id DESC);
CREATE INDEX idx_tours_promoter_status ON tours (promoter_id, status);

COMMENT ON TABLE tours IS 'Giras.';

CREATE TABLE tour_legs (
    tour_id        UUID         NOT NULL,
    booking_id     UUID         NOT NULL,
    sequence_order INTEGER      NOT NULL,
    show_date      DATE         NOT NULL,
    venue_name     VARCHAR(255) NOT NULL,
    venue_city     VARCHAR(100),

    CONSTRAINT fk_tour_legs_tour FOREIGN KEY (tour_id) REFERENCES tours (id) ON DELETE CASCADE
);

CREATE INDEX idx_tour_legs_tour ON tour_legs (tour_id);

COMMENT ON TABLE tour_legs IS 'Fechas de una gira, cada una con su reserva.';

CREATE TABLE tour_emergency_contacts (
    tour_id       UUID         NOT NULL,
    contact_name  VARCHAR(255) NOT NULL,
    contact_role  VARCHAR(100),
    contact_phone VARCHAR(50)  NOT NULL,
    contact_notes TEXT,
    position      INTEGER      NOT NULL DEFAULT 0,

    CONSTRAINT fk_tour_emergency_contacts_tour FOREIGN KEY (tour_id) REFERENCES tours (id) ON DELETE CASCADE
);

CREATE INDEX idx_tour_emergency_contacts_tour ON tour_emergency_contacts (tour_id);

COMMENT ON TABLE tour_emergency_contacts IS 'Contactos de emergencia de una gira.';

CREATE TABLE tour_points_of_interest (
    tour_id       UUID             NOT NULL,
    poi_name      VARCHAR(255)     NOT NULL,
    poi_category  VARCHAR(20)      NOT NULL,
    poi_address   VARCHAR(255),
    poi_latitude  DOUBLE PRECISION,
    poi_longitude DOUBLE PRECISION,
    poi_notes     TEXT,
    position      INTEGER          NOT NULL DEFAULT 0,

    CONSTRAINT fk_tour_points_of_interest_tour FOREIGN KEY (tour_id) REFERENCES tours (id) ON DELETE CASCADE,
    CONSTRAINT ck_tour_points_of_interest_poi_category CHECK (poi_category IN (
        'RESTAURANT', 'PHARMACY', 'HOSPITAL', 'LAUNDRY', 'OTHER'))
);

CREATE INDEX idx_tour_points_of_interest_tour ON tour_points_of_interest (tour_id);

COMMENT ON TABLE tour_points_of_interest IS 'Sitios útiles cerca de las paradas de una gira.';

-- ── Grupo que viaja (logistics) ─────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE travel_parties (
    id          UUID        NOT NULL,
    tour_id     UUID        NOT NULL,
    promoter_id UUID        NOT NULL,
    version     BIGINT      NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_travel_parties PRIMARY KEY (id),
    CONSTRAINT uq_travel_parties_tour UNIQUE (tour_id),
    CONSTRAINT fk_travel_parties_tour FOREIGN KEY (tour_id) REFERENCES tours (id) ON DELETE CASCADE
);

CREATE INDEX idx_travel_parties_promoter ON travel_parties (promoter_id);

COMMENT ON TABLE travel_parties IS 'Grupo de personas que viaja en una gira.';

CREATE TABLE travel_party_members (
    id                    UUID         NOT NULL,
    travel_party_id       UUID         NOT NULL,
    person_type           VARCHAR(20)  NOT NULL,
    person_id             UUID         NOT NULL,
    display_name          VARCHAR(255) NOT NULL,
    role                  VARCHAR(30)  NOT NULL,
    active                BOOLEAN      NOT NULL DEFAULT TRUE,
    preferred_room_type   VARCHAR(20),
    preferred_roommate_id UUID,
    position              INTEGER      NOT NULL DEFAULT 0,

    CONSTRAINT pk_travel_party_members PRIMARY KEY (id),
    CONSTRAINT fk_travel_party_members_travel_party FOREIGN KEY (travel_party_id) REFERENCES travel_parties (id) ON DELETE CASCADE,
    CONSTRAINT ck_travel_party_members_person_type CHECK (person_type IN ('BAND_MEMBER', 'CREW')),
    CONSTRAINT ck_travel_party_members_role CHECK (role IN (
        'MUSICIAN', 'TOUR_MANAGER', 'SOUND_ENGINEER', 'LIGHTING_TECH', 'BACKLINE_TECH', 'DRIVER', 'SECURITY',
        'MERCH', 'PHOTOGRAPHER', 'OTHER')),
    CONSTRAINT ck_travel_party_members_preferred_room_type CHECK (preferred_room_type IN ('SINGLE', 'DOUBLE', 'TWIN'))
);

CREATE INDEX idx_travel_party_members_party ON travel_party_members (travel_party_id);

COMMENT ON TABLE travel_party_members IS 'Quién viaja: componentes del grupo o equipo. person_type dice a qué tabla apunta person_id.';

CREATE TABLE travel_party_member_needs (
    member_id        UUID        NOT NULL,
    need_type        VARCHAR(20) NOT NULL,
    need_description TEXT        NOT NULL,
    position         INTEGER     NOT NULL DEFAULT 0,

    CONSTRAINT fk_travel_party_member_needs_member FOREIGN KEY (member_id) REFERENCES travel_party_members (id) ON DELETE CASCADE,
    CONSTRAINT ck_travel_party_member_needs_need_type CHECK (need_type IN (
        'DIETARY', 'MOBILITY', 'MEDICAL', 'DOCUMENT', 'OTHER'))
);

CREATE INDEX idx_travel_party_member_needs_member ON travel_party_member_needs (member_id);

COMMENT ON TABLE travel_party_member_needs IS 'Necesidades de quien viaja. Pueden ser datos de salud.';

CREATE TABLE travel_party_member_do_not_share (
    member_id       UUID NOT NULL,
    other_member_id UUID NOT NULL,

    CONSTRAINT fk_travel_party_member_do_not_share_member FOREIGN KEY (member_id) REFERENCES travel_party_members (id) ON DELETE CASCADE
);

CREATE INDEX idx_travel_party_member_do_not_share_member ON travel_party_member_do_not_share (member_id);

COMMENT ON TABLE travel_party_member_do_not_share IS 'Personas que no pueden compartir habitación.';

-- ── Trayectos y habitaciones (logistics) ────────────────────────────────────────────────────────────────────────────

CREATE TABLE itineraries (
    id          UUID        NOT NULL,
    tour_id     UUID        NOT NULL,
    promoter_id UUID        NOT NULL,
    version     BIGINT      NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_itineraries PRIMARY KEY (id),
    CONSTRAINT uq_itineraries_tour UNIQUE (tour_id),
    CONSTRAINT fk_itineraries_tour FOREIGN KEY (tour_id) REFERENCES tours (id) ON DELETE CASCADE
);

CREATE INDEX idx_itineraries_promoter ON itineraries (promoter_id);

COMMENT ON TABLE itineraries IS 'Itinerario de una gira.';

CREATE TABLE itinerary_segments (
    id                     UUID         NOT NULL,
    itinerary_id           UUID         NOT NULL,
    type                   VARCHAR(20)  NOT NULL,
    departure_at           TIMESTAMPTZ  NOT NULL,
    departure_location     VARCHAR(255) NOT NULL,
    arrival_at             TIMESTAMPTZ,
    arrival_location       VARCHAR(255) NOT NULL,
    carrier_or_operator    VARCHAR(255),
    segment_code           VARCHAR(50),
    confirmation_reference VARCHAR(100),
    seat_or_capacity_info  VARCHAR(255),
    voucher_url            VARCHAR(500),
    notes                  TEXT,

    CONSTRAINT pk_itinerary_segments PRIMARY KEY (id),
    CONSTRAINT fk_itinerary_segments_itinerary FOREIGN KEY (itinerary_id) REFERENCES itineraries (id) ON DELETE CASCADE,
    CONSTRAINT ck_itinerary_segments_type CHECK (type IN ('FLIGHT', 'TRAIN', 'GROUND_TRANSPORT'))
);

CREATE INDEX idx_itinerary_segments_itinerary ON itinerary_segments (itinerary_id);

COMMENT ON TABLE itinerary_segments IS 'Trayectos de un itinerario.';

CREATE TABLE itinerary_segment_travelers (
    segment_id  UUID NOT NULL,
    traveler_id UUID NOT NULL,

    CONSTRAINT fk_itinerary_segment_travelers_segment FOREIGN KEY (segment_id) REFERENCES itinerary_segments (id) ON DELETE CASCADE
);

CREATE INDEX idx_itinerary_segment_travelers_segment ON itinerary_segment_travelers (segment_id);

COMMENT ON TABLE itinerary_segment_travelers IS 'Quién va en cada trayecto.';

CREATE TABLE rooming_lists (
    id             UUID         NOT NULL,
    tour_id        UUID         NOT NULL,
    promoter_id    UUID         NOT NULL,
    hotel_name     VARCHAR(255) NOT NULL,
    hotel_address  VARCHAR(255),
    check_in_date  DATE         NOT NULL,
    check_out_date DATE         NOT NULL,
    version        BIGINT       NOT NULL DEFAULT 0,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_rooming_lists PRIMARY KEY (id),
    CONSTRAINT fk_rooming_lists_tour FOREIGN KEY (tour_id) REFERENCES tours (id) ON DELETE CASCADE
);

CREATE INDEX idx_rooming_lists_promoter ON rooming_lists (promoter_id);
CREATE INDEX idx_rooming_lists_tour_check_in ON rooming_lists (tour_id, check_in_date, id);

COMMENT ON TABLE rooming_lists IS 'Reserva de habitaciones de una gira en un hotel.';

CREATE TABLE rooming_list_allotments (
    rooming_list_id UUID           NOT NULL,
    room_type       VARCHAR(20)    NOT NULL,
    quantity        INTEGER        NOT NULL,
    cost_amount     NUMERIC(12, 2) NOT NULL,
    cost_currency   VARCHAR(3)     NOT NULL,
    position        INTEGER        NOT NULL DEFAULT 0,

    CONSTRAINT fk_rooming_list_allotments_rooming_list FOREIGN KEY (rooming_list_id) REFERENCES rooming_lists (id) ON DELETE CASCADE,
    CONSTRAINT ck_rooming_list_allotments_room_type CHECK (room_type IN ('SINGLE', 'DOUBLE', 'TWIN')),
    CONSTRAINT ck_rooming_list_allotments_quantity CHECK (quantity >= 0),
    CONSTRAINT ck_rooming_list_allotments_cost_amount CHECK (cost_amount >= 0)
);

CREATE INDEX idx_rooming_list_allotments_list ON rooming_list_allotments (rooming_list_id);

COMMENT ON TABLE rooming_list_allotments IS 'Habitaciones contratadas de cada tipo y su precio.';

CREATE TABLE room_assignments (
    id              UUID        NOT NULL,
    rooming_list_id UUID        NOT NULL,
    room_type       VARCHAR(20) NOT NULL,
    room_number     VARCHAR(20),
    position        INTEGER     NOT NULL DEFAULT 0,

    CONSTRAINT pk_room_assignments PRIMARY KEY (id),
    CONSTRAINT fk_room_assignments_rooming_list FOREIGN KEY (rooming_list_id) REFERENCES rooming_lists (id) ON DELETE CASCADE,
    CONSTRAINT ck_room_assignments_room_type CHECK (room_type IN ('SINGLE', 'DOUBLE', 'TWIN'))
);

CREATE INDEX idx_room_assignments_list ON room_assignments (rooming_list_id);

COMMENT ON TABLE room_assignments IS 'Habitaciones asignadas.';

CREATE TABLE room_assignment_occupants (
    assignment_id  UUID    NOT NULL,
    occupant_id    UUID    NOT NULL,
    occupant_order INTEGER NOT NULL,

    CONSTRAINT fk_room_assignment_occupants_assignment FOREIGN KEY (assignment_id) REFERENCES room_assignments (id) ON DELETE CASCADE
);

CREATE INDEX idx_room_assignment_occupants_assignment ON room_assignment_occupants (assignment_id);

COMMENT ON TABLE room_assignment_occupants IS 'Quién duerme en cada habitación.';

-- ── Proveedores (supplier) ──────────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE suppliers (
    id            UUID         NOT NULL,
    promoter_id   UUID         NOT NULL,
    name          VARCHAR(255) NOT NULL,
    contact_name  VARCHAR(150),
    contact_email VARCHAR(150),
    contact_phone VARCHAR(50),
    service_city  VARCHAR(150),
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    version       BIGINT       NOT NULL DEFAULT 0,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_suppliers PRIMARY KEY (id),
    CONSTRAINT fk_suppliers_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE CASCADE
);

CREATE INDEX idx_suppliers_promoter_name ON suppliers (promoter_id, name, id);

COMMENT ON TABLE suppliers IS 'Proveedores de una promotora.';

CREATE TABLE supplier_specialties (
    supplier_id UUID        NOT NULL,
    category    VARCHAR(20) NOT NULL,

    CONSTRAINT fk_supplier_specialties_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers (id) ON DELETE CASCADE,
    CONSTRAINT ck_supplier_specialties_category CHECK (category IN (
        'SOUND', 'LIGHTING', 'BACKLINE_RENTAL', 'STAGING', 'CATERING', 'ACCOMMODATION', 'TRANSPORT', 'SECURITY',
        'OTHER'))
);

CREATE INDEX idx_supplier_specialties_category ON supplier_specialties (category);
CREATE INDEX idx_supplier_specialties_supplier_id ON supplier_specialties (supplier_id);

COMMENT ON TABLE supplier_specialties IS 'A qué se dedica un proveedor.';

CREATE TABLE supplier_catalog_items (
    id                  UUID           NOT NULL,
    supplier_id         UUID           NOT NULL,
    category            VARCHAR(20)    NOT NULL,
    item_name           VARCHAR(255)   NOT NULL,
    unit_price_amount   NUMERIC(12, 2) NOT NULL,
    unit_price_currency VARCHAR(3)     NOT NULL,
    pricing_unit        VARCHAR(20)    NOT NULL,
    lead_time_days      INTEGER,
    active              BOOLEAN        NOT NULL DEFAULT TRUE,
    notes               TEXT,
    position            INTEGER        NOT NULL DEFAULT 0,

    CONSTRAINT pk_supplier_catalog_items PRIMARY KEY (id),
    CONSTRAINT fk_supplier_catalog_items_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers (id) ON DELETE CASCADE,
    CONSTRAINT ck_supplier_catalog_items_category CHECK (category IN (
        'SOUND', 'LIGHTING', 'BACKLINE_RENTAL', 'STAGING', 'CATERING', 'ACCOMMODATION', 'TRANSPORT', 'SECURITY',
        'OTHER')),
    CONSTRAINT ck_supplier_catalog_items_pricing_unit CHECK (pricing_unit IN (
        'FLAT', 'PER_DAY', 'PER_UNIT', 'PER_PERSON')),
    CONSTRAINT ck_supplier_catalog_items_unit_price_currency CHECK (unit_price_currency ~ '^[A-Z]{3}$'),
    CONSTRAINT ck_supplier_catalog_items_unit_price_amount CHECK (unit_price_amount >= 0),
    CONSTRAINT ck_supplier_catalog_items_lead_time_days CHECK (lead_time_days >= 0)
);

CREATE INDEX idx_supplier_catalog_items_supplier ON supplier_catalog_items (supplier_id);

COMMENT ON TABLE supplier_catalog_items IS 'Precios de un proveedor.';

-- ── Cotizaciones (quotation) ────────────────────────────────────────────────────────────────────────────────────────

CREATE TABLE event_quotes (
    id          UUID        NOT NULL,
    event_id    UUID        NOT NULL,
    promoter_id UUID        NOT NULL,
    currency    VARCHAR(3)  NOT NULL,
    status      VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    version     BIGINT      NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_event_quotes PRIMARY KEY (id),
    CONSTRAINT uq_event_quotes_event UNIQUE (event_id),
    CONSTRAINT fk_event_quotes_event FOREIGN KEY (event_id) REFERENCES events (id) ON DELETE CASCADE,
    CONSTRAINT fk_event_quotes_promoter FOREIGN KEY (promoter_id) REFERENCES promoters (id) ON DELETE CASCADE,
    CONSTRAINT ck_event_quotes_status CHECK (status IN ('DRAFT', 'CONFIRMED')),
    CONSTRAINT ck_event_quotes_currency CHECK (currency ~ '^[A-Z]{3}$')
);

CREATE INDEX idx_event_quotes_promoter_id ON event_quotes (promoter_id);

COMMENT ON TABLE event_quotes IS 'Cotización de lo que pide el rider de un concierto.';

CREATE TABLE quote_lines (
    id                 UUID           NOT NULL,
    quote_id           UUID           NOT NULL,
    rider_type         VARCHAR(20)    NOT NULL,
    rider_id           UUID           NOT NULL,
    line_item_id       UUID           NOT NULL,
    category           VARCHAR(20)    NOT NULL,
    description        VARCHAR(255)   NOT NULL,
    quantity           INTEGER        NOT NULL DEFAULT 1,
    fulfillment_source VARCHAR(20)    NOT NULL DEFAULT 'UNRESOLVED',
    supplier_id        UUID,
    catalog_item_id    UUID,
    unit_cost_amount   NUMERIC(12, 2),
    unit_cost_currency VARCHAR(3),
    position           INTEGER        NOT NULL DEFAULT 0,

    CONSTRAINT pk_quote_lines PRIMARY KEY (id),
    CONSTRAINT fk_quote_lines_quote FOREIGN KEY (quote_id) REFERENCES event_quotes (id) ON DELETE CASCADE,
    CONSTRAINT fk_quote_lines_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers (id) ON DELETE SET NULL,
    CONSTRAINT ck_quote_lines_rider_type CHECK (rider_type IN ('TECHNICAL', 'HOSPITALITY')),
    CONSTRAINT ck_quote_lines_category CHECK (category IN (
        'SOUND_PA', 'MICROPHONE', 'BACKLINE', 'LIGHTING', 'STAGE', 'CATERING', 'DRESSING_ROOM', 'DIET',
        'ACCOMMODATION', 'TRANSPORT', 'OTHER')),
    CONSTRAINT ck_quote_lines_fulfillment_source CHECK (fulfillment_source IN (
        'UNRESOLVED', 'VENUE_STOCK', 'RENTAL_EXTERNAL', 'ARTIST_PROVIDED')),
    CONSTRAINT ck_quote_lines_unit_cost CHECK ((unit_cost_amount IS NULL) = (unit_cost_currency IS NULL)),
    CONSTRAINT ck_quote_lines_quantity CHECK (quantity >= 0),
    CONSTRAINT ck_quote_lines_unit_cost_amount CHECK (unit_cost_amount >= 0)
);

CREATE INDEX idx_quote_lines_quote_id ON quote_lines (quote_id);
CREATE INDEX idx_quote_lines_supplier_id ON quote_lines (supplier_id);

COMMENT ON TABLE quote_lines IS 'Líneas de una cotización, con el proveedor y el precio elegidos.';
