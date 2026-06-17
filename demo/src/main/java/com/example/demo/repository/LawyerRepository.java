package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.entity.Lawyer;

public interface LawyerRepository extends JpaRepository<Lawyer, Long> {

    boolean existsByEmailIgnoreCase(String email);

    @Query("""
            SELECT l FROM Lawyer l
            WHERE LOWER(l.specialization) LIKE LOWER(CONCAT('%', :specialization, '%'))
            """)
    List<Lawyer> findBySpecialization(@Param("specialization") String specialization);

    long countByCreatedBy(Long createdBy);

    @Query("""
            SELECT l FROM Lawyer l
            WHERE (l.createdBy = :createdBy)
              AND LOWER(l.specialization) LIKE LOWER(CONCAT('%', :specialization, '%'))
            """)
    List<Lawyer> findBySpecializationAndCreatedBy(@Param("specialization") String specialization, @Param("createdBy") Long createdBy);

    List<Lawyer> findByCreatedBy(Long createdBy);
}
