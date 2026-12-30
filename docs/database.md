# Base de datos

PostgreSQL 15. El esquema lo crea y lo cambia solo Flyway; Hibernate lo comprueba al arrancar (`ddl-auto: validate`) y no lo toca.
El porqué está en el [ADR-003](adr/ADR-003-flyway-migraciones.md).

## Migraciones

Están en `src/main/resources/db/migration`. El 2026-12-24 se consolidaron las 123 primeras en doce ficheros:

| Fichero | Contenido |
|---|---|
| `V1__platform.sql` | Plataforma técnica: lo que no pertenece a ningún módulo. |
| `V2__identity.sql` | Identidad: cuentas, sesiones y los dos perfiles que puede tener una cuenta. |
| `V3__venues_artists.sql` | Catálogo: salas y artistas. |
| `V4__events_tickets_reviews.sql` | Conciertos a la venta, entradas, reseñas y setlists. |
| `V5__fan_community.sql` | Comunidad del fan: seguidores, diario, listas, creadores y pasaporte. |
| `V6__discovery_musicdna.sql` | Descubrimiento de artistas, Bring Them y ADN musical. |
| `V7__crm_production.sql` | CRM de la promotora: producciones, reservas, agenda, riders, giras, proveedores y cotizaciones. |
| `V8__contracts.sql` | Contratos, sus versiones y registro, y las plantillas para redactarlos. |
| `V9__email.sql` | Bandeja de correo de la promotora y lo que la IA extrae de ella. Va antes que finanzas: un gasto puede venir de un adjunto. |
| `V10__finance.sql` | Finanzas: presupuesto, liquidaciones, pagos, facturas y gastos de producción. |
| `V11__trends.sql` | Tendencias: medios musicales y sus crónicas. |
| `V12__reference_data.sql` | Datos de referencia: cláusulas y modelos de contrato de fábrica, y ciudades del mapa |

Desde entonces:

| Fichero | Contenido |
|---|---|
| `V13__ticket_refunds.sql` | Entradas por devolver de un concierto cancelado |
| `V14__artist_rating_verified_only.sql` | La nota de los artistas, recalculada solo con reseñas verificadas |
| `V15__artist_spotify_per_promoter.sql` | El mismo perfil de Spotify, en la cartera de varias promotoras |
| `V16__gmail_label.sql` | La etiqueta de Gmail que marca qué correos se leen |
| `V17__event_ticket_vat.sql` | El IVA de la entrada |
| `V18__settlement_vat_and_percentage_base.sql` | Sobre qué taquilla va el porcentaje del artista y el IVA descontado |
| `V19__installments_replaced_by_settlement.sql` | Qué liquidación canceló cada plazo |

Son 127 tablas. Cada una tiene su descripción en la propia base de datos: `\d+` en `psql`, o el panel de pgAdmin.

### Cómo cambiar el esquema

1. Crea el fichero siguiente, `V<n>__descripcion.sql`. **El primero libre es V20.** Nunca edites uno ya subido: Flyway guarda la suma
   de cada fichero y no arranca si cambia.
2. Un fichero por cambio. Si hay que corregir datos para poder poner una restricción, van en el mismo, antes de ella.
3. Escribe la migración para una base con datos: una columna obligatoria necesita un valor para las filas que ya existen.
4. Ajusta la entidad y ejecuta `./mvnw -B verify`. `DatabaseSchemaIT` comprueba las normas de abajo.

### Normas

- **Nombres** en inglés, `snake_case` y tablas en plural. Restricciones e índices: `pk_<tabla>`, `fk_<tabla>_<referencia>`,
  `uq_<tabla>_<columnas>`, `ck_<tabla>_<regla>` e `idx_<tabla>_<columnas>`. Siempre con nombre: el código reconoce algunas por él, como
  `uq_tickets_user_event`.
- **Fechas:** los instantes, `TIMESTAMPTZ`. `DATE` y `TIME` solo para fechas y horas locales, como la de apertura de puertas.
- **Dinero:** `NUMERIC(…, 2)` y su moneda al lado. Nunca negativo, salvo donde tiene sentido.
- **Enums:** `VARCHAR` con un `CHECK` de sus valores. Al añadir un valor en Java hay que cambiar el `CHECK` en una migración.
- **`version BIGINT NOT NULL DEFAULT 0`** en las tablas cuya entidad lleva `@Version`.
- **Índices** en todas las claves foráneas y en lo que filtran los listados. Si la clave primaria o una única ya empieza por esa columna, no
  hace falta otro.
- **`COMMENT ON TABLE`** en cada tabla.
- **Una tabla es de un módulo.** Los demás usan su `api`; las lecturas cruzadas que hay están en [`modules`](modules/README.md).

## Datos de referencia, de ejemplo y de prueba

| Datos | Dónde | Quién los carga |
|---|---|---|
| **De referencia**, que la aplicación necesita | `db/migration/V12__reference_data.sql` | Todos los entornos |
| **De ejemplo**: 2 promotoras, 2 artistas y 5 conciertos | `db/seed-dev/R__demo_data.sql` | Solo el perfil `dev` |
| **De demo**: un GresK lleno, para enseñarlo | `scripts/demo` | [`reiniciar-demo.sh`](deployment.md#la-demo), en una base marcada como demo |
| **De prueba**: 2 promotoras | `src/test/resources/db/test-data` | Solo los tests |

Los de referencia se cambian con una migración nueva. Los de ejemplo se pueden editar: es una migración repetible, y Flyway la vuelve a
ejecutar cuando cambia, así que sus `INSERT` llevan `ON CONFLICT DO NOTHING`.

En ninguno hay contraseñas. El administrador lo crea `AdminAccountSeeder` con `ADMIN_EMAIL` y `ADMIN_PASSWORD`, **solo en el perfil `dev`**.
Con las promotoras de ejemplo no se puede entrar: registra una y apruébala con el administrador.

## Empezar de cero en local

Borra todos los datos de la base local. Con el backend parado y las variables de tu `.env`:

```bash
docker compose exec postgres sh -c 'dropdb -U "$POSTGRES_USER" --if-exists --force "$POSTGRES_DB" && createdb -U "$POSTGRES_USER" "$POSTGRES_DB"'
```

Al arrancar el backend, Flyway crea el esquema y los datos de ejemplo. Las fechas de los conciertos cuentan desde ese momento.

Para no perder la base actual, no la borres: crea otra con otro nombre y cambia `POSTGRES_DB` en el `.env`.

## Bases creadas antes de la consolidación

Una base con las migraciones antiguas **no arranca** con esta versión: Flyway ve un historial que no reconoce y se para sin tocar nada.
No uses `flyway repair`: cuadraría el historial, pero no el esquema.

### Local, sin conservar datos

Como en «Empezar de cero».

### Local, conservando los datos

`scripts/trasladar-base.sh` copia los datos a una base nueva. La antigua solo se lee. Necesita `psql`, `pg_dump` y `createdb`.

1. Haz una copia de seguridad: `pg_dump -Fc <base> > copia.dump`.
2. Lleva la base a la última migración antigua, la 122: arranca una vez el backend del commit `306c212f` y páralo.
3. Con el backend parado:

   ```bash
   PGHOST=localhost PGPORT=5432 PGUSER=<usuario> PGPASSWORD=<clave> scripts/trasladar-base.sh gresk_db gresk_nueva
   ```

4. Pon `POSTGRES_DB=gresk_nueva` en el `.env` y arranca la primera vez con `SPRING_FLYWAY_BASELINE_VERSION=12`, para que Flyway sepa que el
   esquema ya está creado.

El script para si algún dato no cumple el esquema nuevo, y compara el número de filas de cada tabla. No se copia lo que se quitó del esquema:
las tablas `hospitality_riders`, `hospitality_rider_line_items`, `signature_envelopes` y `contract_templates`, y cinco columnas sin uso.

### Render

**Borra todos los datos.** Solo si no hay nada que conservar:

1. Haz una copia de seguridad y descárgala.
2. Suspende el servicio del backend.
3. Crea una base PostgreSQL 15 nueva y cambia las variables de conexión del servicio. Es mejor que vaciar la actual: si algo falla, se
   vuelve a la anterior.
4. Comprueba que `SPRING_PROFILES_ACTIVE` es `prod`. Con `dev` se cargarían los datos de ejemplo.
5. Reactiva el servicio y espera a que `/actuator/health/liveness` responda 200.
6. Crea el administrador. En `prod` no se crea solo: registra una cuenta en la web y dale el rol:

   ```sql
   INSERT INTO account_roles (account_id, role) SELECT id, 'ADMIN' FROM accounts WHERE email = '<tu email>';
   ```

7. Cuando todo funcione, borra la base antigua.

Si hay datos que conservar, no sigas estos pasos. Baja una copia, haz el traslado en tu PostgreSQL local (el script necesita un superusuario y
Render no lo da) y sube el resultado a la base nueva con `pg_dump` y `pg_restore --no-owner`.

## Diagramas

Un diagrama por área, con las tablas y sus claves foráneas. Las tablas de otras áreas salen solo como referencia. Algunas columnas guardan el
id de otro módulo sin clave foránea (por ejemplo, en `bookings`, `tours` o `digital_passports`) y no se ven aquí.

### Plataforma (`V1`)

```mermaid
erDiagram
    shedlock
    event_publication
    share_links
```

### Identidad (`V2`)

```mermaid
erDiagram
    accounts ||--o{ account_roles : "account_id"
    accounts ||--o{ refresh_tokens : "account_id"
    accounts ||--o| users : "account_id"
    users ||--o{ user_genres : "user_id"
    users ||--o{ user_roles : "user_id"
    accounts ||--o| promoters : "account_id"
    promoters ||--o{ promoter_genres : "promoter_id"
```

### Salas y artistas (`V3`)

```mermaid
erDiagram
    promoters |o--o{ venues : "created_by_promoter_id"
    promoters ||--o{ promoter_venue_profiles : "promoter_id"
    venues ||--o{ promoter_venue_profiles : "venue_id"
    promoters ||--o{ artists : "promoter_id"
    artists ||--o{ artist_genres : "artist_id"
    artists ||--o{ artist_tags : "artist_id"
    artists ||--o{ artist_spotify_genres : "artist_id"
    artists ||--o| artist_explore_profile : "artist_id"
    artists ||--o{ artist_metrics_snapshot : "artist_id"
    artists ||--o{ artist_traction_snapshot : "artist_id"
    artist_traction_snapshot ||--o{ artist_traction_city_audience : "snapshot_id"
    artists ||--o{ epk_asset : "artist_id"
    promoters ||--o{ epk_asset : "promoter_id"
    epk_asset ||--o{ epk_asset_version : "epk_asset_id"
    epk_asset ||--o{ epk_share_link : "epk_asset_id"
    promoters ||--o{ epk_share_link : "promoter_id"
    artists ||--o{ roster_member : "artist_id"
    promoters ||--o{ roster_member : "promoter_id"
    artists ||--o{ band_member : "artist_id"
    promoters ||--o{ band_member : "promoter_id"
    band_member ||--o{ band_member_document : "band_member_id"
    artists ||--o{ document_expiry_alert : "artist_id"
    band_member ||--o{ document_expiry_alert : "band_member_id"
    promoters ||--o{ document_expiry_alert : "promoter_id"
```

### Conciertos, entradas y reseñas (`V4`)

```mermaid
erDiagram
    promoters ||--o{ events : "promoter_id"
    events ||--o{ event_genres : "event_id"
    artists ||--o{ event_artists : "artist_id"
    events ||--o{ event_artists : "event_id"
    events ||--o{ tickets : "event_id"
    users ||--o{ tickets : "user_id"
    events ||--o{ reviews : "event_id"
    tickets ||--o| reviews : "ticket_id"
    users ||--o{ reviews : "user_id"
    reviews ||--o{ review_likes : "review_id"
    users ||--o{ review_likes : "user_id"
    events ||--o| setlists : "event_id"
    users ||--o{ setlist_songs : "proposed_by"
    setlists ||--o{ setlist_songs : "setlist_id"
    setlist_songs ||--o{ setlist_song_upvotes : "song_id"
    users ||--o{ setlist_song_upvotes : "user_id"
```

### Comunidad del fan (`V5`)

```mermaid
erDiagram
    users ||--o{ user_follows : "followee_id"
    users ||--o{ user_follows : "follower_id"
    users ||--o{ follow_requests : "requester_id"
    users ||--o{ follow_requests : "target_id"
    users ||--o| user_privacy_settings : "user_id"
    artists |o--o{ journal_entries : "artist_id"
    events |o--o{ journal_entries : "event_id"
    users ||--o{ journal_entries : "user_id"
    journal_entries ||--o{ journal_entry_media : "entry_id"
    journal_entries ||--o{ journal_entry_reports : "entry_id"
    users ||--o{ journal_entry_reports : "reporter_id"
    users ||--o{ curated_lists : "owner_id"
    curated_lists ||--o{ curated_list_items : "list_id"
    curated_lists ||--o{ list_followers : "list_id"
    users ||--o{ list_followers : "user_id"
    accounts ||--o| tastemaker_profiles : "account_id"
    tastemaker_profiles ||--o{ tastemaker_followers : "tastemaker_id"
    users ||--o{ tastemaker_followers : "user_id"
    tastemaker_profiles ||--o{ recommendations : "tastemaker_id"
    recommendations ||--o{ recommendation_attributions : "recommendation_id"
    digital_passports
    passport_stamps
    cultural_badges
    early_access_configs
    early_access_redemptions
```

### Descubrimiento y ADN musical (`V6`)

```mermaid
erDiagram
    artists ||--o| artist_discovery_profile : "artist_id"
    user_artist_discovery ||--o{ user_artist_discovery_sources : "discovery_id"
    artists ||--o{ artist_demand_signals : "artist_id"
    geo_cities |o--o{ artist_demand_signals : "geo_city_id"
    users ||--o{ artist_demand_signals : "user_id"
    artists ||--o{ artist_city_demand_thresholds : "artist_id"
    users ||--o| user_music_dna : "user_id"
    users ||--o{ user_music_dna_history : "user_id"
    users ||--o{ music_dna_card : "user_id"
    music_dna_card ||--o{ music_dna_card_share_event : "card_id"
```

### Producción (`V7`)

```mermaid
erDiagram
    promoters ||--o{ shows : "promoter_id"
    shows ||--o{ show_log_entries : "show_id"
    bookings ||--o{ booking_milestones : "booking_id"
    bookings ||--o{ booking_day_sheet_entries : "booking_id"
    agenda_entries |o--o{ agenda_entries : "series_id"
    calendar_sync_accounts ||--o{ calendar_event_mappings : "sync_account_id"
    artists ||--o{ technical_riders : "artist_id"
    promoters ||--o{ technical_riders : "promoter_id"
    technical_riders ||--o{ technical_rider_line_items : "rider_id"
    technical_riders ||--o{ rider_staff : "rider_id"
    events ||--o| event_rider_checklists : "event_id"
    technical_riders ||--o{ event_rider_checklists : "rider_id"
    event_rider_checklists ||--o{ checklist_entries : "checklist_id"
    events ||--o{ rider_alerts : "event_id"
    promoters ||--o{ rider_alerts : "promoter_id"
    technical_riders ||--o{ rider_alerts : "rider_id"
    crew_members ||--o{ crew_member_document : "crew_member_id"
    tours ||--o{ tour_legs : "tour_id"
    tours ||--o{ tour_emergency_contacts : "tour_id"
    tours ||--o{ tour_points_of_interest : "tour_id"
    tours ||--o| travel_parties : "tour_id"
    travel_parties ||--o{ travel_party_members : "travel_party_id"
    travel_party_members ||--o{ travel_party_member_needs : "member_id"
    travel_party_members ||--o{ travel_party_member_do_not_share : "member_id"
    tours ||--o| itineraries : "tour_id"
    itineraries ||--o{ itinerary_segments : "itinerary_id"
    itinerary_segments ||--o{ itinerary_segment_travelers : "segment_id"
    tours ||--o{ rooming_lists : "tour_id"
    rooming_lists ||--o{ rooming_list_allotments : "rooming_list_id"
    rooming_lists ||--o{ room_assignments : "rooming_list_id"
    room_assignments ||--o{ room_assignment_occupants : "assignment_id"
    promoters ||--o{ suppliers : "promoter_id"
    suppliers ||--o{ supplier_specialties : "supplier_id"
    suppliers ||--o{ supplier_catalog_items : "supplier_id"
    events ||--o| event_quotes : "event_id"
    promoters ||--o{ event_quotes : "promoter_id"
    event_quotes ||--o{ quote_lines : "quote_id"
    suppliers |o--o{ quote_lines : "supplier_id"
```

### Contratos (`V8`)

```mermaid
erDiagram
    promoters ||--o{ contracts : "promoter_id"
    shows |o--o{ contracts : "show_id"
    contracts ||--o{ contract_versions : "contract_id"
    contracts ||--o{ contract_audit_trail : "contract_id"
    promoters |o--o{ clause_templates : "promoter_id"
    promoters |o--o{ contract_blueprints : "promoter_id"
    promoters ||--o| promoter_company_profiles : "promoter_id"
    promoters ||--o{ contract_logos : "promoter_id"
```

### Email (`V9`)

```mermaid
erDiagram
    promoters ||--o| promoter_gmail_tokens : "promoter_id"
    promoters ||--o{ ai_usage : "promoter_id"
    events |o--o{ email_messages : "event_id"
    promoters ||--o{ email_messages : "promoter_id"
    shows |o--o{ email_messages : "show_id"
    email_messages ||--o{ email_attachments : "email_id"
    promoters ||--o{ email_attachments : "promoter_id"
    email_messages ||--o{ email_entities : "email_id"
    email_messages ||--o{ email_draft_replies : "email_id"
    promoters ||--o{ email_draft_replies : "promoter_id"
    events ||--o{ email_rider_versions : "event_id"
    email_messages |o--o{ email_rider_versions : "source_email_id"
    email_messages |o--o{ thread_negotiations : "last_email_id"
    promoters ||--o{ thread_negotiations : "promoter_id"
```

### Finanzas (`V10`)

```mermaid
erDiagram
    promoters ||--o{ event_financial_plans : "promoter_id"
    event_financial_plans ||--o{ cost_lines : "plan_id"
    promoters ||--o{ settlement_agreements : "promoter_id"
    promoters ||--o{ settlements : "promoter_id"
    settlement_agreements ||--o{ settlements : "settlement_agreement_id"
    settlements |o--o{ payment_installments : "linked_settlement_id"
    settlements |o--o{ payment_installments : "replaced_by_settlement_id"
    promoters ||--o{ payment_installments : "promoter_id"
    promoters ||--o{ invoices : "promoter_id"
    invoices |o--o{ invoices : "rectified_invoice_id"
    promoters ||--o{ invoice_counters : "promoter_id"
    cost_lines ||--o{ supplier_invoices : "linked_cost_line_id"
    promoters ||--o{ supplier_invoices : "promoter_id"
    contracts |o--o{ production_expenses : "contract_id"
    email_attachments |o--o{ production_expenses : "email_attachment_id"
    promoters ||--o{ production_expenses : "promoter_id"
    shows ||--o{ production_expenses : "show_id"
```

### Tendencias (`V11`)

```mermaid
erDiagram
    feed_sources ||--o{ chronicles : "feed_source_id"
```

