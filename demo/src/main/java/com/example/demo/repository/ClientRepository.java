package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.entity.Client;

public interface ClientRepository extends JpaRepository<Client, Long> {

    boolean existsByEmailIgnoreCase(String email);

    @Query("""
            SELECT c FROM Client c
            WHERE LOWER(c.fullName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(c.email) LIKE LOWER(CONCAT('%', :search, '%'))
               OR c.phone LIKE CONCAT('%', :search, '%')
            """)
    List<Client> search(@Param("search") String search);

    long countByCreatedBy(Long createdBy);

    @Query("""
            SELECT c FROM Client c
            WHERE (c.createdBy = :createdBy)
              AND (LOWER(c.fullName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(c.email) LIKE LOWER(CONCAT('%', :search, '%'))
               OR c.phone LIKE CONCAT('%', :search, '%'))
            """)
    List<Client> searchByCreatedBy(@Param("search") String search, @Param("createdBy") Long createdBy);

    List<Client> findByCreatedBy(Long createdBy);
}
