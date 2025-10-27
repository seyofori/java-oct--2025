package com.dexwin.notes.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dexwin.notes.dao.NoteRepository;
import com.dexwin.notes.entity.Note;
import com.dexwin.notes.service.NoteService;

@Service
public class NoteServiceImpl implements NoteService {

	private static final Logger LOGGER = LoggerFactory.getLogger(NoteServiceImpl.class);

	private NoteRepository noteRepository;

	public NoteServiceImpl(NoteRepository noteRepository) {
		this.noteRepository = noteRepository;
	}

	@Transactional
	@Override
	public Note createNote(Note note) {
		LOGGER.info("inside createNote ");

		note.setCreatedAt(LocalDateTime.now());
		return noteRepository.save(note);
	}

	@Override
	public Note listNote(int noteId) {
		LOGGER.info("inside listNote ");

		Note tempNote = null;
		try {
			tempNote = noteRepository.findById(noteId).get();
		} catch (Exception e) {
			LOGGER.error("listNote Exception :: " + e.getMessage());
		}

		return tempNote;
	}

	@Override
	public List<Note> listAllNotes(PageRequest paginationRequest) {
		LOGGER.info("inside listAllNotes ");

		List<Note> list = null;
		try {

			paginationRequest = paginationRequest.withSort(Sort.by("updatedAt"));
			list = noteRepository.findAll(paginationRequest).getContent();
		} catch (Exception e) {
			LOGGER.error("listAllNotes Exception :: " + e.getMessage());
		}

		return list;
	}

	@Override
	public Note updateNote(Note note) {
		LOGGER.info("inside updateNote ");

		Note theOldNote = listNote(note.getId()); // find old note
		if (null != theOldNote) {
			theOldNote.setContent(note.getContent());
			theOldNote.setTags(note.getTags());
			theOldNote.setTitle(note.getTitle());
			theOldNote.setUpdatedAt(LocalDateTime.now());
			theOldNote = noteRepository.save(theOldNote);
		}

		return theOldNote;
	}

	@Override
	public byte deleteNote(int noteId) {
		LOGGER.info("inside deleteNote ");

		Note note = listNote(noteId);
		byte status = 0; // failed.
		try {

			note.setDeletedAt(LocalDateTime.now());
			noteRepository.delete(note);
			status = 1;

		} catch (Exception e) {
			LOGGER.error("deleteNote Exception :: " + e.getMessage());
		}

		return status;

	}

	@Override
	public List<Note> searchNotes(String title, String content, PageRequest paginationRequest) {
		LOGGER.info("inside searchNotes ");

		List<Note> list = null;
		try {

			paginationRequest = paginationRequest.withSort(Sort.by("updatedAt"));
			list = noteRepository.findNoteByTitleContainingOrContentContaining(title, content, paginationRequest);

			if (null != list) {
				if (!list.isEmpty()) {
					return list;
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
			LOGGER.error("searchNotes service exception :: " + e.getMessage());
		}

		return list;
	}

	@Override
	public List<Note> listAllNotes(PageRequest paginationRequest, List<String> tags) {
		LOGGER.info("inside listAllNotes ");

		try {

			paginationRequest = paginationRequest.withSort(Sort.by("updatedAt"));
			List<Note> list = noteRepository.findAll(paginationRequest).getContent();
			final List<Note> filteredNotes = new ArrayList<>();
			list.forEach(note -> {

				List<String> theNoteTags = Arrays.asList(note.getTags());
				theNoteTags.forEach(noteTag -> {

					LOGGER.info("note-tag ::" + noteTag);

					for (int i = 0; i < tags.size(); i++) {

						// tag normalization - case search, whitespace trimming.
						if (noteTag.equals(tags.get(i).trim())) {
							LOGGER.info("note-tag  " + noteTag + " found ::" + " tags : " + tags.get(i));
							filteredNotes.add(note);
						}
					}

				});

			});

			return filteredNotes;

		} catch (Exception e) {
			LOGGER.error("listAllNotes Exception :: " + e.getMessage());
		}

		return null;
	}

}
