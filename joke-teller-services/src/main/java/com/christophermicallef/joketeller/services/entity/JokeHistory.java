package com.christophermicallef.joketeller.services.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Table(name = "jokes_history")
public class JokeHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private LocalDateTime created;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(nullable = false)
    private String joke;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private JokeAgentSource source;

    public JokeHistory() {
    }

    public JokeHistory(String joke) {
        this(joke, JokeAgentSource.CHATGPT);
    }

    public JokeHistory(String joke, JokeAgentSource source) {
        this.created = LocalDateTime.now();
        this.joke = joke;
        this.source = source;
    }

    public Integer getId() {
        return id;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public void setCreated(LocalDateTime created) {
        this.created = created;
    }

    public String getJoke() {
        return joke;
    }

    public void setJoke(String joke) {
        this.joke = joke;
    }

    public JokeAgentSource getSource() {
        return source;
    }

    public void setSource(JokeAgentSource source) {
        this.source = source;
    }
}
