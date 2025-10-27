package com.dexwin.notes_api.services;

import com.dexwin.notes_api.exception.NoteNotFoundException;
import com.dexwin.notes_api.exception.OptimisticLockingException;
import com.dexwin.notes_api.helpers.ValidationHelper;
import com.dexwin.notes_api.models.dtos.Note;
import com.dexwin.notes_api.models.dtos.User;
import com.dexwin.notes_api.repositories.NoteRepository;
import jakarta.transaction.Transactional;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NoteService {

    @Autowired
    private NoteRepository noteRepository;

    public Page<Note> getNotes(User user, String search, String tag, Pageable pageable) {
        if (tag != null && !tag.isEmpty()) {
            return noteRepository.findByUserAndTag(user, tag, pageable);
        }
        return noteRepository.findByUserAndSearch(user, StringUtils.isNotBlank(search) ? search : "", pageable);
    }

    public Note getNoteById(Long id, User user) {
        return noteRepository.findByIdAndUserAndDeletedAtIsNull(id, user)
                .orElseThrow(() -> new NoteNotFoundException("Note not found with id: " + id));
    }

    @Transactional
    public Note createNote(Note note, User user) {
        ValidationHelper.validateNote(note);
        note.setTags(normalizeTags(note.getTags()));
        note.setUser(user);
        note.setCreatedAt(LocalDateTime.now());
        return noteRepository.save(note);
    }

    @Transactional
    public Note updateNote(Long id, Note noteDetails, User user, Long version) {
        Note note =  getNoteById(id, user);
        if (!note.getVersion().equals(version)) {
            throw new OptimisticLockingException("Note has been modified by another user");
        }
        ValidationHelper.validateNote(noteDetails);
        note.setTitle(noteDetails.getTitle());
        note.setContent(noteDetails.getContent());
        note.setTags(normalizeTags(noteDetails.getTags()));
        note.setUpdatedAt(LocalDateTime.now());
        return noteRepository.save(note);
    }

    @Transactional
    public void deleteNote(Long id, User user) {
        Note note = getNoteById(id, user);
        note.setDeletedAt(LocalDateTime.now());
        noteRepository.save(note);
    }

    @Transactional
    public void restoreNote(Long id, User user) {
        Note note = noteRepository.findByIdAndUserAndDeletedAtIsNotNull(id, user)
                .orElseThrow(() -> new NoteNotFoundException("Deleted note not found with id: " + id));
        note.setDeletedAt(null);
        noteRepository.save(note);
    }

    private List<String> normalizeTags(List<String> tags) {
        if (tags == null) {
            return null;
        }
        return tags.stream()
                .map(tag -> tag.trim().toLowerCase())
                .filter(tag -> !tag.isEmpty())
                .distinct()
                .collect(Collectors.toList());
    }
}
