package com.dexwin.notes.dao;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.dexwin.notes.entity.Note;

@Repository
public interface NoteRepository extends JpaRepository<Note,Integer> {

	// search query.
//    List<Note> findNoteByTitleOrContent(String title, String content);
    
    List<Note> findNoteByTitleContainingOrContentContaining(String title, String content, Pageable paginationRequest);
	
}
