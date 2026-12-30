package com.gresk.modules.rider.domain.model;

import com.gresk.modules.rider.api.RiderItemCategory;
import com.gresk.modules.rider.domain.model.valueobject.LineItemRequest;
import com.gresk.modules.rider.domain.model.valueobject.RiderSheet;
import com.gresk.modules.rider.domain.model.valueobject.SoundCheck;
import com.gresk.modules.rider.domain.model.valueobject.StaffMember;
import com.gresk.modules.rider.domain.model.valueobject.StageDimensions;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Punto de partida para un rider según el tipo de concierto. */
@Getter
public enum RiderTemplate {

    ROCK_BAND("rock-band",
            new SoundCheck(45, "Prueba de sonido mínima 45 min sin público antes del show."),
            new StageDimensions(new BigDecimal("6"), new BigDecimal("4"), new BigDecimal("2"), 6, true),
            List.of(new StaffMember("Voz", "—"), new StaffMember("Guitarra", "—"), new StaffMember("Bajo", "—"), new StaffMember("Batería", "—")),
            List.of(
                    required(RiderItemCategory.CATERING, "Agua mineral en escenario (botellas)", 12),
                    required(RiderItemCategory.CATERING, "Comida caliente para banda y equipo", 1),
                    required(RiderItemCategory.DRESSING_ROOM, "Camerino privado con espejo y toallas", 1),
                    optional(RiderItemCategory.TRANSPORT, "Aparcamiento junto a la zona de carga", 1),
                    new LineItemRequest(RiderItemCategory.SOUND_PA, "Mesa FOH profesional", 1, true, Map.of("channels", "32", "monitorMixes", "6"),
                            "Line Array o sistema PA adecuado a la sala. Compresor/gate por canal."),
                    required(RiderItemCategory.BACKLINE, "Batería completa (bombo, caja, 2 toms, 2 platillos crash, ride, hi-hat)", 1),
                    required(RiderItemCategory.BACKLINE, "Amplificador de guitarra eléctrica 50W+", 1, "brand", "Fender/Marshall/Mesa Boogie"),
                    optional(RiderItemCategory.BACKLINE, "Amplificador de guitarra eléctrica 50W+ (segundo guitarrista)", 1),
                    required(RiderItemCategory.BACKLINE, "Amplificador de bajo 200W+ con cabina 4x10", 1, "brand", "Ampeg/Hartke/SWR"),
                    required(RiderItemCategory.MICROPHONE, "Micrófono vocal principal inalámbrico", 1, "brand", "Shure/Sennheiser", "model", "SM58"),
                    required(RiderItemCategory.MICROPHONE, "Micrófono vocal coros", 2, "brand", "Shure", "model", "SM58"))),

    DJ_SET("dj-set",
            new SoundCheck(20, "20 min de prueba de líneas y monitoraje antes del show."),
            new StageDimensions(new BigDecimal("2"), new BigDecimal("1.5"), new BigDecimal("2"), 4, false),
            List.of(),
            List.of(
                    required(RiderItemCategory.CATERING, "Agua y bebidas en cabina", 6),
                    optional(RiderItemCategory.TRANSPORT, "Traslado hotel - sala - hotel", 1),
                    optional(RiderItemCategory.ACCOMMODATION, "Habitación individual", 1),
                    required(RiderItemCategory.SOUND_PA, "Sistema PA adecuado a la sala + subwoofers", 1, "channels", "4", "monitorMixes", "1"),
                    required(RiderItemCategory.BACKLINE, "Mesa de mezclas DJ (Pioneer DJM-900 o similar)", 1, "brand", "Pioneer", "model", "DJM-900NXS2"),
                    required(RiderItemCategory.BACKLINE, "CDJ (Pioneer CDJ-2000NXS2 o similar)", 2, "brand", "Pioneer", "model", "CDJ-2000NXS2"),
                    required(RiderItemCategory.BACKLINE, "Monitor de escenario DJ (wedge)", 1))),

    ACOUSTIC_DUO("acoustic-duo",
            new SoundCheck(30, "30 min de prueba de sonido acústico."),
            new StageDimensions(new BigDecimal("3"), new BigDecimal("2"), new BigDecimal("2"), 2, false),
            List.of(),
            List.of(
                    required(RiderItemCategory.CATERING, "Agua mineral en escenario (botellas)", 4),
                    required(RiderItemCategory.DRESSING_ROOM, "Camerino o espacio privado", 1),
                    required(RiderItemCategory.SOUND_PA, "Sistema PA pequeño adecuado al venue", 1, "channels", "8", "monitorMixes", "2"),
                    required(RiderItemCategory.MICROPHONE, "Micrófono condensador para instrumentos acústicos", 2, "brand", "AKG/Neumann", "model", "C414"),
                    required(RiderItemCategory.MICROPHONE, "Micrófono vocal", 2, "brand", "Shure", "model", "SM58"),
                    optional(RiderItemCategory.SOUND_PA, "DI Box", 2)));

    private final String key;
    private final SoundCheck soundCheck;
    private final StageDimensions stageDimensions;
    private final List<StaffMember> staff;
    private final List<LineItemRequest> items;

    RiderTemplate(String key, SoundCheck soundCheck, StageDimensions stageDimensions, List<StaffMember> staff, List<LineItemRequest> items) {
        this.key = key;
        this.soundCheck = soundCheck;
        this.stageDimensions = stageDimensions;
        this.staff = staff;
        this.items = items;
    }

    /** Vacío si no hay ninguna que se llame así. */
    public static Optional<RiderTemplate> find(String key) {
        return Arrays.stream(values()).filter(template -> template.key.equalsIgnoreCase(key)).findFirst();
    }

    public RiderSheet sheet(String name) {
        return new RiderSheet(name, soundCheck, staff, stageDimensions, List.of(), null, null);
    }

    /** @param attributes nombre y valor, alternados */
    private static LineItemRequest required(RiderItemCategory category, String description, int quantity, String... attributes) {
        Map<String, String> details = new HashMap<>();
        for (int i = 0; i < attributes.length; i += 2) details.put(attributes[i], attributes[i + 1]);
        return new LineItemRequest(category, description, quantity, true, details, null);
    }

    private static LineItemRequest optional(RiderItemCategory category, String description, int quantity) {
        return new LineItemRequest(category, description, quantity, false, Map.of(), null);
    }
}
