package com.example.demo.repository;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.example.demo.entity.CaseStatus;
import com.example.demo.entity.LegalCase;

import jakarta.persistence.criteria.Predicate;

public interface CaseRepository extends JpaRepository<LegalCase, Long>, JpaSpecificationExecutor<LegalCase> {

    boolean existsByCaseNumberIgnoreCase(String caseNumber);

    long countByStatus(CaseStatus status);

    long countByStatusIn(List<CaseStatus> statuses);

    List<LegalCase> findTop5ByOrderByCreatedAtDesc();

    long countByCreatedBy(Long createdBy);

    long countByCreatedByAndStatus(Long createdBy, CaseStatus status);

    long countByCreatedByAndStatusIn(Long createdBy, List<CaseStatus> statuses);

    List<LegalCase> findTop5ByCreatedByOrderByIdDesc(Long createdBy);

    List<LegalCase> findTop5ByCreatedByOrderByCreatedAtDesc(Long createdBy);

    static Specification<LegalCase> withFilters(CaseStatus status, String caseType, Long lawyerId, Long clientId, Long createdBy) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (caseType != null && !caseType.isBlank()) {
                String pattern = "%" + caseType.toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("caseType")), pattern));
            }
            if (lawyerId != null) {
                predicates.add(cb.equal(root.get("lawyer").get("id"), lawyerId));
            }
            if (clientId != null) {
                predicates.add(cb.equal(root.get("client").get("id"), clientId));
            }
            if (createdBy != null) {
                predicates.add(cb.equal(root.get("createdBy"), createdBy));
            }

            query.orderBy(cb.desc(root.get("createdAt")));

            if (predicates.isEmpty()) {
                return cb.conjunction();
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
