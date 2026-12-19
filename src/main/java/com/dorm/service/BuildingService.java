package com.dorm.service;

import com.dorm.exception.ApiConflictException;
import com.dorm.exception.ApiNotFoundException;
import com.dorm.model.Building;
import com.dorm.repository.BuildingRepository;
import com.dorm.repository.RoomRepository;
import com.dorm.web.dto.BuildingDto;
import com.dorm.web.dto.CreateBuildingRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class BuildingService {

    private final BuildingRepository repository;
    private final RoomRepository roomRepository;

    public BuildingService(BuildingRepository repository, RoomRepository roomRepository) {
        this.repository = repository;
        this.roomRepository = roomRepository;
    }

    public List<BuildingDto> findAll() {
        List<BuildingDto> result = new ArrayList<>();
        for (Building building : repository.findAll()) {
            result.add(toDto(building));
        }
        return result;
    }

    public BuildingDto findById(Long id) {
        return toDto(getBuilding(id));
    }

    public BuildingDto create(CreateBuildingRequest request) {
        Building building = new Building(request.name(), request.floors());
        return toDto(repository.save(building));
    }

    public BuildingDto update(Long id, CreateBuildingRequest request) {
        Building building = getBuilding(id);
        building.setName(request.name());
        building.setFloors(request.floors());
        return toDto(repository.save(building));
    }

    public void delete(Long id) {
        getBuilding(id);
        if (roomRepository.existsByBuildingId(id)) {
            throw new ApiConflictException("cannot delete building because it has rooms");
        }
        repository.deleteById(id);
    }

    public Building getBuilding(Long id) {
        Optional<Building> building = repository.findById(id);
        if (building.isEmpty()) {
            throw new ApiNotFoundException("no building with id " + id);
        }
        return building.get();
    }

    private BuildingDto toDto(Building building) {
        return new BuildingDto(building.getId(), building.getName(), building.getFloors());
    }
}
