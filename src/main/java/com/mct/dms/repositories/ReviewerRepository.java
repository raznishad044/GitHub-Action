package com.mct.dms.repositories;

import com.mct.dms.entities.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewerRepository extends JpaRepository<Review, Long>{

     // Find all approvals for a specific document
     List<Review> findByDocumentId(Long documentId);

     // Fetch a specific review by document ID and reviewer ID
     Optional<Review> findByDocumentIdAndReviewerId(Long documentId, Long reviewerId);

}
