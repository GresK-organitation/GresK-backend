package com.gresk.modules.logistics.domain.model.valueobject;

public enum RoomType {
    SINGLE(1),
    DOUBLE(2),
    TWIN(2);

    private final int capacity;

    RoomType(int capacity) {
        this.capacity = capacity;
    }

    public int capacity() {
        return capacity;
    }
}
