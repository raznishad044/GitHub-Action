package com.mct.dms.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mct.dms.entities.EncryptedFileDetail;

@Repository
public interface EncryptedFileDetailRepository  extends JpaRepository<EncryptedFileDetail, Long>{
	
	Optional<EncryptedFileDetail> findByIdAndUserId(long encryptedId, long userId);
	
	@Query(value = "SELECT * FROM encrypted_file_detail WHERE user_id = :userId", nativeQuery = true)
	List<EncryptedFileDetail> findByUserId(@Param("userId") long userId);

	
	

}
