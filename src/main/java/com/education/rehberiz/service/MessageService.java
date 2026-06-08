package com.education.rehberiz.service;

import com.education.rehberiz.dto.request.MessageRequest;
import com.education.rehberiz.dto.response.ContactResponse;
import com.education.rehberiz.dto.response.MessageResponse;
import com.education.rehberiz.entity.Message;
import com.education.rehberiz.entity.User;
import com.education.rehberiz.exception.ResourceNotFoundException;
import com.education.rehberiz.repository.MessageRepository;
import com.education.rehberiz.repository.UserRepository;
import com.education.rehberiz.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageService {

  private final MessageRepository messageRepository;
  private final UserRepository    userRepository;

  // ─────────────────────────────────────────
  // Mesajlaşılan kişileri getir
  // Her kişi için: son mesaj + okunmamış sayısı
  // ─────────────────────────────────────────
  public List<ContactResponse> getContacts() {
    Long currentUserId = SecurityUtils.getCurrentUserId();
    log.info("Kişiler getiriliyor: userId={}", currentUserId);

    // Kullanıcının dahil olduğu tüm mesajları al
    List<Message> allMessages = messageRepository.findAllByUserId(currentUserId);

    // Her kişi için en son mesajı tut
    // LinkedHashMap → sırayı korur
    Map<Long, Message> lastMessageByContact = new LinkedHashMap<>();
    for (Message msg : allMessages) {
      Long otherId = msg.getSenderId().equals(currentUserId)
          ? msg.getReceiverId()
          : msg.getSenderId();
      // Son mesaj → üzerine yaz (liste zaten zamana göre sıralı)
      lastMessageByContact.put(otherId, msg);
    }

    return lastMessageByContact.entrySet().stream().map(entry -> {
      Long otherId   = entry.getKey();
      Message lastMsg = entry.getValue();

      User other = userRepository.findById(otherId).orElse(null);

      // Bu kişiden gelen okunmamış mesaj sayısı
      long unreadCount = messageRepository
          .findBySenderIdAndReceiverIdAndReadFalse(otherId, currentUserId)
          .size();

      return ContactResponse.builder()
          .userId(otherId)
          .name(other != null ? other.getName() : "Bilinmiyor")
          // SON HATA BURADAYDI, DÜZELTİLDİ: Artık diğer kullanıcının Role entity'sinden ismi alıyoruz.
          .role((other != null && other.getRole() != null) ? other.getRole().getRoleName() : "")
          .avatarUrl(other != null ? other.getAvatarUrl() : null)
          .lastMessage(lastMsg.getContent())
          .unreadCount(unreadCount)
          .build();
    }).collect(Collectors.toList());
  }

  // ─────────────────────────────────────────
  // İki kullanıcı arasındaki konuşmayı getir
  // ─────────────────────────────────────────
  public List<MessageResponse> getConversation(Long otherUserId) {
    Long currentUserId = SecurityUtils.getCurrentUserId();
    log.info("Konuşma getiriliyor: userId={}, otherUserId={}", currentUserId, otherUserId);

    // Diğer kullanıcı var mı?
    userRepository.findById(otherUserId)
        .orElseThrow(() -> new ResourceNotFoundException(
            "Kullanıcı bulunamadı: id=" + otherUserId
        ));

    return messageRepository
        .findConversation(currentUserId, otherUserId)
        .stream()
        .map(this::toResponse)
        .collect(Collectors.toList());
  }

  // ─────────────────────────────────────────
  // Mesaj gönder
  // ─────────────────────────────────────────
  public MessageResponse sendMessage(MessageRequest req) {
    Long senderId = SecurityUtils.getCurrentUserId();
    log.info("Mesaj gönderiliyor: senderId={}, receiverId={}", senderId, req.getReceiverId());

    // Kendine mesaj göndermeye çalışıyor mu?
    if (senderId.equals(req.getReceiverId())) {
      throw new IllegalArgumentException("Kendinize mesaj gönderemezsiniz");
    }

    // Alıcı var mı?
    userRepository.findById(req.getReceiverId())
        .orElseThrow(() -> new ResourceNotFoundException(
            "Alıcı bulunamadı: id=" + req.getReceiverId()
        ));

    Message message = Message.builder()
        .senderId(senderId)
        .receiverId(req.getReceiverId())
        .content(req.getContent())
        .timestamp(LocalDateTime.now())
        .read(false)
        .build();

    Message saved = messageRepository.save(message);
    log.info("Mesaj gönderildi: id={}", saved.getId());

    return toResponse(saved);
  }

  // ─────────────────────────────────────────
  // Mesajları okundu işaretle
  // senderId'den gelen tüm mesajlar okundu sayılır
  // ─────────────────────────────────────────
  @Transactional
  public void markAsRead(Long senderId) {
    Long receiverId = SecurityUtils.getCurrentUserId();
    log.info("Mesajlar okundu işaretleniyor: senderId={}, receiverId={}", senderId, receiverId);

    List<Message> unreadMessages = messageRepository
        .findBySenderIdAndReceiverIdAndReadFalse(senderId, receiverId);

    unreadMessages.forEach(msg -> msg.setRead(true));
    messageRepository.saveAll(unreadMessages);

    log.info("{} mesaj okundu işaretlendi", unreadMessages.size());
  }

  // ─────────────────────────────────────────
  // Entity → Response dönüştürücü
  // ─────────────────────────────────────────
  private MessageResponse toResponse(Message m) {
    String senderName = userRepository.findById(m.getSenderId())
        .map(User::getName)
        .orElse("Bilinmiyor");
    String receiverName = userRepository.findById(m.getReceiverId())
        .map(User::getName)
        .orElse("Bilinmiyor");

    return MessageResponse.builder()
        .id(m.getId())
        .senderId(m.getSenderId())
        .senderName(senderName)
        .receiverId(m.getReceiverId())
        .receiverName(receiverName)
        .content(m.getContent())
        .timestamp(m.getTimestamp())
        .read(m.getRead())
        .build();
  }
}