package com.gresk.modules.rider.api;

import java.util.List;
import java.util.UUID;

/** Un rider y todo lo que pide, en su orden. */
public record RiderView(UUID id, List<Item> items) {

    public record Item(UUID id, RiderItemCategory category, String description, int quantity, FulfillmentSource fulfillmentSource) {}
}
