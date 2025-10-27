package com.dexwin.notes_api.helpers;

import com.dexwin.notes_api.models.dtos.Note;

public class ValidationHelper {

    public static void validateNote(Note note) {
        if (note.getTitle() == null || note.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }
    }
}
