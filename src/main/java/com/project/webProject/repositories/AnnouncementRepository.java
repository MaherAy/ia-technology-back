// repositories/AnnouncementRepository.java
package com.project.webProject.repositories;

import com.project.webProject.entities.Announcement;
import com.project.webProject.entities.Publication;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    // AJOUTE CETTE LIGNE ↓↓↓
    List<Announcement> findByOrderByCreatedAtDesc();

    // Récupérer toutes les annonces triées par date de création (plus récentes d'abord)
    @Query("SELECT a FROM Announcement a ORDER BY a.pinned DESC, a.createdAt DESC")
    List<Announcement> findAllOrderByPinnedAndDate();

    // Récupérer uniquement les annonces épinglées
    @Query("SELECT a FROM Announcement a WHERE a.pinned = true ORDER BY a.createdAt DESC")
    List<Announcement> findPinnedAnnouncements();

    // Récupérer les annonces non épinglées
    @Query("SELECT a FROM Announcement a WHERE a.pinned = false ORDER BY a.createdAt DESC")
    List<Announcement> findUnpinnedAnnouncements();

    // Rechercher par titre ou contenu
    @Query("SELECT a FROM Announcement a WHERE LOWER(a.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(a.content) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY a.createdAt DESC")
    List<Announcement> searchByTitleOrContent(@Param("keyword") String keyword);

    // Récupérer les dernières N annonces
    @Query(value = "SELECT * FROM announcements ORDER BY pinned DESC, created_at DESC LIMIT :limit",
            nativeQuery = true)
    List<Announcement> findLastNAnnouncements(@Param("limit") int limit);

    // Récupérer les annonces créées par un utilisateur spécifique
    @Query("SELECT a FROM Announcement a WHERE a.createdBy.id = :userId ORDER BY a.createdAt DESC")
    List<Announcement> findByCreatedByUserId(@Param("userId") Long userId);

    // Compter les annonces épinglées
    long countByPinned(boolean pinned);
    List<Announcement> findByPinnedTrueOrderByCreatedAtDesc();

    List<Announcement> findByDisplayedTrue(Sort sort);


}