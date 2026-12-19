package com.dorm.service;

import com.dorm.exception.ApiConflictException;
import com.dorm.exception.ApiNotFoundException;
import com.dorm.model.Building;
import com.dorm.model.Room;
import com.dorm.model.Student;
import com.dorm.repository.RoomRepository;
import com.dorm.repository.StudentRepository;
import com.dorm.web.dto.CreateRoomRequest;
import com.dorm.web.dto.RoomDto;
import com.dorm.web.dto.StudentDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class RoomService {

    private final RoomRepository repository;
    private final StudentRepository studentRepository;
    private final BuildingService buildingService;

    public RoomService(RoomRepository repository, StudentRepository studentRepository,
                       BuildingService buildingService) {
        this.repository = repository;
        this.studentRepository = studentRepository;
        this.buildingService = buildingService;
    }

    public List<RoomDto> findAll(Boolean free) {
        List<RoomDto> result = new ArrayList<>();
        for (Room room : repository.findAll()) {
            RoomDto dto = toDto(room);
            if (free == null || !free || dto.freeBeds() > 0) {
                result.add(dto);
            }
        }
        return result;
    }

    public RoomDto findById(Long id) {
        return toDto(getRoom(id));
    }

    public List<RoomDto> findByBuilding(Long buildingId) {
        buildingService.getBuilding(buildingId);
        List<RoomDto> result = new ArrayList<>();
        for (Room room : repository.findAllByBuildingId(buildingId)) {
            result.add(toDto(room));
        }
        return result;
    }

    public List<StudentDto> findStudents(Long roomId) {
        getRoom(roomId);
        List<StudentDto> result = new ArrayList<>();
        for (Student student : studentRepository.findAllByRoomId(roomId)) {
            result.add(new StudentDto(student.getId(), student.getName(), student.getUniversityId(),
                    student.getFaculty(), student.getRoom().getId()));
        }
        return result;
    }

    public RoomDto create(CreateRoomRequest request) {
        Building building = buildingService.getBuilding(request.buildingId());
        if (repository.existsByNumberIgnoreCase(request.number())) {
            throw new ApiConflictException("room number already exists: " + request.number());
        }
        Room room = new Room(request.number(), request.beds(), building);
        return toDto(repository.save(room));
    }

    public RoomDto update(Long id, CreateRoomRequest request) {
        Room room = getRoom(id);
        Building building = buildingService.getBuilding(request.buildingId());
        if (!room.getNumber().equalsIgnoreCase(request.number())
                && repository.existsByNumberIgnoreCaseAndIdNot(request.number(), id)) {
            throw new ApiConflictException("room number already exists: " + request.number());
        }
        long occupied = studentRepository.countByRoomId(id);
        if (request.beds() < occupied) {
            throw new ApiConflictException("beds cannot be less than the number of students in the room");
        }
        room.setNumber(request.number());
        room.setBeds(request.beds());
        room.setBuilding(building);
        return toDto(repository.save(room));
    }

    public void delete(Long id) {
        getRoom(id);
        if (studentRepository.existsByRoomId(id)) {
            throw new ApiConflictException("cannot delete room because students are assigned to it");
        }
        repository.deleteById(id);
    }

    public Room getRoom(Long id) {
        Optional<Room> room = repository.findById(id);
        if (room.isEmpty()) {
            throw new ApiNotFoundException("no room with id " + id);
        }
        return room.get();
    }

    private RoomDto toDto(Room room) {
        long occupied = studentRepository.countByRoomId(room.getId());
        long freeBeds = room.getBeds() - occupied;
        return new RoomDto(room.getId(), room.getNumber(), room.getBeds(), freeBeds, room.getBuilding().getId());
    }
}
