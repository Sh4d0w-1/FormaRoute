package com.formaroute.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "formations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Formation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String intitule;
    
    @Column(nullable = false)
    private String domaine;
    
    @Column(nullable = false)
    private String niveau; // Ex: CAP, Bac Pro, Titre Pro, etc.
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "centre_id", nullable = false)
    private CentreFormation centre;
    
    @Column(nullable = false)
    private String modalite; // Présentiel, Distanciel, Hybride
    
    @Column(name = "pourcentage_distanciel")
    private Integer pourcentageDistanciel; // 0-100
    
    private String description;
    
    private String duree;
}

