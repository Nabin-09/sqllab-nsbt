package com.sqllab.service;

import com.sqllab.dto.AuthRequest;
import com.sqllab.dto.AuthResponse;
import com.sqllab.dto.UserDto;
import com.sqllab.entity.AppUser;
import com.sqllab.entity.InstructorProfile;
import com.sqllab.entity.StudentProfile;
import com.sqllab.entity.UserRole;
import com.sqllab.exception.AppException;
import com.sqllab.repository.InstructorProfileRepository;
import com.sqllab.repository.StudentProfileRepository;
import com.sqllab.repository.UserRepository;
import com.sqllab.security.PasswordUtil;
import com.sqllab.security.JwtUtil;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final InstructorProfileRepository instructorProfileRepository;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository,
                       StudentProfileRepository studentProfileRepository,
                       InstructorProfileRepository instructorProfileRepository,
                       JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.instructorProfileRepository = instructorProfileRepository;
        this.jwtUtil = jwtUtil;
    }

    @PostConstruct
    @Transactional
    public void seedInitialUsers() {
        // Seed default instructor if database has no users
        if (userRepository.count() == 0) {
            AppUser instructor = new AppUser("Prof. SQL Admin", "admin@sqllab.com", PasswordUtil.hashPassword("admin123"), UserRole.INSTRUCTOR);
            AppUser savedInstructor = userRepository.save(instructor);
            
            InstructorProfile profile = new InstructorProfile(savedInstructor, "Database Professor");
            instructorProfileRepository.save(profile);

            // Seed a sample student
            AppUser student = new AppUser("John Doe", "student@sqllab.com", PasswordUtil.hashPassword("student123"), UserRole.STUDENT);
            AppUser savedStudent = userRepository.save(student);
            
            StudentProfile sProfile = new StudentProfile(savedStudent, null, "STU-001");
            studentProfileRepository.save(sProfile);
        }
    }

    @Transactional
    public AuthResponse login(AuthRequest request) {
        AppUser user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AppException("Invalid email or password."));

        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new AppException("User account is deactivated.");
        }

        if (!PasswordUtil.verifyPassword(request.getPassword(), user.getPasswordHash())) {
            throw new AppException("Invalid email or password.");
        }

        String token = jwtUtil.generateToken(user.getUserId(), user.getEmail(), user.getRole());
        return new AuthResponse(token, user.getUserId(), user.getName(), user.getEmail(), user.getRole());
    }

    @Transactional(readOnly = true)
    public UserDto getUserProfile(Long userId) {
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException("User not found with id: " + userId));

        UserDto dto = new UserDto();
        dto.setUserId(user.getUserId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());

        if (user.getRole() == UserRole.STUDENT) {
            studentProfileRepository.findById(userId).ifPresent(sp -> {
                if (sp.getBatch() != null) {
                    dto.setBatchId(sp.getBatch().getBatchId());
                    dto.setBatchName(sp.getBatch().getBatchName());
                }
                dto.setRollNo(sp.getRollNo());
                dto.setPhone(sp.getPhone());
            });
        }
        return dto;
    }
}
