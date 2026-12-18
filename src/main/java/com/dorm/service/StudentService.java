package com.dorm.service;

import com.dorm.exception.ApiConflictException;
import com.dorm.exception.ApiNotFoundException;
import com.dorm.model.Room;
import com.dorm.model.Student;
import com.dorm.repository.StudentRepository;
import com.dorm.web.dto.CreateStudentRequest;
import com.dorm.web.dto.MoveStudentRequest;
import com.dorm.web.dto.StudentDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    private final StudentRepository repository;
    private final RoomService roomService;

    public StudentService(StudentRepository repository, RoomService roomService) {
        this.repository = repository;
        this.roomService = roomService;
    }

    public List<StudentDto> findAll() {
        List<StudentDto> result = new ArrayList<>();
        for (Student student : repository.findAll()) {
            result.add(toDto(student));
        }
        return result;
    }

    public StudentDto findById(Long id) {
        return toDto(getStudent(id));
    }

    public StudentDto create(CreateStudentRequest request) {
        Room room = roomService.getRoom(request.roomId());
        checkUniversityId(request.universityId(), null);
        checkRoomHasSpace(room);
        Student student = new Student(request.name(), request.universityId(), request.faculty(), room);
        return toDto(repository.save(student));
    }

    public StudentDto update(Long id, CreateStudentRequest request) {
        Student student = getStudent(id);
        Room newRoom = roomService.getRoom(request.roomId());
        checkUniversityId(request.universityId(), id);
        if (!student.getRoom().getId().equals(newRoom.getId())) {
            checkRoomHasSpace(newRoom);
        }
        student.setName(request.name());
        student.setUniversityId(request.universityId());
        student.setFaculty(request.faculty());
        student.setRoom(newRoom);
        return toDto(repository.save(student));
    }

    public StudentDto move(Long id, MoveStudentRequest request) {
        Student student = getStudent(id);
        Room newRoom = roomService.getRoom(request.roomId());
        if (student.getRoom().getId().equals(newRoom.getId())) {
            throw new ApiConflictException("student is already assigned to this room");
        }
        checkRoomHasSpace(newRoom);
        student.setRoom(newRoom);
        return toDto(repository.save(student));
    }

    public void delete(Long id) {
        getStudent(id);
        repository.deleteById(id);
    }

    private Student getStudent(Long id) {
        Optional<Student> student = repository.findById(id);
        if (student.isEmpty()) {
            throw new ApiNotFoundException("no student with id " + id);
        }
        return student.get();
    }

    private void checkUniversityId(String universityId, Long currentId) {
        boolean exists;
        if (currentId == null) {
            exists = repository.existsByUniversityId(universityId);
        } else {
            exists = repository.existsByUniversityIdAndIdNot(universityId, currentId);
        }
        if (exists) {
            throw new ApiConflictException("university id already exists: " + universityId);
        }
    }

    private void checkRoomHasSpace(Room room) {
        long occupied = repository.countByRoomId(room.getId());
        if (occupied >= room.getBeds()) {
            throw new ApiConflictException("room " + room.getNumber() + " has no free beds");
        }
    }

    private StudentDto toDto(Student student) {
        return new StudentDto(student.getId(), student.getName(), student.getUniversityId(),
                student.getFaculty(), student.getRoom().getId());
    }
}
