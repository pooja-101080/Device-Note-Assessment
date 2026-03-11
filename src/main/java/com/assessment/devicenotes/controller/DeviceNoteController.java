package com.assessment.devicenotes.controller;

import com.assessment.devicenotes.dto.CreateNoteRequest;
import com.assessment.devicenotes.dto.NoteResponse;
import com.assessment.devicenotes.service.DeviceNoteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;


@RestController
@RequestMapping("/api/v1/devices")
public class DeviceNoteController {

    private static final Logger log = LoggerFactory.getLogger(DeviceNoteController.class);

    private final DeviceNoteService deviceNoteService;

    public DeviceNoteController(DeviceNoteService deviceNoteService) {
        this.deviceNoteService = deviceNoteService;
    }

    @PostMapping("/{deviceId}/notes")
    public ResponseEntity<NoteResponse> createNote(
            @PathVariable Long deviceId,
            @RequestHeader("X-User") String username,
            @Valid @RequestBody CreateNoteRequest request) {

        log.info("POST /api/v1/devices/{}/notes  user={}", deviceId, username);

        NoteResponse response = deviceNoteService.createNote(deviceId, username, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    
    @GetMapping("/{deviceId}/notes")
    public ResponseEntity<List<NoteResponse>> listNotes(
            @PathVariable Long deviceId,
            @RequestParam(required = false) Integer limit) {

        log.info("GET /api/v1/devices/{}/notes  limit={}", deviceId, limit);

        List<NoteResponse> notes = deviceNoteService.listNotes(deviceId, limit);
        return ResponseEntity.ok(notes);
    }
}
