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
        log.info("DataLoader : nettoyage complet via TRUNCATE CASCADE...");

        // Single TRUNCATE with CASCADE handles all FK dependencies atomically.
        // RESTART IDENTITY resets all sequences to 1.
        try {
            entityManager.createNativeQuery(
                "TRUNCATE TABLE interactions, announcements, publication_researchers, " +
                "publications, researcher_domains, researchers, users, domains, roles " +
                "RESTART IDENTITY CASCADE"
            ).executeUpdate();
            log.info("DataLoader : TRUNCATE OK");
        } catch (Exception e) {
            log.warn("TRUNCATE failed (first run or non-PG DB): {}", e.getMessage());
        }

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
                 .displayed(false)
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
                .displayed(false)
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
                .displayed(false)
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
                .displayed(false)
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
                .displayed(false)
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
                .displayed(false)
                .researchers(Set.of(resLeila, resKarim))
                .build());

        // ── 6. ANNOUNCEMENTS ──────────────────────────────────────────────────

        // --- Epinglees (carousel) ---
        announcementRepository.save(Announcement.builder()
                .title("Bienvenue sur la plateforme IA-Technology !")
                .content("Nous sommes ravis de lancer officiellement le portail de gestion de la recherche du laboratoire LIMTIC. " +
                        "Consultez les publications, explorez les domaines et decouvrez les profils de nos chercheurs. " +
                        "La plateforme est disponible 24h/24 et evolue en continu.")
                .pinned(true)
                .createdBy(moderator)
                .build());

        announcementRepository.save(Announcement.builder()
                .title("Appel a contributions - Conference IA-Tech 2025")
                .content("La soumission des articles est ouverte jusqu'au 30 juin 2025. " +
                        "Themes prioritaires : grands modeles de langage (LLM), cybersecurite, IoT et edge computing. " +
                        "Format : articles longs (12 pages max) et posters. Notification d'acceptation : 15 aout 2025. " +
                        "Soumettez vos travaux via le portail EasyChair.")
                .pinned(true)
                .createdBy(moderator)
                .build());

        announcementRepository.save(Announcement.builder()
                .title("Prix de these 2025 - Candidatures ouvertes")
                .content("Le laboratoire LIMTIC lance son Prix de these annuel. " +
                        "Les doctorants ayant soutenu entre janvier 2024 et avril 2025 sont eligibles. " +
                        "Dossier a soumettre avant le 15 mai 2025 a direction@limtic.tn. " +
                        "Prix dote de 2 000 DT et d'une invitation a la conference annuelle.")
                .pinned(true)
                .createdBy(moderator)
                .build());

        announcementRepository.save(Announcement.builder()
                .title("Partenariat strategique avec l'Universite Paris-Saclay")
                .content("Le LIMTIC signe un accord de cooperation scientifique avec le laboratoire LRI de l'Universite Paris-Saclay. " +
                        "Ce partenariat ouvre des opportunites de cotutelles de these, d'echanges de chercheurs et de projets ANR communs. " +
                        "Premiere reunion de coordination prevue en septembre 2025.")
                .pinned(true)
                .createdBy(moderator)
                .build());

        // --- Non epinglees (liste) ---
        announcementRepository.save(Announcement.builder()
                .title("Mise a jour plateforme - version 2.0")
                .content("Nouvelles fonctionnalites disponibles : recherche avancee multicritere, export BibTeX des publications, " +
                        "tableau de bord analytique pour les chercheurs et systeme de recommandation base sur l'IA.")
                .pinned(false)
                .createdBy(admin)
                .build());

        announcementRepository.save(Announcement.builder()
                .title("Maintenance programmee - 20 avril 2025")
                .content("Maintenance technique le 20 avril 2025 de 02h a 06h (UTC+1). " +
                        "La plateforme sera temporairement indisponible. Merci de planifier vos soumissions en consequence.")
                .pinned(false)
                .createdBy(admin)
                .build());

        announcementRepository.save(Announcement.builder()
                .title("Seminaire mensuel - Mai 2025 : Securite des LLM")
                .content("Le prochain seminaire interne aura lieu le jeudi 22 mai 2025 a 14h00, salle de conferences B204. " +
                        "Intervenant : Dr. Leila Mansouri sur le theme 'Attaques adversariales contre les grands modeles de langage'. " +
                        "Acces libre pour tous les membres du laboratoire et etudiants inscrits.")
                .pinned(false)
                .createdBy(moderator)
                .build());

        announcementRepository.save(Announcement.builder()
                .title("Nouveau cluster GPU disponible pour la recherche")
                .content("Le laboratoire dispose desormais d'un cluster de 8 GPU NVIDIA A100 80 Go. " +
                        "Les chercheurs permanents et doctorants peuvent en faire la demande d'acces via le portail interne. " +
                        "Priorite accordee aux projets en cours d'evaluation pour publication. Quota : 48h/semaine par equipe.")
                .pinned(false)
                .createdBy(admin)
                .build());

        announcementRepository.save(Announcement.builder()
                .title("Resultats appel a projets internes 2025")
                .content("Cinq projets ont ete selectionnes lors de l'appel a projets internes 2025. " +
                        "Felicitations aux equipes retenues ! Les fiches de financement seront envoyees par email avant le 1er juin. " +
                        "Un projet supplementaire est sur liste d'attente en cas de desistement.")
                .pinned(false)
                .createdBy(moderator)
                .build());

        announcementRepository.save(Announcement.builder()
                .title("Journee portes ouvertes - 14 juin 2025")
                .content("Le LIMTIC ouvre ses portes aux etudiants de master et aux entreprises partenaires le 14 juin 2025. " +
                        "Au programme : demonstrations, presentations de projets doctoraux et tables rondes sur les debouches. " +
                        "Inscription obligatoire avant le 5 juin sur le site du laboratoire.")
                .pinned(false)
                .createdBy(moderator)
                .build());

        announcementRepository.save(Announcement.builder()
                .title("Publication du rapport d'activite 2024")
                .content("Le rapport annuel d'activite 2024 est disponible en telechargement sur le portail. " +
                        "Il recense les 47 publications, 3 brevets deposes, 12 soutenances de these et les collaborations internationales de l'annee.")
                .pinned(false)
                .createdBy(admin)
                .build());

        log.info("DataLoader : insertion terminee avec succes.");
        log.info("  -> {} roles, {} utilisateurs, {} domaines, {} chercheurs, {} publications, {} annonces",
                roleRepository.count(), userRepository.count(), domainRepository.count(),
                researcherRepository.count(), publicationRepository.count(), announcementRepository.count());
    }
}