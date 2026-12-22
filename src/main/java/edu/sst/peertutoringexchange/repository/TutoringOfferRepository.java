package edu.sst.peertutoringexchange.repository;

import edu.sst.peertutoringexchange.entity.TutoringOffer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TutoringOfferRepository extends JpaRepository<TutoringOffer, Long> {

    // Complete tag, case-insensitive, each listing returned once
    @Query("SELECT DISTINCT o FROM TutoringOffer o JOIN o.tags t WHERE LOWER(t) = LOWER(:tag)")
    List<TutoringOffer> findDistinctByTag(@Param("tag") String tag);

    // Listings of one owner (owner -> TutorProfile.id)
    List<TutoringOffer> findByOwner_Id(Long ownerId);
}