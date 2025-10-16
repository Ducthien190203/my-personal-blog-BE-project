package com.blog.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "about_fun_facts")
public class AboutFunFact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "about_id", nullable = false)
    private About about;

    @Column(name = "fact", columnDefinition = "TEXT", nullable = false)
    private String fact;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    public AboutFunFact(About about, String fact, int sortOrder) {
        this.about = about;
        this.fact = fact;
        this.sortOrder = sortOrder;
    }
}
