package com.dexwin.notes.service;

import java.util.List;

import org.springframework.data.domain.PageRequest;

import com.dexwin.notes.entity.Note;

public interface NoteService {
	
	Note createNote(Note noted);
	
	Note listNote(int noteId);
	
	List<Note> listAllNotes(PageRequest paginationRequest);
	
	List<Note> listAllNotes(PageRequest paginationRequest,List<String> tags);


	Note updateNote(Note note);
	
	byte deleteNote(int noteId);
	
	
	List<Note> searchNotes(String title, String content, PageRequest paginationRequest);
	
	

}
