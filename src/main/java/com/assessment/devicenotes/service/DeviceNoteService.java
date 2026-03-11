package com.assessment.devicenotes.service;

import com.assessment.devicenotes.dto.CreateNoteRequest;
import com.assessment.devicenotes.dto.NoteResponse;
import com.assessment.devicenotes.entity.DeviceNote;
import com.assessment.devicenotes.exception.ValidationException;
import com.assessment.devicenotes.repository.DeviceNoteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;


@Service
public class DeviceNoteService {

    private static final Logger log = LoggerFactory.getLogger(DeviceNoteService.class);

    private static final int MAX_NOTE_LENGTH = 1000;
    private static final int DEFAULT_LIMIT    = 20;
    private static final int MIN_LIMIT        = 1;
    private static final int MAX_LIMIT        = 100;

    private final DeviceNoteRepository deviceNoteRepository;

    public DeviceNoteService(DeviceNoteRepository deviceNoteRepository) {
        this.deviceNoteRepository = deviceNoteRepository;
    }

    
    
    @Transactional
    public NoteResponse createNote(Long deviceId, String username, CreateNoteRequest request) {

       
        if (!StringUtils.hasText(username)) {
            log.warn("Validation failure: X-User header is blank for deviceId={}", deviceId);
            throw new ValidationException("X-User header must not be blank.");
        }

       
        if (!StringUtils.hasText(request.getNote())) {
            log.warn("Validation failure: note is blank for deviceId={}, user={}", deviceId, username);
            throw new ValidationException("Note must not be blank.");
        }

        if (request.getNote().length() > MAX_NOTE_LENGTH) {
            log.warn("Validation failure: note exceeds {} chars for deviceId={}, user={}", MAX_NOTE_LENGTH, deviceId, username);
            throw new ValidationException("Note must not exceed " + MAX_NOTE_LENGTH + " characters.");
        }

        DeviceNote entity = DeviceNote.builder()
                .deviceId(deviceId)
                .note(request.getNote().trim())
                .createdBy(username.trim())
                .build();

        DeviceNote saved = deviceNoteRepository.save(entity);

        log.info("Note created successfully: noteId={}, deviceId={}, createdBy={}", saved.getId(), deviceId, username);

        return toResponse(saved);
    }

   
    @Transactional(readOnly = true)
    public List<NoteResponse> listNotes(Long deviceId, Integer limit) {

        int resolvedLimit = (limit == null) ? DEFAULT_LIMIT : limit;

        
        if (resolvedLimit < MIN_LIMIT || resolvedLimit > MAX_LIMIT) {
            log.warn("Validation failure: limit={} is out of range [{},{}]", resolvedLimit, MIN_LIMIT, MAX_LIMIT);
            throw new ValidationException(
                    "Limit must be between " + MIN_LIMIT + " and " + MAX_LIMIT + ". Provided: " + resolvedLimit
            );
        }

        Pageable pageable = PageRequest.of(0, resolvedLimit);
        List<DeviceNote> notes = deviceNoteRepository.findByDeviceIdOrderByCreatedAtDesc(deviceId, pageable);

        log.info("Fetched {} note(s) for deviceId={} with limit={}", notes.size(), deviceId, resolvedLimit);

        return notes.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    

    private NoteResponse toResponse(DeviceNote entity) {
        return NoteResponse.builder()
                .id(entity.getId())
                .deviceId(entity.getDeviceId())
                .note(entity.getNote())
                .createdBy(entity.getCreatedBy())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
