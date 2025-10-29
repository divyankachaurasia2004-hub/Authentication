package com.auth.model;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "otp_data")
public class OtpData {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id; // Primary key

    @Column(nullable = false)
    private String otp;

    @Column(nullable = false)
    private Instant expiry;

    @Column(nullable = false, unique = true)
    private String email; 
}
