package com.education.rehberiz.controller;

import com.education.rehberiz.dto.request.MessageRequest;
import com.education.rehberiz.dto.response.ContactResponse;
import com.education.rehberiz.dto.response.MessageResponse;
import com.education.rehberiz.service.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/messages")
@RequiredArgsConstructor
@Tag(name = "8. Messages", description = "Mesajlaşma sistemi")
public class MessageController {

  private final MessageService messageService;

  // ─────────────────────────────────────────
  // GET /api/v1/messages/contacts
  // Mesajlaşılan kişileri getir
  // Her kişi için son mesaj ve okunmamış sayısı
  // ─────────────────────────────────────────
  @GetMapping("/contacts")
  @Operation(
      summary = "Mesajlaşılan kişiler",
      description = "Her kişi için son mesaj ve okunmamış mesaj sayısı döner."
  )
  public ResponseEntity<List<ContactResponse>> getContacts() {
    log.info("GET /messages/contacts");
    return ResponseEntity.ok(messageService.getContacts());
  }

  // ─────────────────────────────────────────
  // GET /api/v1/messages/{userId}
  // İki kullanıcı arasındaki konuşmayı getir
  // ─────────────────────────────────────────
  @GetMapping("/{userId}")
  @Operation(
      summary = "Konuşmayı getir",
      description = "Mevcut kullanıcı ile {userId} arasındaki tüm mesajlar."
  )
  public ResponseEntity<List<MessageResponse>> getConversation(@PathVariable Long userId) {
    log.info("GET /messages/{}", userId);
    return ResponseEntity.ok(messageService.getConversation(userId));
  }

  // ─────────────────────────────────────────
  // POST /api/v1/messages
  // Mesaj gönder
  // ─────────────────────────────────────────
  @PostMapping
  @Operation(summary = "Mesaj gönder", description = "receiverId ve content ile mesaj gönderilir.")
  @ResponseStatus(HttpStatus.CREATED)
  public ResponseEntity<MessageResponse> sendMessage(
      @Valid @RequestBody MessageRequest req
  ) {
    log.info("POST /messages receiverId={}", req.getReceiverId());
    return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(messageService.sendMessage(req));
  }

  // ─────────────────────────────────────────
  // PUT /api/v1/messages/read/{senderId}
  // Mesajları okundu işaretle
  // senderId'den gelen tüm mesajlar okundu sayılır
  // ─────────────────────────────────────────
  @PutMapping("/read/{senderId}")
  @Operation(
      summary = "Mesajları okundu işaretle",
      description = "senderId'den gelen okunmamış tüm mesajlar okundu olarak işaretlenir."
  )
  public ResponseEntity<Void> markAsRead(@PathVariable Long senderId) {
    log.info("PUT /messages/read/{}", senderId);
    messageService.markAsRead(senderId);
    return ResponseEntity.ok().build();
  }
}