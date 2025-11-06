package com.cts.entity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
    private int id; 

    @Column(nullable = false, unique = true)
    private int authId; 
    
    @Column(nullable = true)
    private int centerId;

    private String name;
    private String expertise;
    private String skills;
    
    @Enumerated(EnumType.STRING)
    private Availability availability;

    @Enumerated(EnumType.STRING)
    private Rating rating;

    @Enumerated(EnumType.STRING)
    private VerificationStatus isVerified = VerificationStatus.NO;

    @Enumerated(EnumType.STRING)
    private Status status = Status.ACTIVE;

    private String address;

    @Column(length = 10)
    private String phone;

  
    public enum Availability {
        AVAILABLE, UNAVAILABLE, ONLEAVE
    }

    public enum Rating {
        EXCELLENT, GOOD, AVERAGE, POOR
    }

    public enum VerificationStatus {
        YES, NO, REJECTED
    }

    public enum Status {
        ACTIVE, INACTIVE
    }


    
}