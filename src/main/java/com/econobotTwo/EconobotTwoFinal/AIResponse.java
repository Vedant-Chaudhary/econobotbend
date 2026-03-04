package com.econobotTwo.EconobotTwoFinal;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ai_responses")
public class AIResponse {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(columnDefinition = "TEXT")
    private String prompt;

    @Column(columnDefinition = "TEXT")
    private String response;

    private LocalDateTime createdAt = LocalDateTime.now();

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public void setPrompt(String prompt){
        this.prompt = prompt;
    }
}
