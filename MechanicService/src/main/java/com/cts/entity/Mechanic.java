package com.cts.entity;

import com.cts.pojos.Auth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "mechanic")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Mechanic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; 

    @OneToOne
    @JoinColumn(name="auth_id", referencedColumnName = "id",unique = true)
    private Auth auth; 
    
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "center_id",nullable = true)
//    private ServiceCenter serviceCenter;

    private String name;
    private String expertise;
    private String skills;
    
    @Enumerated(EnumType.STRING)
    private Availability availability;

    @Enumerated(EnumType.STRING)
    private Rating rating;

    @Enumerated(EnumType.STRING)
    private VerificationStatus isVerified = VerificationStatus.no;

    @Enumerated(EnumType.STRING)
    private Status status = Status.active;

    private String address;

    @Column(length = 10)
    private String phone;

  
    public enum Availability { Available, Unavailable, On_Leave }
    public enum Rating { Excellent, Good, Average, Poor }
    public enum VerificationStatus { yes, no, rejected }
    public enum Status { active, inActive }

    
}