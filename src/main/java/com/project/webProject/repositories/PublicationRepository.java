package com.project.webProject.repositories;

import com.project.webProject.entities.Publication;
import com.project.webProject.enums.PublicationStatus;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PublicationRepository extends JpaRepository<Publication, Long> {

    // Find by status
    List<Publication> findByStatus(PublicationStatus status);

    // Find by DOI
    Optional<Publication> findByDoi(String doi);

    // Find by title (contient ignore case)
    List<Publication> findByTitleContainingIgnoreCase(String title);

    // Find by researcher id
    List<Publication> findByResearchersId(Long researcherId);

    // Find by domain id
    List<Publication> findByDomainId(Long domainId);

    long count();

    // Last N publications ordered by creation date (for recent activity feed)
    List<Publication> findTop10ByOrderByCreatedAtDesc();

    // Publications updated recently (for "modified" activity events)
    @Query("SELECT p FROM Publication p WHERE p.updatedAt > p.createdAt ORDER BY p.updatedAt DESC")
    List<Publication> findRecentlyUpdated();

    // PUBLISHED publications that have an embedding vector (used for duplicate detection)
    @Query("SELECT p FROM Publication p WHERE p.status = :status AND p.embedding IS NOT NULL")
    List<Publication> findByStatusWithEmbedding(@Param("status") PublicationStatus status);

    // Used for duplicate detection: check against both PUBLISHED and PENDING_REVIEW
    List<Publication> findByStatusIn(List<PublicationStatus> statuses);

    List<Publication> findByDisplayedTrue(Sort sort);
}