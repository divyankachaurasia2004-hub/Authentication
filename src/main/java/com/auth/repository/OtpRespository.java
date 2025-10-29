package com.auth.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.auth.model.OtpData;

import jakarta.transaction.Transactional;
@Repository
public interface OtpRespository extends JpaRepository<OtpData, String> {

	 Optional<OtpData> findByEmail(String email);

	  @Transactional
	    @Modifying
	    @Query("DELETE FROM OtpData o WHERE o.email = :email")
	    void deleteByEmail(String email);
}
