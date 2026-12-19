package com.dorm.web.dto;

public record RoomDto(Long id, String number, int beds, long freeBeds, Long buildingId) {
}
