package com.project.webProject.config;

import com.project.webProject.entities.*;
import com.project.webProject.enums.PublicationStatus;
import com.project.webProject.enums.RoleName;
import com.project.webProject.repositories.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final RoleRepository        roleRepository;
    private final UserRepository        userRepository;
    private final ResearcherRepository  researcherRepository;
    private final DomainRepository      domainRepository;
    private final PublicationRepository publicationRepository;
    private final AnnouncementRepository announcementRepository;
    private final PasswordEncoder       passwordEncoder;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional
    public void run(String... args) {
        if (roleRepository.count() > 0) {
            log.info("Data already exists, skipping DataLoader...");
            return;
        }
        log.info("DataLoader : nettoyage des données existantes...");

        // ── Suppression dans l'ordre des dépendances FK ───────────────────────
        try {
            entityManager.createNativeQuery("DELETE FROM interactions").executeUpdate();
            entityManager.createNativeQuery("DELETE FROM announcements").executeUpdate();
            entityManager.createNativeQuery("DELETE FROM publication_researchers").executeUpdate();
            entityManager.createNativeQuery("DELETE FROM publications").executeUpdate();
            entityManager.createNativeQuery("DELETE FROM researcher_domains").executeUpdate();
            entityManager.createNativeQuery("DELETE FROM researchers").executeUpdate();
            entityManager.createNativeQuery("UPDATE users SET role_id = NULL").executeUpdate();
            entityManager.createNativeQuery("DELETE FROM users").executeUpdate();
            entityManager.createNativeQuery("DELETE FROM domains").executeUpdate();
            entityManager.createNativeQuery("DELETE FROM roles").executeUpdate();
        } catch (Exception e) {
            log.warn("Error during cleanup (this is normal on first run): {}", e.getMessage());
        }

        // ── Reset des séquences PostgreSQL (IDs repartent à 1) ────────────────
        try {
            entityManager.createNativeQuery("ALTER SEQUENCE roles_id_seq RESTART WITH 1").executeUpdate();
            entityManager.createNativeQuery("ALTER SEQUENCE users_id_seq RESTART WITH 1").executeUpdate();
            entityManager.createNativeQuery("ALTER SEQUENCE researchers_id_seq RESTART WITH 1").executeUpdate();
            entityManager.createNativeQuery("ALTER SEQUENCE domains_id_seq RESTART WITH 1").executeUpdate();
            entityManager.createNativeQuery("ALTER SEQUENCE publications_id_seq RESTART WITH 1").executeUpdate();
            entityManager.createNativeQuery("ALTER SEQUENCE announcements_id_seq RESTART WITH 1").executeUpdate();
        } catch (Exception e) {
            log.warn("Could not reset sequences: {}", e.getMessage());
        }

        // REMOVE THESE LINES - They're causing the error!
        // The researchers table doesn't have first_name and last_name columns
        // try {
        //     entityManager.createNativeQuery(
        //         "ALTER TABLE researchers ALTER COLUMN first_name DROP NOT NULL").executeUpdate();
        // } catch (Exception ignored) {}
        // try {
        //     entityManager.createNativeQuery(
        //         "ALTER TABLE researchers ALTER COLUMN last_name DROP NOT NULL").executeUpdate();
        // } catch (Exception ignored) {}

        entityManager.flush();
        entityManager.clear();

        log.info("DataLoader : insertion des données de test...");

        // ── 1. ROLES ──────────────────────────────────────────────────────────
        Role roleAdmin = roleRepository.save(Role.builder().name(RoleName.ROLE_ADMIN).build());
        Role roleMod   = roleRepository.save(Role.builder().name(RoleName.ROLE_MODERATOR).build());
        Role roleUser  = roleRepository.save(Role.builder().name(RoleName.ROLE_USER).build());

        // ── 2. USERS ──────────────────────────────────────────────────────────
        User admin = userRepository.save(User.builder()
                .firstName("Admin")
                .lastName("System")
                .email("admin@iatech.com")
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .enabled(true)
                .role(roleAdmin)
                .build());

        User moderator = userRepository.save(User.builder()
                .firstName("Sarah")
                .lastName("Moderatrice")
                .email("sarah.mod@iatech.com")
                .username("sarah_mod")
                .password(passwordEncoder.encode("mod123"))
                .enabled(true)
                .role(roleMod)
                .build());

        User userAli = userRepository.save(User.builder()
                .firstName("Ali")
                .lastName("Benzarti")
                .email("ali.benzarti@univ.tn")
                .username("ali_benzarti")
                .password(passwordEncoder.encode("user123"))
                .enabled(true)
                .role(roleUser)
                .build());

        User userLeila = userRepository.save(User.builder()
                .firstName("Leila")
                .lastName("Mansouri")
                .email("leila.mansouri@univ.tn")
                .username("leila_mansouri")
                .password(passwordEncoder.encode("user123"))
                .enabled(true)
                .role(roleUser)
                .build());

        User userKarim = userRepository.save(User.builder()
                .firstName("Karim")
                .lastName("Trabelsi")
                .email("karim.trabelsi@research.tn")
                .username("karim_trabelsi")
                .password(passwordEncoder.encode("user123"))
                .enabled(true)
                .role(roleUser)
                .build());

        // ── 3. DOMAINS ────────────────────────────────────────────────────────
        Domain domainIA = domainRepository.save(Domain.builder()
                .name("Intelligence Artificielle")
                .description("Apprentissage automatique, deep learning, NLP et vision par ordinateur.")
                .build());

        Domain domainSec = domainRepository.save(Domain.builder()
                .name("Cybersecurite")
                .description("Securite des systemes, cryptographie, detection d'intrusion et protection des donnees.")
                .build());

        Domain domainBI = domainRepository.save(Domain.builder()
                .name("Business Intelligence")
                .description("Analyse de donnees, data warehousing, tableaux de bord et aide a la decision.")
                .build());

        Domain domainCloud = domainRepository.save(Domain.builder()
                .name("Cloud Computing")
                .description("Architectures distribuees, microservices, conteneurisation et orchestration.")
                .build());

        Domain domainIoT = domainRepository.save(Domain.builder()
                .name("Internet des Objets (IoT)")
                .description("Capteurs connectes, protocoles embarques, edge computing et smart systems.")
                .build());

        // ── 4. RESEARCHERS ────────────────────────────────────────────────────
        Researcher resAli = researcherRepository.save(Researcher.builder()
                .institution("Universite de Tunis El Manar")
                .position("Maitre de conferences")
                .bio("Specialiste en deep learning applique a la reconnaissance d'images medicales.")
                .photoUrl("https://randomuser.me/api/portraits/men/11.jpg")
                .orcidId("0000-0001-2345-6789")
                .domains(Set.of(domainIA, domainBI))
                .user(userAli)
                .build());

        Researcher resLeila = researcherRepository.save(Researcher.builder()
                .institution("Ecole Nationale d'Ingenieurs de Sfax")
                .position("Professeure associee")
                .bio("Chercheuse en cybersecurite et cryptographie post-quantique.")
                .photoUrl("https://randomuser.me/api/portraits/women/22.jpg")
                .orcidId("0000-0002-3456-7890")
                .domains(Set.of(domainSec, domainCloud))
                .user(userLeila)
                .build());

        Researcher resKarim = researcherRepository.save(Researcher.builder()
                .institution("Institut Superieur d'Informatique")
                .position("Doctorant - 3e annee")
                .bio("Recherches sur l'IoT et les architectures edge pour les smart cities.")
                .photoUrl("https://randomuser.me/api/portraits/men/33.jpg")
                .orcidId("0000-0003-4567-8901")
                .domains(Set.of(domainIoT, domainCloud))
                .user(userKarim)
                .build());

        Researcher resExterne = researcherRepository.save(Researcher.builder()
                .institution("MIT - Massachusetts Institute of Technology")
                .position("Research Scientist")
                .bio("Expert en NLP et grands modeles de langage (LLM).")
                .photoUrl("https://randomuser.me/api/portraits/men/44.jpg")
                .orcidId("0000-0004-5678-9012")
                .domains(Set.of(domainIA))
                .build());

        // ── 5. PUBLICATIONS ───────────────────────────────────────────────────
        publicationRepository.save(Publication.builder()
                .title("Deep Learning pour le Diagnostic Medical par Imagerie")
                .abstractText("Architecture CNN pour la detection precoce de tumeurs dans les images IRM. " +
                        "Notre modele atteint une precision de 97,3% sur le dataset MedMNIST.")
                .keywords("deep learning, CNN, imagerie medicale, diagnostic, IRM")
                .doi("10.1000/xyz123")
                .pdfUrl("https://arxiv.org/pdf/2301.00001")
                .journal("Journal of Medical Artificial Intelligence")
                .publicationDate(LocalDate.of(2024, 3, 15))
                .status(PublicationStatus.PUBLISHED)
                .domain(domainIA)
                .researchers(Set.of(resAli, resExterne))
                .build());

        publicationRepository.save(Publication.builder()
                .title("Cryptographie Post-Quantique : Etat de l'Art")
                .abstractText("Analyse comparative des algorithmes resistants aux ordinateurs quantiques " +
                        "selectionnes par le NIST et leur integration dans les protocoles TLS 1.3.")
                .keywords("post-quantique, NIST, cryptographie, TLS")
                .doi("10.1000/abc456")
                .pdfUrl("https://arxiv.org/pdf/2302.00002")
                .journal("IEEE Transactions on Information Security")
                .publicationDate(LocalDate.of(2024, 6, 1))
                .status(PublicationStatus.PUBLISHED)
                .domain(domainSec)
                .researchers(Set.of(resLeila))
                .build());

        publicationRepository.save(Publication.builder()
                .title("Architecture Edge-Cloud Hybride pour Villes Intelligentes")
                .abstractText("Infrastructure distribuee combinant edge computing et cloud pour reduire " +
                        "la latence des applications IoT urbaines de 60%. Pilote a Sfax.")
                .keywords("IoT, edge computing, cloud hybride, smart city")
                .doi("10.1000/def789")
                .pdfUrl("https://arxiv.org/pdf/2303.00003")
                .journal("Future Generation Computer Systems")
                .publicationDate(LocalDate.of(2024, 9, 20))
                .status(PublicationStatus.PUBLISHED)
                .domain(domainIoT)
                .researchers(Set.of(resKarim, resLeila))
                .build());

        publicationRepository.save(Publication.builder()
                .title("LLM Fine-Tuning pour l'Arabe Dialectal Tunisien")
                .abstractText("Adaptation de LLaMA-3 et Mistral sur un corpus de 500K phrases en arabe " +
                        "tunisien. Amelioration du score BLEU de 18 points.")
                .keywords("LLM, NLP, arabe dialectal, fine-tuning, LLaMA")
                .doi("10.1000/ghi012")
                .pdfUrl("https://arxiv.org/pdf/2401.00004")
                .journal("Transactions on Arabic Language Processing")
                .publicationDate(LocalDate.of(2025, 1, 10))
                .status(PublicationStatus.PUBLISHED)
                .domain(domainIA)
                .researchers(Set.of(resAli, resExterne))
                .build());

        publicationRepository.save(Publication.builder()
                .title("Tableau de Bord Temps Reel pour la Chaine d'Approvisionnement")
                .abstractText("Plateforme BI avec Kafka, Spark Streaming et Grafana. " +
                        "Reduction du delai de detection des anomalies de 4h a 3 minutes.")
                .keywords("BI, Kafka, Spark, Grafana, temps reel, logistique")
                .doi(null)
                .pdfUrl(null)
                .journal("International Journal of Data Engineering")
                .publicationDate(LocalDate.of(2025, 3, 5))
                .status(PublicationStatus.DRAFT)
                .domain(domainBI)
                .researchers(Set.of(resAli))
                .build());

        publicationRepository.save(Publication.builder()
                .title("Securisation des Conteneurs Docker en Environnement Multi-Tenant")
                .abstractText("Vulnerabilites des configurations Docker par defaut et framework de " +
                        "durcissement automatise base sur les benchmarks CIS.")
                .keywords("Docker, conteneurisation, securite, CIS, multi-tenant")
                .doi("10.1000/jkl345")
                .pdfUrl("https://arxiv.org/pdf/2404.00006")
                .journal("Journal of Cloud Security")
                .publicationDate(LocalDate.of(2025, 2, 18))
                .status(PublicationStatus.PUBLISHED)
                .domain(domainCloud)
                .researchers(Set.of(resLeila, resKarim))
                .build());

        // ── 6. ANNOUNCEMENTS ──────────────────────────────────────────────────
        announcementRepository.save(Announcement.builder()
                .title("Bienvenue sur la plateforme IA-Technology !")
                .content("Nous sommes ravis de lancer officiellement le portail de gestion de la recherche. " +
                        "Consultez les publications, domaines et profils des chercheurs.")
                .pinned(true)
                .createdBy(moderator)
                .build());

        announcementRepository.save(Announcement.builder()
                .title("Appel a contributions - Conference IA-Tech 2025")
                .content("Soumission des articles ouverte jusqu'au 30 juin 2025. " +
                        "Themes : LLM, cybersecurite, IoT et edge computing.")
                .pinned(true)
                .createdBy(moderator)
                .build());

        announcementRepository.save(Announcement.builder()
                .title("Mise a jour plateforme - version 2.0")
                .content("Nouvelles fonctionnalites : recherche avancee, export BibTeX et tableau de bord analytique.")
                .pinned(false)
                .createdBy(admin)
                .build());

        announcementRepository.save(Announcement.builder()
                .title("Maintenance programmee - 20 avril 2025")
                .content("Maintenance technique le 20 avril 2025 de 02h a 06h (UTC+1). " +
                        "La plateforme sera temporairement indisponible.")
                .pinned(false)
                .createdBy(admin)
                .build());

        log.info("DataLoader : insertion terminee avec succes.");
        log.info("  -> {} roles, {} utilisateurs, {} domaines, {} chercheurs, {} publications, {} annonces",
                roleRepository.count(), userRepository.count(), domainRepository.count(),
                researcherRepository.count(), publicationRepository.count(), announcementRepository.count());
    }
}