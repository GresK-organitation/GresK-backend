package com.gresk.modules.logistics.infrastructure.web.mapper;

import com.gresk.modules.logistics.application.dto.RoomOccupancy;
import com.gresk.modules.logistics.domain.model.valueobject.RoomType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RoomingListWebMapperTest {

    @Test
    void csv_escapaComillasYFormulas() {
        String csv = new RoomingListWebMapper().toCsv(List.of(new RoomOccupancy(RoomType.TWIN, null, List.of("Ana \"La Voz\"", "Leo, Paz")),
                new RoomOccupancy(RoomType.SINGLE, "101", List.of("=HYPERLINK(1)"))));
        assertThat(csv.lines()).containsExactly("Room Type,Room Number,Occupant Count,Occupants",
                "TWIN,,2,\"Ana \"\"La Voz\"\"; Leo, Paz\"", "SINGLE,\"101\",1,\"'=HYPERLINK(1)\"");
    }
}
