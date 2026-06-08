package com.education.rehberiz.repository;

import com.education.rehberiz.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

  // Kullanıcının dahil olduğu tüm mesajları getir
  // (gönderdiği veya aldığı)
  @Query("""
        SELECT m FROM Message m
        WHERE m.senderId = :userId
           OR m.receiverId = :userId
        ORDER BY m.timestamp ASC
    """)
  List<Message> findAllByUserId(@Param("userId") Long userId);

  // İki kullanıcı arasındaki konuşmayı getir
  // Gönderen A → Alan B  VEYA  Gönderen B → Alan A
  @Query("""
        SELECT m FROM Message m
        WHERE (m.senderId = :userId1 AND m.receiverId = :userId2)
           OR (m.senderId = :userId2 AND m.receiverId = :userId1)
        ORDER BY m.timestamp ASC
    """)
  List<Message> findConversation(
      @Param("userId1") Long userId1,
      @Param("userId2") Long userId2
  );

  // Belirli göndericiden gelen okunmamış mesajları getir
  // Contacts listesinde unread count için kullanılıyor
  List<Message> findBySenderIdAndReceiverIdAndReadFalse(
      Long senderId,
      Long receiverId
  );
}