package com.dorm.repository;

import com.dorm.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Long> {
    boolean existsByNumberIgnoreCase(String number);
    boolean existsByNumberIgnoreCaseAndIdNot(String number, Long id);
    boolean existsByBuildingId(Long buildingId);
    long countByBuildingId(Long buildingId);
    List<Room> findAllByBuildingId(Long buildingId);
}
