// repositories/ResearcherRepository.java
package com.project.webProject.repositories;

import com.project.webProject.dtos.response.TopResearcherDTO;
import com.project.webProject.entities.Publication;
import com.project.webProject.entities.Researcher;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResearcherRepository extends JpaRepository<Researcher, Long> {

    @Query("SELECT r FROM Researcher r LEFT JOIN FETCH r.domains LEFT JOIN FETCH r.user WHERE r.id = :id")
    Optional<Researcher> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT r FROM Researcher r JOIN r.user u " +
            "WHERE LOWER(r.institution) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(r.position) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(r.bio) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(r.orcidId) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(u.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(CONCAT(u.firstName, ' ', u.lastName)) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Researcher> search(@Param("keyword") String keyword);

    @Query("SELECT r FROM Researcher r JOIN r.domains d WHERE d.name = :name")
    List<Researcher> findByDomain(@Param("name") String name);

    Optional<Researcher> findByUserId(Long userId);

    boolean existsByUserId(Long userId);

    long count();

    /**
     * Returns the top N researchers ranked by number of publications.
     * Uses the researcher ↔ publication ManyToMany join table.
     */
    @Query("""
        SELECT new com.project.webProject.dtos.response.TopResearcherDTO(
            r.id,
            CONCAT(u.firstName, ' ', u.lastName),
            (SELECT d.name FROM Domain d JOIN d.researchers dr WHERE dr.id = r.id ORDER BY d.id ASC LIMIT 1),
            COUNT(p.id)
        )
        FROM Researcher r
        JOIN r.user u
        JOIN r.publications p
        GROUP BY r.id, u.firstName, u.lastName
        ORDER BY COUNT(p.id) DESC
        """)
    List<TopResearcherDTO> findTopResearchers(Pageable pageable);

    List<Researcher> findByDisplayedTrue(Sort sort);

}