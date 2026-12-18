package com.ecampus.api.repository;

import com.ecampus.api.entity.Notification;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Integer> {
    List<Notification> findByEtudiantIdOrderByDateCreationDesc(Integer etudiantId);
}
