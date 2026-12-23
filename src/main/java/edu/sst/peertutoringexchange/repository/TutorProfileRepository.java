package edu.sst.peertutoringexchange.repository;

import edu.sst.peertutoringexchange.entity.TutorProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TutorProfileRepository extends JpaRepository<TutorProfile, Long> {

    // findAll(Pageable) -> Page<TutorProfile> is inherited from JpaRepository

    // Contact email check (case-insensitive)
    Optional<TutorProfile> findByEmailIgnoreCase(String email);

    // Complete tag, case-insensitive. DISTINCT + a matching count query keep the totals accurate.
    @Query(value = "SELECT DISTINCT p FROM TutorProfile p JOIN p.tags t WHERE LOWER(t) = LOWER(:tag)",
            countQuery = "SELECT COUNT(DISTINCT p) FROM TutorProfile p JOIN p.tags t WHERE LOWER(t) = LOWER(:tag)")
    Page<TutorProfile> findDistinctByTag(@Param("tag") String tag, Pageable pageable);
}