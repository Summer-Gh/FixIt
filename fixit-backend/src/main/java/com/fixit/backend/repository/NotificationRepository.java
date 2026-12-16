package com.fixit.backend.repository;

import com.fixit.backend.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUtilisateur_IdUtilisateurOrderByDateCreationDesc(Long idUtilisateur);
}
