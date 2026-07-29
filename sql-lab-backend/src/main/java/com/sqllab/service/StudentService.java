package com.sqllab.service;

import com.sqllab.dto.UserDto;
import com.sqllab.entity.AppUser;
import com.sqllab.entity.Batch;
import com.sqllab.entity.StudentProfile;
import com.sqllab.entity.UserRole;
import com.sqllab.exception.AppException;
import com.sqllab.repository.BatchRepository;
import com.sqllab.repository.StudentProfileRepository;
import com.sqllab.repository.UserRepository;
import com.sqllab.security.AuthContext;
import com.sqllab.security.PasswordUtil;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class StudentService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final BatchRepository batchRepository;

    public StudentService(UserRepository userRepository,
                          StudentProfileRepository studentProfileRepository,
                          BatchRepository batchRepository) {
        this.userRepository = userRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.batchRepository = batchRepository;
    }

    @Transactional
    @CacheEvict(value = "students", allEntries = true)
    public UserDto addStudent(String name, String email, String password, Long batchId, String rollNo) {
        AuthContext.requireInstructor();

        if (userRepository.existsByEmail(email)) {
            throw new AppException("User with email " + email + " already exists.");
        }

        Batch batch = null;
        if (batchId != null) {
            batch = batchRepository.findById(batchId)
                    .orElseThrow(() -> new AppException("Batch not found with id: " + batchId));
        }

        String hashedPw = PasswordUtil.hashPassword(password != null && !password.isBlank() ? password : "student123");
        AppUser user = new AppUser(name, email, hashedPw, UserRole.STUDENT);
        AppUser savedUser = userRepository.save(user);

        StudentProfile profile = new StudentProfile(savedUser, batch, rollNo);
        studentProfileRepository.save(profile);

        return mapToDto(profile);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "students", key = "#batchId != null ? #batchId : 'all'")
    public List<UserDto> getStudents(Long batchId) {
        return studentProfileRepository.findStudentsByBatchId(batchId).stream()
                .map(this::mapToDto)
                .toList();
    }

    @Transactional
    @CacheEvict(value = "students", allEntries = true)
    public UserDto reassignBatch(Long studentId, Long batchId) {
        AuthContext.requireInstructor();

        StudentProfile profile = studentProfileRepository.findById(studentId)
                .orElseThrow(() -> new AppException("Student profile not found for id: " + studentId));

        Batch batch = null;
        if (batchId != null) {
            batch = batchRepository.findById(batchId)
                    .orElseThrow(() -> new AppException("Batch not found with id: " + batchId));
        }

        profile.setBatch(batch);
        profile.setUpdatedAt(LocalDateTime.now());
        StudentProfile updated = studentProfileRepository.save(profile);

        return mapToDto(updated);
    }

    private UserDto mapToDto(StudentProfile sp) {
        UserDto dto = new UserDto();
        dto.setUserId(sp.getStudentId());
        dto.setName(sp.getUser().getName());
        dto.setEmail(sp.getUser().getEmail());
        dto.setRole(sp.getUser().getRole());
        dto.setRollNo(sp.getRollNo());
        dto.setPhone(sp.getPhone());
        if (sp.getBatch() != null) {
            dto.setBatchId(sp.getBatch().getBatchId());
            dto.setBatchName(sp.getBatch().getBatchName());
        }
        return dto;
    }
}
