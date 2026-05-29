package com.project.webProject.services;

import com.project.webProject.dtos.request.AnnouncementRequest;
import com.project.webProject.entities.Announcement;
import com.project.webProject.entities.Publication;
import com.project.webProject.entities.Researcher;
import com.project.webProject.entities.User;
import com.project.webProject.repositories.AnnouncementRepository;
import com.project.webProject.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final UserRepository userRepository;

    @Transactional
    public Announcement create(AnnouncementRequest dto, Long moderatorId) {
        User moderator = userRepository.findById(moderatorId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + moderatorId));

        Announcement announcement = Announcement.builder()
                .title(dto.getTitle())
                .content(dto.getContent())
                .pinned(dto.isPinned())
                .createdBy(moderator)
                .build();

        return announcementRepository.save(announcement);
    }

    public List<Announcement> getAll() {
        return announcementRepository.findAll();
    }

    public List<Announcement> getLatest() {
        return announcementRepository.findByOrderByCreatedAtDesc();
    }

    public List<Announcement> getPinned() {
        return announcementRepository.findByPinnedTrueOrderByCreatedAtDesc();
    }

    public List<Announcement> displayedAnnoucements() {
        return announcementRepository.findByDisplayedTrue(
                Sort.by(Sort.Direction.DESC, "createdAt", "id")
        );
    }
    public void modifyDisplayAnnoucements(List<Long> annoucementIds) {

        List<Announcement> allAnnouncements = announcementRepository.findAll();

        allAnnouncements.forEach(announcement ->
                announcement.setDisplayed(
                        annoucementIds.contains(announcement.getId())
                )
        );

        announcementRepository.saveAll(allAnnouncements);
    }

    public Announcement getById(Long id) {
        return announcementRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Announcement not found with id: " + id));
    }

    @Transactional
    public Announcement update(Long id, AnnouncementRequest dto) {
        Announcement announcement = getById(id);

        if (dto.getTitle() != null)   announcement.setTitle(dto.getTitle());
        if (dto.getContent() != null) announcement.setContent(dto.getContent());
        announcement.setPinned(dto.isPinned());

        return announcementRepository.save(announcement);
    }

    @Transactional
    public Announcement togglePin(Long id) {
        Announcement announcement = getById(id);
        announcement.setPinned(!announcement.isPinned());
        return announcementRepository.save(announcement);
    }

    public void delete(Long id) {
        announcementRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Announcement not found with id: " + id));
        announcementRepository.deleteById(id);
    }

    @Transactional
    public Announcement unpin(Long id) {
        Announcement announcement = getById(id);
        announcement.setPinned(false);
        return announcementRepository.save(announcement);
    }
}