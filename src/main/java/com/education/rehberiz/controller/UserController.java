package com.education.rehberiz.controller;

import com.education.rehberiz.dto.request.CreateStudentRequest;
import com.education.rehberiz.dto.request.UpdateProfileRequest;
import com.education.rehberiz.dto.response.UserResponse;
import com.education.rehberiz.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "2. Users", description = "Kullanıcı yönetimi")
public class UserController {

  private final UserService userService;

  // ─────────────────────────────────────────
  // GET /api/v1/users/students
  // Tüm öğrencileri getir — sadece öğretmen
  // ─────────────────────────────────────────
  @GetMapping("/students")
  @PreAuthorize("hasRole('TEACHER')")
  @Operation(summary = "Tüm öğrenciler", description = "Sadece öğretmen erişebilir.")
  public ResponseEntity<List<UserResponse>> getAllStudents() {
    log.info("GET /users/students");
    return ResponseEntity.ok(userService.getAllStudents());
  }

  // ─────────────────────────────────────────
  // GET /api/v1/users/students/{id}
  // Öğrenci detayı
  // Öğretmen → herkesi görebilir
  // Öğrenci  → sadece kendini görebilir
  // ─────────────────────────────────────────
  @GetMapping("/students/{id}")
  @Operation(summary = "Öğrenci detayı", description = "Öğretmen herkesi, öğrenci sadece kendini görebilir.")
  public ResponseEntity<UserResponse> getStudentById(@PathVariable Long id) {
    log.info("GET /users/students/{}", id);
    return ResponseEntity.ok(userService.getStudentById(id));
  }

  // ─────────────────────────────────────────
  // POST /api/v1/users/students
  // Yeni öğrenci oluştur — sadece öğretmen
  // ─────────────────────────────────────────
  @PostMapping("/students")
  @PreAuthorize("hasRole('TEACHER')")
  @Operation(summary = "Öğrenci oluştur", description = "Sadece öğretmen yeni öğrenci ekleyebilir.")
  @ResponseStatus(HttpStatus.CREATED)
  public ResponseEntity<UserResponse> createStudent(@Valid @RequestBody CreateStudentRequest req) {
    log.info("POST /users/students email={}", req.getEmail());
    return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(userService.createStudent(req));
  }

  // ─────────────────────────────────────────
  // PUT /api/v1/users/profile
  // Kendi profilini güncelle
  // ─────────────────────────────────────────
  @PutMapping("/profile")
  @Operation(summary = "Profil güncelle", description = "Kullanıcı kendi adını ve hedefini güncelleyebilir.")
  public ResponseEntity<UserResponse> updateProfile(@RequestBody UpdateProfileRequest req) {
    log.info("PUT /users/profile");
    return ResponseEntity.ok(userService.updateProfile(req));
  }
}