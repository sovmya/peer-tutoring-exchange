package edu.sst.peertutoringexchange.repository;

import edu.sst.peertutoringexchange.entity.TutoringOffer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TutoringOfferRepository extends JpaRepository<TutoringOffer, Long> {

    // findAll(Pageable) -> Page<TutoringOffer> is inherited from JpaRepository

    // Complete tag, case-insensitive. DISTINCT + a matching count query keep the totals accurate.
    @Query(value = "SELECT DISTINCT o FROM TutoringOffer o JOIN o.tags t WHERE LOWER(t) = LOWER(:tag)",
            countQuery = "SELECT COUNT(DISTINCT o) FROM TutoringOffer o JOIN o.tags t WHERE LOWER(t) = LOWER(:tag)")
    Page<TutoringOffer> findDistinctByTag(@Param("tag") String tag, Pageable pageable);

    // Listings of one owner (owner -> TutorProfile.id)
    Page<TutoringOffer> findByOwner_Id(Long ownerId, Pageable pageable);
}