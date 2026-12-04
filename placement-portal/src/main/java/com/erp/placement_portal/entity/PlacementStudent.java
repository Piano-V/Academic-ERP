package com.erp.placement_portal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "Placement_Student",
    uniqueConstraints = @UniqueConstraint(name = "uk_placement_student", columnNames = {"placement_id", "student_id"})
)
@Getter
@Setter
@NoArgsConstructor
public class PlacementStudent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "placement_id", nullable = false)
    private Placement placement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "cv_application", nullable = false, length = 500)
    private String cvApplication;

    @Column(name = "about", columnDefinition = "TEXT")
    private String about;

    @Column(name = "acceptance")
    private Boolean acceptance;

    @Column(name = "comments", columnDefinition = "TEXT")
    private String comments;

    @Column(name = "date", nullable = false)
    private LocalDateTime date;

    @PrePersist
    void onCreate() {
        if (date == null) {
            date = LocalDateTime.now();
        }
    }
}
