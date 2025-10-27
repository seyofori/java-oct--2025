package com.dexwin.notes_api.controllers;

import com.dexwin.notes_api.models.dtos.Note;
import com.dexwin.notes_api.models.dtos.NoteResponseDTO;
import com.dexwin.notes_api.models.dtos.User;
import com.dexwin.notes_api.services.NoteService;
import com.dexwin.notes_api.repositories.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Notes", description = "Notes API management endpoints")
public class NotesController {
    private final NoteService noteService;
    private final UserRepository userRepository;

    private User getCurrentUser(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @GetMapping
    @Operation(
            summary = "Get all notes",
            description = "Get all notes for the authenticated user with optional search and tag filtering"
    )
    public ResponseEntity<Page<NoteResponseDTO>> getNotes(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String tag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir,
            @AuthenticationPrincipal UserDetails userDetails) {

        var user = getCurrentUser(userDetails);

        Sort sort = sortDir.equalsIgnoreCase("ASC")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Note> notes = noteService.getNotes(user, search, tag, pageable);
        Page<NoteResponseDTO> noteDTOs = notes.map(NoteResponseDTO::fromNote);
        return ResponseEntity.ok(noteDTOs);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get note by ID",
            description = "Get a specific note by its ID"
    )
    public ResponseEntity<NoteResponseDTO> getNoteById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        var user = getCurrentUser(userDetails);

        Note note = noteService.getNoteById(id, user);
        return ResponseEntity.ok(NoteResponseDTO.fromNote(note));
    }

    @PostMapping
    @Operation(
            summary = "Create a new note",
            description = "Create a new note with title, content, and tags"
    )
    public ResponseEntity<NoteResponseDTO> createNote(
            @RequestBody Note note,
            @AuthenticationPrincipal UserDetails userDetails) {

        var user = getCurrentUser(userDetails);

        Note createdNote = noteService.createNote(note, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(NoteResponseDTO.fromNote(createdNote));
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update a note",
            description = "Update an existing note by ID"
    )
    public ResponseEntity<NoteResponseDTO> updateNote(
            @PathVariable Long id,
            @RequestBody Note note,
            @RequestParam Long version,
            @AuthenticationPrincipal UserDetails userDetails) {

        var user = getCurrentUser(userDetails);

        Note updatedNote = noteService.updateNote(id, note, user, version);
        return ResponseEntity.ok(NoteResponseDTO.fromNote(updatedNote));
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Soft delete a note",
            description = "Soft delete a note by ID (sets deletedAt timestamp)"
    )
    public ResponseEntity<Void> deleteNote(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        var user = getCurrentUser(userDetails);

        noteService.deleteNote(id, user);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/restore")
    @Operation(
            summary = "Restore a deleted note",
            description = "Restore a soft-deleted note by ID"
    )
    public ResponseEntity<Void> restoreNote(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        var user = getCurrentUser(userDetails);

        noteService.restoreNote(id, user);
        return ResponseEntity.ok().build();
    }
}
