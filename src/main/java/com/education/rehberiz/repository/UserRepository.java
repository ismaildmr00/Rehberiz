package com.education.rehberiz.repository;

import com.education.rehberiz.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

  Optional<User> findByEmail(String email);

  // YENİ HALİ: User içindeki 'role' nesnesine gidip, onun içindeki 'roleName' alanına göre arar.
  // Örneğin service katmanında bunu çağırırken: userRepository.findAllByRoleRoleName("student"); şeklinde kullanabilirsin.
  List<User> findAllByRoleRoleName(String roleName);

  boolean existsByEmail(String email);
}