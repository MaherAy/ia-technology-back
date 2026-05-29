// repositories/DomainRepository.java
package com.project.webProject.repositories;

import com.project.webProject.entities.Domain;
import com.project.webProject.entities.Publication;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DomainRepository extends JpaRepository<Domain, Long> {

    long count();
    Optional<Domain> findByName(String name);

    boolean existsByName(String name);

    @Query("SELECT d FROM Domain d LEFT JOIN FETCH d.researchers LEFT JOIN FETCH d.publications WHERE d.id = :id")
    Optional<Domain> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT d FROM Domain d WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Domain> searchByName(@Param("keyword") String keyword);

    List<Domain> findByDisplayedTrue();

}