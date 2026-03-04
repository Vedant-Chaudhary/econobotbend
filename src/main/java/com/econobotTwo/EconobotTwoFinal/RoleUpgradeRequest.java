package com.econobotTwo.EconobotTwoFinal;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

import java.time.LocalDateTime;

@Entity
public class RoleUpgradeRequest {

    @Id
    @GeneratedValue
    private Long id;

    private String userEmail;

    private int requestedRole; // always 2

    private String status; // PENDING | APPROVED | REJECTED

    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;
    private String reviewedBy;


    public Long getId() {return id;}
    public void setId(Long id) {this.id = id;}
    public String getUserEmail() {return userEmail;}
    public void setUserEmail(String userEmail) {this.userEmail = userEmail;}
    public int getRequestedRole() {return requestedRole;}
    public void setRequestedRole(int requestedRole) {this.requestedRole = requestedRole;}
    public String getStatus() {return status;}
    public void setStatus(String status) {this.status = status;}
    public LocalDateTime getCreatedAt() {return createdAt;}
    public void setCreatedAt(LocalDateTime createdAt) {this.createdAt = createdAt;}
    public LocalDateTime getReviewedAt() {return getReviewedAt();}
    public void setReviewedAt(LocalDateTime reviewedAt) {this.reviewedAt = reviewedAt;}
    public String getReviewedBy() {return reviewedBy;}
    public void setReviewedBy(String reviewedBy) {this.reviewedBy = reviewedBy;}

}

