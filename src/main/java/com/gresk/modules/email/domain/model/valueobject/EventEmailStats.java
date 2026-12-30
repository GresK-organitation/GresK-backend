package com.gresk.modules.email.domain.model.valueobject;

import java.time.Instant;
import java.util.Map;

/** Los correos de un evento, contados. {@code lastEmailAt} es null si no hay ninguno. */
public record EventEmailStats(int emailCount, Instant lastEmailAt, Map<EmailClassification, Integer> byClassification) {}
