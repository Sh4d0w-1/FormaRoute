package com.formaroute.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "aides_mobilite")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AideMobilite {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String nom;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(length = 500)
    private String url;
    
    @Column(nullable = false, length = 100)
    private String type; // Ex: "Pass Mobilité", "Aide Apprenti", "Dispositif Régional"
    
    @Column(length = 100)
    private String region; // Ex: "Normandie", "Basse-Normandie", "Haute-Normandie"
    
    @Column(nullable = false)
    private Boolean actif = true;
    
    @Column(name = "ordre_affichage")
    private Integer ordreAffichage = 0;
}

