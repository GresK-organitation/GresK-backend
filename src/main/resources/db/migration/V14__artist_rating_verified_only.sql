-- La nota de un artista cuenta solo las reseñas de quien entró al concierto. Se recalculan las guardadas.
UPDATE artists a
SET    avg_rating = COALESCE((
           SELECT AVG(r.artist_rating)
           FROM   reviews r
           JOIN   event_artists ea ON ea.event_id = r.event_id
           WHERE  ea.artist_id = a.id
             AND  r.attendance_verification = 'TICKET_VERIFIED'), 0);
