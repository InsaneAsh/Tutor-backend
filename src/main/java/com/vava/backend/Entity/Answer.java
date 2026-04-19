package com.vava.backend.Entity;

import jakarta.persistence.*;

@Entity
@Table(name = "answers")
public class Answer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "test_attempt_id")
    private TestAttempt attempt;

    @ManyToOne
    private Question question;

    @ManyToOne
    private Option selectedOption;

    private boolean correct;
}
