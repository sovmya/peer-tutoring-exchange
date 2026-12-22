package edu.sst.peertutoringexchange.repository;

import edu.sst.peertutoringexchange.entity.TutorProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TutorProfileRepository extends JpaRepository<TutorProfile, Long> {

    // Contact email check (case-insensitive)
    Optional<TutorProfile> findByEmailIgnoreCase(String email);

    // Complete tag, case-insensitive, each profile returned once
    @Query("SELECT DISTINCT p FROM TutorProfile p JOIN p.tags t WHERE LOWER(t) = LOWER(:tag)")
    List<TutorProfile> findDistinctByTag(@Param("tag") String tag);
}