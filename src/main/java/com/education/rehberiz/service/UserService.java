package com.education.rehberiz.service;

import com.education.rehberiz.dto.request.CreateStudentRequest;
import com.education.rehberiz.dto.request.RegisterRequest;
import com.education.rehberiz.dto.request.UpdateProfileRequest;
import com.education.rehberiz.dto.response.UserResponse;
import com.education.rehberiz.entity.Role;
import com.education.rehberiz.entity.User;
import com.education.rehberiz.exception.BadRequestException;
import com.education.rehberiz.exception.ResourceNotFoundException;
import com.education.rehberiz.exception.UnauthorizedException;
import com.education.rehberiz.repository.UserRepository;
import com.education.rehberiz.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  // ─────────────────────────────────────────
  // Öğretmen kaydı
  // ─────────────────────────────────────────
  public UserResponse registerTeacher(RegisterRequest req) {
    log.info("Öğretmen kaydı başlatıldı: {}", req.getEmail());

    if (userRepository.existsByEmail(req.getEmail())) {
      throw new BadRequestException("Bu email zaten kayıtlı: " + req.getEmail());
    }

    if (!"1".equalsIgnoreCase(req.getRole()) && !"2".equalsIgnoreCase(req.getRole())) {
      throw new BadRequestException("Rol id '1' (teacher) veya '2' (student) olmalıdır");
    }

    Role userRole = Role.builder().id(Long.parseLong(req.getRole())).build();

    User user = User.builder()
        .name(req.getName())
        .email(req.getEmail())
        .passwordHash(passwordEncoder.encode(req.getPassword()))
        .role(userRole) // DÜZELTİLDİ
        .build();

    User savedUser = userRepository.save(user);
    log.info("Kullanıcı kaydedildi: id={}, role_id={}", savedUser.getId(), savedUser.getRole().getId()); // DÜZELTİLDİ

    return toResponse(savedUser);
  }

  // ─────────────────────────────────────────
  // Öğrenci oluştur — sadece öğretmen yapabilir
  // ─────────────────────────────────────────
  public UserResponse createStudent(CreateStudentRequest req) {
    log.info("Öğrenci oluşturma başlatıldı: {}", req.getEmail());

    if (userRepository.existsByEmail(req.getEmail())) {
      throw new BadRequestException("Bu email zaten kayıtlı: " + req.getEmail());
    }

    Role studentRole = Role.builder().id(2L).build();

    User user = User.builder()
        .name(req.getName())
        .email(req.getEmail())
        .passwordHash(passwordEncoder.encode(req.getPassword()))
        .role(studentRole) // DÜZELTİLDİ
        .goal(req.getGoal())
        .build();

    User savedUser = userRepository.save(user);
    log.info("Öğrenci oluşturuldu: id={}", savedUser.getId());

    return toResponse(savedUser);
  }

  // ─────────────────────────────────────────
  // Tüm öğrencileri getir — sadece öğretmen
  // ─────────────────────────────────────────
  public List<UserResponse> getAllStudents() {
    log.info("Tüm öğrenciler getiriliyor");

    // DÜZELTİLDİ: Artık repository'deki yeni metodu kullanıyoruz
    return userRepository.findAllByRoleRoleName("student")
        .stream()
        .map(this::toResponse)
        .collect(Collectors.toList());
  }

  // ─────────────────────────────────────────
  // Öğrenci detayı getir
  // ─────────────────────────────────────────
  public UserResponse getStudentById(Long id) {
    log.info("Öğrenci getiriliyor: id={}", id);

    if (SecurityUtils.isStudent() && !SecurityUtils.isCurrentUser(id)) {
      throw new UnauthorizedException("Sadece kendi bilgilerinize erişebilirsiniz");
    }

    User user = userRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı: id=" + id));

    return toResponse(user);
  }

  // ─────────────────────────────────────────
  // Profil güncelle
  // ─────────────────────────────────────────
  public UserResponse updateProfile(UpdateProfileRequest req) {
    Long currentUserId = SecurityUtils.getCurrentUserId();
    log.info("Profil güncelleniyor: userId={}", currentUserId);

    User user = userRepository.findById(currentUserId)
        .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı"));

    if (req.getName() != null && !req.getName().isBlank()) {
      user.setName(req.getName());
    }
    if (req.getGoal() != null) {
      user.setGoal(req.getGoal());
    }
    if (req.getAvatarUrl() != null) {
      user.setAvatarUrl(req.getAvatarUrl());
    }

    User updatedUser = userRepository.save(user);
    log.info("Profil güncellendi: userId={}", currentUserId);

    return toResponse(updatedUser);
  }

  public User findByEmail(String email) {
    return userRepository.findByEmail(email)
        .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı: " + email));
  }

  public User findById(Long id) {
    return userRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı: id=" + id));
  }

  // ─────────────────────────────────────────
  // Entity → Response dönüştürücü
  // ─────────────────────────────────────────
  public UserResponse toResponse(User user) {
    return UserResponse.builder()
        .id(user.getId())
        .name(user.getName())
        .email(user.getEmail())
        .role_id(user.getRole() != null ? user.getRole().getId().toString() : null) // DÜZELTİLDİ
        .goal(user.getGoal())
        .avatarUrl(user.getAvatarUrl())
        .createdAt(user.getCreatedAt())
        .build();
  }
}