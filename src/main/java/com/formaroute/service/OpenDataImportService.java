package com.formaroute.service;

import com.formaroute.model.CentreFormation;
import com.formaroute.model.Formation;
import com.formaroute.repository.CentreFormationRepository;
import com.formaroute.repository.FormationRepository;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service pour importer les données depuis l'Open Data Normandie en temps réel
 * 
 * Sources possibles :
 * - datanormandie.fr (portail Open Data de la Région Normandie)
 * - data.gouv.fr avec filtre Normandie
 * 
 * Format attendu : JSON avec structure records/fields (format CKAN/SIREN)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OpenDataImportService {
    
    private final RestTemplate restTemplate;
    private final CentreFormationRepository centreRepository;
    private final FormationRepository formationRepository;
    private final GeocodingService geocodingService;
    
    @Value("${opendata.api.url:}")
    private String openDataApiUrl;
    
    @Value("${opendata.api.enabled:false}")
    private boolean enabled;
    
    @Value("${opendata.api.format:ckan}")
    private String dataFormat; // ckan, siren, csv, json
    
    /**
     * Importe les données depuis un fichier local (JSON ou GeoJSON)
     * Spécialement adapté pour l'annuaire de l'éducation nationale
     * 
     * @param cheminFichier Chemin vers le fichier JSON ou GeoJSON
     * @return Résultat de l'import
     */
    @Transactional
    public ImportResult importerDepuisFichierLocal(String cheminFichier) {
        try {
            log.info("Début de l'import depuis le fichier local: {}", cheminFichier);
            
            File fichier = new File(cheminFichier);
            if (!fichier.exists()) {
                log.error("Fichier introuvable: {}", cheminFichier);
                return new ImportResult(0, 0, "Fichier introuvable: " + cheminFichier);
            }
            
            // Vérifier la taille du fichier
            long fileSize = fichier.length();
            log.info("Taille du fichier: {} bytes ({} MB)", fileSize, fileSize / (1024 * 1024));
            
            if (fileSize > 500 * 1024 * 1024) { // 500 MB
                log.warn("Fichier très volumineux ({} MB), l'import peut prendre du temps et nécessiter plus de mémoire", 
                        fileSize / (1024 * 1024));
            }
            
            String contenu;
            try {
                contenu = new String(Files.readAllBytes(Paths.get(cheminFichier)));
            } catch (OutOfMemoryError e) {
                log.error("Mémoire insuffisante pour charger le fichier. Taille: {} MB", fileSize / (1024 * 1024));
                return new ImportResult(0, 0, 
                        String.format("Fichier trop volumineux pour la mémoire disponible (%d MB). " +
                                "Essayez d'augmenter la mémoire JVM avec -Xmx2g", fileSize / (1024 * 1024)));
            }
            
            ObjectMapper mapper = new ObjectMapper();
            
            List<Map<String, Object>> records = new ArrayList<>();
            
            // Détecter le format (JSON array ou GeoJSON)
            Object jsonData = mapper.readValue(contenu, Object.class);
            
            if (jsonData instanceof List) {
                // Format JSON array simple
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> jsonArray = (List<Map<String, Object>>) jsonData;
                records = jsonArray;
            } else if (jsonData instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> jsonMap = (Map<String, Object>) jsonData;
                
                // Vérifier si c'est un GeoJSON
                if ("FeatureCollection".equals(jsonMap.get("type"))) {
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> features = (List<Map<String, Object>>) jsonMap.get("features");
                    if (features != null) {
                        // Extraire les propriétés de chaque feature
                        for (Map<String, Object> feature : features) {
                            @SuppressWarnings("unchecked")
                            Map<String, Object> properties = (Map<String, Object>) feature.get("properties");
                            if (properties != null) {
                                // Ajouter les coordonnées depuis geometry si disponibles
                                @SuppressWarnings("unchecked")
                                Map<String, Object> geometry = (Map<String, Object>) feature.get("geometry");
                                if (geometry != null && "Point".equals(geometry.get("type"))) {
                                    @SuppressWarnings("unchecked")
                                    List<Double> coordinates = (List<Double>) geometry.get("coordinates");
                                    if (coordinates != null && coordinates.size() >= 2) {
                                        properties.put("longitude", coordinates.get(0));
                                        properties.put("latitude", coordinates.get(1));
                                    }
                                }
                                records.add(properties);
                            }
                        }
                    }
                } else {
                    // Autre format Map, traiter comme un seul record
                    records.add(jsonMap);
                }
            }
            
            if (records.isEmpty()) {
                log.warn("Aucun enregistrement trouvé dans le fichier");
                return new ImportResult(0, 0, "Aucune donnée disponible dans le fichier");
            }
            
            log.info("{} enregistrements trouvés dans le fichier", records.size());
            
            int centresCrees = 0;
            int formationsCrees = 0;
            int etablissementsFiltres = 0;
            int erreurs = 0;
            
            // Traiter chaque enregistrement par batch pour éviter les problèmes de mémoire
            int batchSize = 100;
            int totalProcessed = 0;
            
            for (int i = 0; i < records.size(); i += batchSize) {
                int end = Math.min(i + batchSize, records.size());
                List<Map<String, Object>> batch = records.subList(i, end);
                
                log.info("Traitement du batch {}/{} ({} enregistrements)", 
                        (i / batchSize) + 1, (records.size() + batchSize - 1) / batchSize, batch.size());
                
                for (Map<String, Object> recordData : batch) {
                    try {
                // Filtrer les établissements pertinents (formations professionnelles, apprentissage, GRETA)
                if (!estEtablissementPertinent(recordData)) {
                    etablissementsFiltres++;
                    continue;
                }
                
                // Convertir en OpenDataRecord
                OpenDataRecord record = new OpenDataRecord();
                record.setDirectFields(recordData);
                
                OpenDataFields fields = record.getFields();
                if (fields == null) continue;
                
                // Créer ou récupérer le centre de formation
                CentreFormation centre = creerOuRecupererCentre(fields);
                if (centre == null) continue;
                
                if (centre.getId() == null) {
                    centre = centreRepository.save(centre);
                    centresCrees++;
                }
                
                // Stocker l'ID dans une variable finale pour l'utiliser dans le lambda
                final Long centreId = centre.getId();
                
                // Créer les formations basées sur les voies proposées
                List<Formation> formations = creerFormationsDepuisEtablissement(recordData, fields, centre);
                for (Formation formation : formations) {
                    if (formation != null) {
                        // Vérifier si la formation existe déjà
                        Optional<Formation> existing = formationRepository.findByIntituleContainingIgnoreCase(
                                formation.getIntitule())
                                .stream()
                                .filter(f -> f.getCentre().getId().equals(centreId))
                                .findFirst();
                        
                        if (existing.isEmpty()) {
                            formationRepository.save(formation);
                            formationsCrees++;
                        }
                    } catch (Exception e) {
                        erreurs++;
                        log.warn("Erreur lors du traitement d'un enregistrement (ignoré): {}", e.getMessage());
                        // Continuer avec le suivant
                    }
                }
                
                totalProcessed += batch.size();
                if (totalProcessed % 1000 == 0) {
                    log.info("Progression: {} enregistrements traités, {} centres créés, {} formations créées", 
                            totalProcessed, centresCrees, formationsCrees);
                }
            }
            
            log.info("Import terminé: {} centres créés, {} formations créées ({} établissements filtrés, {} erreurs)", 
                    centresCrees, formationsCrees, etablissementsFiltres, erreurs);
            return new ImportResult(centresCrees, formationsCrees, 
                    String.format("Import terminé: %d centres, %d formations (%d établissements filtrés, %d erreurs)", 
                            centresCrees, formationsCrees, etablissementsFiltres, erreurs));
            
        } catch (IOException e) {
            log.error("Erreur lors de la lecture du fichier: {}", e.getMessage(), e);
            return new ImportResult(0, 0, "Erreur de lecture fichier: " + e.getMessage());
        } catch (Exception e) {
            log.error("Erreur lors de l'import depuis fichier local: {}", e.getMessage(), e);
            return new ImportResult(0, 0, "Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Vérifie si un établissement est pertinent pour l'import
     * (formations professionnelles, apprentissage, GRETA, etc.)
     */
    private boolean estEtablissementPertinent(Map<String, Object> record) {
        // Vérifier les champs de l'annuaire de l'éducation
        Object voiePro = record.get("voie_professionnelle");
        Object apprentissage = record.get("apprentissage");
        Object greta = record.get("greta");
        Object typeEtablissement = record.get("type_etablissement");
        
        // Inclure si :
        // - Voie professionnelle proposée
        // - Apprentissage proposé
        // - GRETA (formation continue)
        // - CFA, Lycée professionnel, etc.
        if (voiePro != null && (voiePro.toString().equalsIgnoreCase("Oui") || 
                                voiePro.toString().equals("1") || 
                                Boolean.TRUE.equals(voiePro))) {
            return true;
        }
        
        if (apprentissage != null && (apprentissage.toString().equalsIgnoreCase("Oui") || 
                                      apprentissage.toString().equals("1") || 
                                      Boolean.TRUE.equals(apprentissage))) {
            return true;
        }
        
        if (greta != null && (greta.toString().equalsIgnoreCase("Oui") || 
                              greta.toString().equals("1") || 
                              Boolean.TRUE.equals(greta))) {
            return true;
        }
        
        // Filtrer par type d'établissement
        if (typeEtablissement != null) {
            String type = typeEtablissement.toString().toLowerCase();
            if (type.contains("cfa") || type.contains("lycée professionnel") || 
                type.contains("lycee professionnel") || type.contains("lycée des métiers") ||
                type.contains("lycee des metiers") || type.contains("centre de formation")) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Crée des formations à partir des informations d'un établissement
     */
    private List<Formation> creerFormationsDepuisEtablissement(
            Map<String, Object> recordData, OpenDataFields fields, CentreFormation centre) {
        
        List<Formation> formations = new ArrayList<>();
        
        String nomEtablissement = fields.getNomCentre();
        String typeEtablissement = getStringValue(recordData, "type_etablissement");
        
        // Créer une formation générique basée sur le type d'établissement
        if (nomEtablissement != null && !nomEtablissement.isEmpty()) {
            Formation formation = new Formation();
            
            // Intitulé basé sur le type d'établissement
            if (typeEtablissement != null) {
                formation.setIntitule("Formation professionnelle - " + typeEtablissement);
            } else {
                formation.setIntitule("Formation professionnelle - " + nomEtablissement);
            }
            
            // Domaine basé sur le type d'établissement ou par défaut
            formation.setDomaine(determinerDomaine(typeEtablissement, recordData));
            
            // Niveau : déterminer depuis les voies proposées
            formation.setNiveau(determinerNiveau(recordData));
            
            formation.setCentre(centre);
            formation.setModalite("Présentiel"); // Par défaut
            
            // Description
            StringBuilder description = new StringBuilder();
            if (typeEtablissement != null) {
                description.append("Établissement: ").append(typeEtablissement).append(". ");
            }
            if (getStringValue(recordData, "voie_professionnelle") != null) {
                description.append("Voie professionnelle proposée. ");
            }
            if (getStringValue(recordData, "apprentissage") != null) {
                description.append("Formation en apprentissage disponible. ");
            }
            if (getStringValue(recordData, "greta") != null) {
                description.append("Formation continue (GRETA) disponible. ");
            }
            formation.setDescription(description.toString().trim());
            
            formations.add(formation);
        }
        
        return formations;
    }
    
    /**
     * Détermine le domaine d'activité depuis le type d'établissement
     */
    private String determinerDomaine(String typeEtablissement, Map<String, Object> record) {
        if (typeEtablissement == null) {
            return "Formation professionnelle";
        }
        
        String type = typeEtablissement.toLowerCase();
        if (type.contains("hôtel") || type.contains("hotel") || type.contains("restaurant") || 
            type.contains("cuisine") || type.contains("boulangerie") || type.contains("pâtisserie")) {
            return "Restaurant - Hôtellerie";
        } else if (type.contains("mécanique") || type.contains("mecanique") || type.contains("automobile")) {
            return "Mécanique";
        } else if (type.contains("électricité") || type.contains("electricite") || type.contains("électricien")) {
            return "Électricité";
        } else if (type.contains("coiffure") || type.contains("esthétique") || type.contains("esthetique")) {
            return "Coiffure - Esthétique";
        } else if (type.contains("bâtiment") || type.contains("batiment") || type.contains("construction")) {
            return "Bâtiment - Construction";
        } else if (type.contains("commerce") || type.contains("vente")) {
            return "Commerce - Vente";
        } else if (type.contains("informatique") || type.contains("numérique") || type.contains("numerique")) {
            return "Informatique - Numérique";
        }
        
        return "Formation professionnelle";
    }
    
    /**
     * Détermine le niveau de formation
     */
    private String determinerNiveau(Map<String, Object> record) {
        // Par défaut, on ne peut pas déterminer précisément depuis l'annuaire
        // On pourrait utiliser d'autres champs si disponibles
        return "Formation professionnelle";
    }
    
    /**
     * Récupère une valeur String depuis une Map avec plusieurs clés possibles
     */
    private String getStringValue(Map<String, Object> map, String... keys) {
        for (String key : keys) {
            Object value = map.get(key);
            if (value != null) {
                return value.toString();
            }
        }
        return null;
    }
    
    /**
     * Importe les données depuis l'Open Data
     * 
     * @return Nombre de formations importées
     */
    @Transactional
    public ImportResult importerDonnees() {
        if (!enabled || openDataApiUrl == null || openDataApiUrl.isEmpty()) {
            log.warn("Import Open Data désactivé ou URL non configurée");
            return new ImportResult(0, 0, "Import désactivé");
        }
        
        try {
            log.info("Début de l'import depuis Open Data: {}", openDataApiUrl);
            
            // Récupérer les données depuis l'API Open Data
            // Supporte le format CKAN (datanormandie.fr)
            OpenDataResponse response;
            
            if ("ckan".equalsIgnoreCase(dataFormat)) {
                // Format CKAN : la réponse contient {success: true, result: {records: [...]}}
                // Dans CKAN, les records sont des Map<String, Object> où les champs sont directement dans l'objet
                String jsonResponse = restTemplate.getForObject(openDataApiUrl, String.class);
                if (jsonResponse == null) {
                    log.warn("Réponse CKAN vide");
                    return new ImportResult(0, 0, "Réponse CKAN vide");
                }
                
                ObjectMapper mapper = new ObjectMapper();
                Map<String, Object> rawResponse = mapper.readValue(jsonResponse, Map.class);
                
                if (!Boolean.TRUE.equals(rawResponse.get("success"))) {
                    log.warn("Réponse CKAN indique un échec");
                    return new ImportResult(0, 0, "Réponse CKAN invalide");
                }
                
                @SuppressWarnings("unchecked")
                Map<String, Object> result = (Map<String, Object>) rawResponse.get("result");
                if (result == null) {
                    log.warn("Pas de 'result' dans la réponse CKAN");
                    return new ImportResult(0, 0, "Pas de données dans la réponse CKAN");
                }
                
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> ckanRecords = (List<Map<String, Object>>) result.get("records");
                
                if (ckanRecords == null || ckanRecords.isEmpty()) {
                    log.warn("Aucun record dans la réponse CKAN");
                    return new ImportResult(0, 0, "Aucune donnée disponible");
                }
                
                // Convertir les Map en OpenDataRecord
                response = new OpenDataResponse();
                List<OpenDataRecord> convertedRecords = new ArrayList<>();
                for (Map<String, Object> ckanRecord : ckanRecords) {
                    OpenDataRecord record = new OpenDataRecord();
                    // Copier tous les champs dans directFields
                    record.setDirectFields(new java.util.HashMap<>(ckanRecord));
                    convertedRecords.add(record);
                }
                response.setRecords(convertedRecords);
            } else {
                // Format standard (records directement)
                response = restTemplate.getForObject(openDataApiUrl, OpenDataResponse.class);
            }
            
            if (response == null || response.getRecords() == null || response.getRecords().isEmpty()) {
                log.warn("Aucune donnée trouvée dans la réponse Open Data");
                return new ImportResult(0, 0, "Aucune donnée disponible");
            }
            
            int centresCrees = 0;
            int formationsCrees = 0;
            
            // Traiter chaque enregistrement
            for (OpenDataRecord record : response.getRecords()) {
                OpenDataFields fields = record.getFields();
                
                if (fields == null) continue;
                
                // Créer ou récupérer le centre de formation
                CentreFormation centre = creerOuRecupererCentre(fields);
                if (centre == null) continue;
                
                if (centre.getId() == null) {
                    centre = centreRepository.save(centre);
                    centresCrees++;
                }
                
                // Stocker l'ID dans une variable finale pour l'utiliser dans le lambda
                final Long centreId = centre.getId();
                
                // Créer la formation
                Formation formation = creerFormation(fields, centre);
                if (formation != null) {
                    // Vérifier si la formation existe déjà
                    Optional<Formation> existing = formationRepository.findByIntituleContainingIgnoreCase(
                            formation.getIntitule())
                            .stream()
                            .filter(f -> f.getCentre().getId().equals(centreId))
                            .findFirst();
                    
                    if (existing.isEmpty()) {
                        formationRepository.save(formation);
                        formationsCrees++;
                    }
                }
            }
            
            log.info("Import terminé: {} centres créés, {} formations créées", centresCrees, formationsCrees);
            return new ImportResult(centresCrees, formationsCrees, "Import réussi");
            
        } catch (IOException e) {
            log.error("Erreur lors de la lecture de la réponse JSON: {}", e.getMessage(), e);
            return new ImportResult(0, 0, "Erreur de lecture JSON: " + e.getMessage());
        } catch (Exception e) {
            log.error("Erreur lors de l'import Open Data: {}", e.getMessage(), e);
            return new ImportResult(0, 0, "Erreur: " + e.getMessage());
        }
    }
    
    /**
     * Crée ou récupère un centre de formation
     */
    private CentreFormation creerOuRecupererCentre(OpenDataFields fields) {
        String nomCentre = nettoyerTexte(fields.getNomCentre());
        String ville = nettoyerTexte(fields.getVille());
        
        if (nomCentre == null || nomCentre.isEmpty()) {
            return null;
        }
        
        // Chercher un centre existant
        Optional<CentreFormation> existing = centreRepository.findAll().stream()
                .filter(c -> c.getNom().equalsIgnoreCase(nomCentre) && 
                            (ville == null || c.getVille().equalsIgnoreCase(ville)))
                .findFirst();
        
        if (existing.isPresent()) {
            return existing.get();
        }
        
        // Créer un nouveau centre
        CentreFormation centre = new CentreFormation();
        centre.setNom(nomCentre);
        centre.setVille(ville != null ? ville : "Non spécifié");
        centre.setAdresse(nettoyerTexte(fields.getAdresse()));
        centre.setTelephone(nettoyerTexte(fields.getTelephone()));
        centre.setEmail(nettoyerTexte(fields.getEmail()));
        
        // Coordonnées GPS : d'abord depuis les champs, sinon géocodage, sinon défaut
        Double lat = fields.getLatitudeAsDouble();
        Double lon = fields.getLongitudeAsDouble();
        
        if (lat != null && lon != null) {
            centre.setLatitude(lat);
            centre.setLongitude(lon);
        } else {
            // Géocoder l'adresse pour obtenir les coordonnées
            try {
                if (centre.getAdresse() != null && !centre.getAdresse().isEmpty()) {
                    String adresseComplete = centre.getAdresse() + ", " + centre.getVille() + ", Normandie, France";
                    GeocodingService.Coordinates coords = geocodingService.geocoderAdresse(adresseComplete);
                    if (coords != null) {
                        centre.setLatitude(coords.getLatitude());
                        centre.setLongitude(coords.getLongitude());
                    } else {
                        // Coordonnées par défaut (Caen) si géocodage échoue
                        centre.setLatitude(49.1828);
                        centre.setLongitude(-0.3707);
                    }
                } else {
                    // Coordonnées par défaut (Caen)
                    centre.setLatitude(49.1828);
                    centre.setLongitude(-0.3707);
                }
            } catch (Exception e) {
                log.warn("Erreur lors du géocodage de l'adresse: {}", e.getMessage());
                centre.setLatitude(49.1828);
                centre.setLongitude(-0.3707);
            }
        }
        
        return centre;
    }
    
    /**
     * Crée une formation à partir des champs Open Data
     */
    private Formation creerFormation(OpenDataFields fields, CentreFormation centre) {
        String intitule = nettoyerTexte(fields.getIntitule());
        String domaine = nettoyerTexte(fields.getDomaine());
        String niveau = nettoyerTexte(fields.getNiveau());
        
        if (intitule == null || intitule.isEmpty()) {
            return null;
        }
        
        Formation formation = new Formation();
        formation.setIntitule(intitule);
        formation.setDomaine(domaine != null ? domaine : "Non spécifié");
        formation.setNiveau(niveau != null ? niveau : "Non spécifié");
        formation.setCentre(centre);
        formation.setModalite(nettoyerTexte(fields.getModalite()) != null ? 
                            nettoyerTexte(fields.getModalite()) : "Présentiel");
        formation.setDescription(nettoyerTexte(fields.getDescription()));
        formation.setDuree(nettoyerTexte(fields.getDuree()));
        
        // Extraire le pourcentage de distanciel si disponible
        if (fields.getPourcentageDistanciel() != null) {
            try {
                formation.setPourcentageDistanciel(Integer.parseInt(fields.getPourcentageDistanciel()));
            } catch (NumberFormatException e) {
                formation.setPourcentageDistanciel(0);
            }
        } else {
            formation.setPourcentageDistanciel(0);
        }
        
        return formation;
    }
    
    /**
     * Nettoie un texte (supprime les espaces, null, etc.)
     */
    private String nettoyerTexte(String texte) {
        if (texte == null) return null;
        String nettoye = texte.trim();
        return nettoye.isEmpty() ? null : nettoye;
    }
    
    // Classes pour mapper la réponse JSON de l'API Open Data
    
    // Format CKAN (datanormandie.fr)
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CkanResponse {
        private boolean success;
        private CkanResult result;
        
        public boolean isSuccess() {
            return success;
        }
    }
    
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CkanResult {
        private List<OpenDataRecord> records;
        private List<Map<String, Object>> recordsAsMap; // Pour le format CKAN où les records sont des Map
        private Integer total;
        
        // Méthode pour obtenir les records comme Map (format CKAN standard)
        @SuppressWarnings("unchecked")
        @JsonProperty("records")
        private void setRecordsFromJson(Object recordsData) {
            if (recordsData instanceof List) {
                List<?> recordsList = (List<?>) recordsData;
                if (!recordsList.isEmpty() && recordsList.get(0) instanceof Map) {
                    // Les records sont des Map<String, Object>
                    recordsAsMap = (List<Map<String, Object>>) (List<?>) recordsList;
                } else {
                    // Les records sont des OpenDataRecord
                    // Jackson les désérialisera automatiquement
                }
            }
        }
        
        public List<Map<String, Object>> getRecordsAsMap() {
            return recordsAsMap;
        }
    }
    
    // Format standard
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class OpenDataResponse {
        private List<OpenDataRecord> records;
    }
    
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class OpenDataRecord {
        private OpenDataFields fields;
        // Pour CKAN, les champs peuvent être directement dans l'objet (pas dans un sous-objet "fields")
        // On utilise @JsonAnySetter pour capturer tous les champs directement
        @JsonIgnoreProperties(ignoreUnknown = true)
        private Map<String, Object> directFields;
        
        // Constructeur par défaut pour Jackson
        public OpenDataRecord() {
            this.directFields = new java.util.HashMap<>();
        }
        
        // Méthode pour mapper tous les champs JSON directement dans directFields
        @JsonAnySetter
        public void setDirectField(String key, Object value) {
            if (directFields == null) {
                directFields = new java.util.HashMap<>();
            }
            directFields.put(key, value);
        }
        
        public OpenDataFields getFields() {
            if (fields != null) {
                return fields;
            }
            // Si pas de fields, créer depuis directFields (format CKAN)
            if (directFields != null && !directFields.isEmpty()) {
                OpenDataFields f = new OpenDataFields();
                // Mapper les champs directs - ordre de priorité pour le nom du centre
                f.setNomCentre(getStringValue(directFields, "nom_centre", "nom_etablissement", "etablissement", "organisme_formation", "nom"));
                f.setNomEtablissement(getStringValue(directFields, "nom_etablissement", "etablissement"));
                f.setEtablissement(getStringValue(directFields, "etablissement"));
                f.setOrganismeFormation(getStringValue(directFields, "organisme_formation"));
                
                // Localisation
                f.setVille(getStringValue(directFields, "ville", "commune", "localite", "nom_commune"));
                f.setCommune(getStringValue(directFields, "commune", "ville", "nom_commune"));
                f.setCodePostal(getStringValue(directFields, "code_postal", "codePostal", "cp"));
                // Pour l'annuaire de l'éducation : adresse_1, adresse_2, adresse_3
                String adresse1 = getStringValue(directFields, "adresse_1", "adresse1");
                String adresse2 = getStringValue(directFields, "adresse_2", "adresse2");
                String adresse3 = getStringValue(directFields, "adresse_3", "adresse3");
                String adresseComplete = "";
                if (adresse1 != null) adresseComplete += adresse1;
                if (adresse2 != null) adresseComplete += (adresseComplete.isEmpty() ? "" : " ") + adresse2;
                if (adresse3 != null) adresseComplete += (adresseComplete.isEmpty() ? "" : " ") + adresse3;
                if (adresseComplete.isEmpty()) {
                    adresseComplete = getStringValue(directFields, "adresse", "adresse_complete", "adresseComplete");
                }
                f.setAdresse(adresseComplete);
                f.setAdresseComplete(adresseComplete);
                
                // Coordonnées
                f.setLatitude(getStringValue(directFields, "latitude", "lat", "y"));
                f.setLongitude(getStringValue(directFields, "longitude", "lon", "lng", "x"));
                
                // Contact
                f.setTelephone(getStringValue(directFields, "telephone", "tel", "phone", "numero_telephone"));
                f.setEmail(getStringValue(directFields, "email", "courriel", "mail"));
                f.setSiteWeb(getStringValue(directFields, "site_web", "siteWeb", "url", "website", "web"));
                
                // Formation
                f.setIntitule(getStringValue(directFields, "intitule", "intitule_formation", "titre", "nom_formation", "formation"));
                f.setIntituleFormation(getStringValue(directFields, "intitule_formation", "intitule"));
                f.setTitre(getStringValue(directFields, "titre", "intitule"));
                f.setDomaine(getStringValue(directFields, "domaine", "secteur", "secteur_activite"));
                f.setSecteur(getStringValue(directFields, "secteur", "domaine"));
                f.setNiveau(getStringValue(directFields, "niveau", "niveau_formation", "niveauFormation", "diplome"));
                f.setNiveauFormation(getStringValue(directFields, "niveau_formation", "niveau"));
                f.setModalite(getStringValue(directFields, "modalite", "mode", "type_formation", "presentiel"));
                f.setPourcentageDistanciel(getStringValue(directFields, "pourcentage_distanciel", "pourcentageDistanciel", "distanciel", "distance"));
                f.setDescription(getStringValue(directFields, "description", "descriptif", "resume"));
                f.setDuree(getStringValue(directFields, "duree", "duree_formation", "dureeFormation", "duree_mois"));
                
                return f;
            }
            return null;
        }
        
        private String getStringValue(Map<String, Object> map, String... keys) {
            for (String key : keys) {
                Object value = map.get(key);
                if (value != null) {
                    return value.toString();
                }
            }
            return null;
        }
    }
    
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class OpenDataFields {
        // Champs pour Open Data Normandie / data.gouv.fr
        // Supporte plusieurs variantes de noms de champs
        
        // Centre de formation
        @JsonProperty("nom_centre")
        private String nomCentre;
        
        @JsonProperty("nom_etablissement")
        private String nomEtablissement;
        
        @JsonProperty("etablissement")
        private String etablissement;
        
        @JsonProperty("organisme_formation")
        private String organismeFormation;
        
        // Localisation
        @JsonProperty("ville")
        private String ville;
        
        @JsonProperty("commune")
        private String commune;
        
        @JsonProperty("code_postal")
        private String codePostal;
        
        @JsonProperty("adresse")
        private String adresse;
        
        @JsonProperty("adresse_complete")
        private String adresseComplete;
        
        @JsonProperty("latitude")
        private String latitude;
        
        @JsonProperty("longitude")
        private String longitude;
        
        // Contact
        @JsonProperty("telephone")
        private String telephone;
        
        @JsonProperty("email")
        private String email;
        
        @JsonProperty("site_web")
        private String siteWeb;
        
        // Formation
        @JsonProperty("intitule")
        private String intitule;
        
        @JsonProperty("intitule_formation")
        private String intituleFormation;
        
        @JsonProperty("titre")
        private String titre;
        
        @JsonProperty("domaine")
        private String domaine;
        
        @JsonProperty("secteur")
        private String secteur;
        
        @JsonProperty("niveau")
        private String niveau;
        
        @JsonProperty("niveau_formation")
        private String niveauFormation;
        
        @JsonProperty("modalite")
        private String modalite;
        
        @JsonProperty("modalite_formation")
        private String modaliteFormation;
        
        @JsonProperty("presentiel")
        private String presentiel;
        
        @JsonProperty("distanciel")
        private String distanciel;
        
        @JsonProperty("hybride")
        private String hybride;
        
        @JsonProperty("description")
        private String description;
        
        @JsonProperty("duree")
        private String duree;
        
        @JsonProperty("duree_formation")
        private String dureeFormation;
        
        @JsonProperty("pourcentage_distanciel")
        private String pourcentageDistanciel;
        
        @JsonProperty("taux_distanciel")
        private String tauxDistanciel;
        
        // Méthodes pour récupérer les valeurs avec fallback
        public String getNomCentre() {
            return nomCentre != null ? nomCentre : 
                   (nomEtablissement != null ? nomEtablissement : 
                   (etablissement != null ? etablissement : organismeFormation));
        }
        
        public String getVille() {
            return ville != null ? ville : commune;
        }
        
        public String getIntitule() {
            return intitule != null ? intitule : 
                   (intituleFormation != null ? intituleFormation : titre);
        }
        
        public String getDomaine() {
            return domaine != null ? domaine : secteur;
        }
        
        public String getNiveau() {
            return niveau != null ? niveau : niveauFormation;
        }
        
        public String getModalite() {
            if (modalite != null) return modalite;
            if (modaliteFormation != null) return modaliteFormation;
            if ("true".equalsIgnoreCase(hybride)) return "Hybride";
            if ("true".equalsIgnoreCase(distanciel)) return "Distanciel";
            if ("true".equalsIgnoreCase(presentiel)) return "Présentiel";
            return "Présentiel";
        }
        
        public String getDuree() {
            return duree != null ? duree : dureeFormation;
        }
        
        public String getPourcentageDistanciel() {
            return pourcentageDistanciel != null ? pourcentageDistanciel : tauxDistanciel;
        }
        
        public String getAdresse() {
            if (adresseComplete != null) return adresseComplete;
            if (adresse != null && codePostal != null && ville != null) {
                return adresse + ", " + codePostal + " " + ville;
            }
            return adresse;
        }
        
        public Double getLatitudeAsDouble() {
            if (latitude != null) {
                try {
                    return Double.parseDouble(latitude);
                } catch (NumberFormatException e) {
                    return null;
                }
            }
            return null;
        }
        
        public Double getLongitudeAsDouble() {
            if (longitude != null) {
                try {
                    return Double.parseDouble(longitude);
                } catch (NumberFormatException e) {
                    return null;
                }
            }
            return null;
        }
    }
    
    @Data
    @RequiredArgsConstructor
    public static class ImportResult {
        private final int centresCrees;
        private final int formationsCrees;
        private final String message;
    }
}

