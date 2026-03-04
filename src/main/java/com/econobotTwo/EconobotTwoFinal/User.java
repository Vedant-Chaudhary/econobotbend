package com.econobotTwo.EconobotTwoFinal;

import jakarta.persistence.*;


@Entity
@Table(name = "users")
public class User {

    public User() {}

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private Integer role;


    //getters and setters
    public final class Roles {
        public static final int STUDENT = 1;
        public static final int TEACHER = 2;

        private Roles() {}
    }
    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getUsername() {
        return username;
    }

    public Integer getRole() {
        return role;
    }



    public void setEmail(String email) {
        this.email = email;
    }

    public void setId(Long id) {
        this.id = id;
    }



    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setRole(Integer role) {
        this.role = role;
    }
}
