package com.erp.placement_portal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "Placement")
@Getter
@Setter
@NoArgsConstructor
public class Placement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organisation", nullable = false)
    private Organisation organisation;

    @Column(name = "profile", nullable = false, length = 150)
    private String profile;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "intake", nullable = false)
    private Integer intake;

    @Column(name = "minimum_grade", precision = 4, scale = 2)
    private BigDecimal minimumGrade;
}
