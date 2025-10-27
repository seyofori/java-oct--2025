package com.dexwin.notes.controller;

import java.awt.print.Book;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dexwin.notes.entity.Note;
import com.dexwin.notes.response.NotesApiResponse;
import com.dexwin.notes.service.NoteService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.media.ExampleObject;

@RestController
@RequestMapping("/api")
@Tag(name = "Note Controller", description = "Notes CRUD")
public class NoteController {

	private static final Logger LOGGER = LoggerFactory.getLogger(NoteController.class);

	private NoteService noteService;

	public NoteController(NoteService noteService) {
		this.noteService = noteService;
	}

	@Operation(summary = "Create a new note")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Successful API call.", content = {
					@Content(mediaType = "application/json", schema = @Schema(implementation = NotesApiResponse.class), examples = @ExampleObject(value = """
									      {
							    "status": null,
							    "code": 200,
							    "message": "Note was successfully created!",
							    "data": {
							        "id": 252,
							        "title": "title 2025 ",
							        "content": "note application created this cross-platform note",
							        "tags": [
							            "beginner",
							            "request",
							            "basic"
							        ],
							        "createdAt": "2025-10-23T10:23:04.6320317",
							        "updatedAt": null,
							        "deletedAt": null
							    }
							}
									       """)) }),
			@ApiResponse(responseCode = "500", description = "Failed API call", content = {
					@Content(mediaType = "application/json", schema = @Schema(implementation = NotesApiResponse.class)) }) })
	@RequestMapping(value = "/notes", method = RequestMethod.POST)
	public NotesApiResponse<Note> createNote(
			@io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Note to create", required = true, content = @Content(mediaType = "application/json", schema = @Schema(implementation = Note.class), examples = @ExampleObject(value = """
						{
						"title":"request",
						"content":"note application created this demo note",
						"tags":["beginner","request"]
						}
					"""))) @RequestBody @Valid Note note) {
		LOGGER.info("createNote request {}", note);
		Note theCreatedNote = noteService.createNote(note);
		NotesApiResponse<Note> notesApiResponse = null;
		if (theCreatedNote != null) {
			notesApiResponse = new NotesApiResponse<>();
			notesApiResponse.setCode(200);
			notesApiResponse.setData(theCreatedNote);
			notesApiResponse.setMessage("Note was successfully created!");
		} else {
			notesApiResponse = new NotesApiResponse<>();
			notesApiResponse.setCode(500);
			notesApiResponse.setData(theCreatedNote);
			notesApiResponse.setMessage("Note creation failed.");
		}

		return notesApiResponse;
	}

	@Operation(summary = "Get a note by its id")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Successful API call", content = {
					@Content(mediaType = "application/json", schema = @Schema(implementation = NotesApiResponse.class), examples = @ExampleObject(value = """
							{
							    "status": null,
							    "code": 200,
							    "message": "Note was found!",
							    "data": {
							        "id": 2,
							        "title": "create note 2",
							        "content": "note application created this note 2",
							        "tags": [
							            "advanced",
							            "second"
							        ],
							        "createdAt": "2025-10-22T16:05:52.104725",
							        "updatedAt": "2025-10-22T16:11:30.770109",
							        "deletedAt": null
							    }
							}
							  """)) }),
			@ApiResponse(responseCode = "500", description = "Failed API call", content = {
					@Content(mediaType = "application/json", schema = @Schema(implementation = NotesApiResponse.class)) }) })
	@RequestMapping(value = "/notes/{note_id}", method = RequestMethod.GET)
	public NotesApiResponse<Note> listNoteByNoteId(
			@Parameter(description = "The id of a created note", example = "1") @PathVariable("note_id") int noteId) {
		LOGGER.info("listNoteByNoteId request {}", noteId);

		Note theNote = noteService.listNote(noteId);
		NotesApiResponse<Note> notesApiResponse = null;
		if (theNote != null) {
			notesApiResponse = new NotesApiResponse<>();
			notesApiResponse.setCode(200);
			notesApiResponse.setData(theNote);
			notesApiResponse.setMessage("Note was found!");
		} else {
			notesApiResponse = new NotesApiResponse<>();
			notesApiResponse.setCode(404);
			notesApiResponse.setData(theNote);
			notesApiResponse.setMessage("Note was not found.");
		}

		return notesApiResponse;
	}

	@Operation(summary = "Get all notes")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Successful API call", content = {
					@Content(mediaType = "application/json", schema = @Schema(implementation = NotesApiResponse.class), examples = @ExampleObject(value = """
									      {
							    "status": "success",
							    "code": 200,
							    "message": "listing notes was successful!",
							    "data": [
							        {
							            "id": 2,
							            "title": "create note 2",
							            "content": "note application created this note 2",
							            "tags": [
							                "advanced",
							                "second"
							            ],
							            "createdAt": "2025-10-22T16:05:52.104725",
							            "updatedAt": "2025-10-22T16:11:30.770109",
							            "deletedAt": null
							        },
							        {
							            "id": 54,
							            "title": "create note 248",
							            "content": "note application created this note",
							            "tags": [
							                "beginner"
							            ],
							            "createdAt": "2025-10-22T17:05:29.97584",
							            "updatedAt": null,
							            "deletedAt": null
							        }
							    ]
							}
								       """)) }),
			@ApiResponse(responseCode = "500", description = "Failed API call", content = {
					@Content(mediaType = "application/json", schema = @Schema(implementation = NotesApiResponse.class)) }) })
	@RequestMapping(value = "/notes", method = RequestMethod.GET)
	public NotesApiResponse<List<Note>> listAllNotes(
			@Parameter(description = "number of list pages", example = "5") @RequestParam("page") int page,
			@Parameter(description = "number of notes to list on search pages", example = "10") @RequestParam("size") int size,
			@Parameter(description = "tags of notes to filter listing", example = "   beginner    ,     advanced ") @RequestParam(value = "tags", required = false) List<String> tags) {
		LOGGER.info("listAllNotes pagination request :: page {}, size {}", page, size);

		PageRequest paginationRequest = PageRequest.of(page, size);

		List<Note> list = null;
		NotesApiResponse<List<Note>> notesApiResponse = null;
		if (null != tags && !tags.isEmpty()) {
			LOGGER.info("listAllNotes filtering request :: tags {}", tags);
			// do notes listing with filtering by tags.
			list = noteService.listAllNotes(paginationRequest, tags);

			if (null != list && !list.isEmpty()) {
				notesApiResponse = new NotesApiResponse<>();
				notesApiResponse.setCode(200);
				notesApiResponse.setStatus("success");
				notesApiResponse.setData(list);
				notesApiResponse.setMessage("filtering listing notes by tags was successful!");
			} else {
				notesApiResponse = new NotesApiResponse<>();
				notesApiResponse.setCode(500);
				notesApiResponse.setStatus("failed");
				notesApiResponse.setData(list);
				notesApiResponse.setMessage("filtering listing notes by tags failed!");
			}
		} else {
			LOGGER.info("listAllNotes no filtering");
			// no filtering.
			list = noteService.listAllNotes(paginationRequest);
			if (null != list && !list.isEmpty()) {
				notesApiResponse = new NotesApiResponse<>();
				notesApiResponse.setCode(200);
				notesApiResponse.setStatus("success");
				notesApiResponse.setData(list);
				notesApiResponse.setMessage("listing notes was successful!");
			} else {
				notesApiResponse = new NotesApiResponse<>();
				notesApiResponse.setCode(500);
				notesApiResponse.setStatus("failed");
				notesApiResponse.setData(list);
				notesApiResponse.setMessage("list notes failed.");
			}

		}

		return notesApiResponse;

	}

	@Operation(summary = "Search notes by title or content")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Successful API call", content = {
					@Content(mediaType = "application/json", schema = @Schema(implementation = NotesApiResponse.class), examples = @ExampleObject(value = """
										     {
							    "status": "success",
							    "code": 200,
							    "message": "search was successful!",
							    "data": [
							        {
							            "id": 2,
							            "title": "create note 2",
							            "content": "note application created this note 2",
							            "tags": [
							                "advanced",
							                "second"
							            ],
							            "createdAt": "2025-10-22T16:05:52.104725",
							            "updatedAt": "2025-10-22T16:11:30.770109",
							            "deletedAt": null
							        },
							        {
							            "id": 54,
							            "title": "create note 248",
							            "content": "note application created this note",
							            "tags": [
							                "beginner"
							            ],
							            "createdAt": "2025-10-22T17:05:29.97584",
							            "updatedAt": null,
							            "deletedAt": null
							        },
							        {
							            "id": 56,
							            "title": "create note 233",
							            "content": "note application created this note",
							            "tags": [
							                "beginner"
							            ],
							            "createdAt": "2025-10-22T17:05:37.089219",
							            "updatedAt": null,
							            "deletedAt": null
							        },
							        {
							            "id": 59,
							            "title": "create note 140",
							            "content": "note application created this note",
							            "tags": [
							                "beginner",
							                "friendly"
							            ],
							            "createdAt": "2025-10-22T17:06:00.422795",
							            "updatedAt": null,
							            "deletedAt": null
							        }
							    ]
							}
										       """)) }),
			@ApiResponse(responseCode = "500", description = "Failed API call", content = {
					@Content(mediaType = "application/json", schema = @Schema(implementation = NotesApiResponse.class)) }) })
	@RequestMapping(value = "/search-notes", method = RequestMethod.GET)
	public NotesApiResponse<List<Note>> searchNotes(
			@Parameter(description = "title of note to search", example = "create") @RequestParam(value = "title", required = false) String title,
			@Parameter(description = "content of note to search", example = "note application created this haptic note") @RequestParam(value = "content", required = false) String content,
			@Parameter(description = "number of search pages", example = "5") @RequestParam("page") int page,
			@Parameter(description = "number of notes to list on search pages", example = "10") @RequestParam("size") int size) {

		LOGGER.info("searchNotes request :: title {},  content {}, page {}, size {}", title, content, page, size);

		PageRequest paginationRequest = PageRequest.of(page, size);
		List<Note> records = noteService.searchNotes(title, content, paginationRequest);
		NotesApiResponse<List<Note>> notesApiResponse = null;
		if (null != records && !records.isEmpty()) {
			notesApiResponse = new NotesApiResponse<>();
			notesApiResponse.setCode(200);
			notesApiResponse.setStatus("success");
			notesApiResponse.setData(records);
			notesApiResponse.setMessage("search was successful!");
		} else {
			notesApiResponse = new NotesApiResponse<>();
			notesApiResponse.setCode(500);
			notesApiResponse.setStatus("failed");
			notesApiResponse.setData(records);
			notesApiResponse.setMessage("search failed.");
		}

		return notesApiResponse;

	}

	@Operation(summary = "Update an old note")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Successful API call", content = {
					@Content(mediaType = "application/json", schema = @Schema(implementation = NotesApiResponse.class), examples = @ExampleObject(value = """
							 {
							"status": "success",
							"code": 200,
							"message": "Note was successfully updated!",
							"data": "string"
							 }
							  """)) }),
			@ApiResponse(responseCode = "500", description = "Failed API call", content = {
					@Content(mediaType = "application/json", schema = @Schema(implementation = NotesApiResponse.class)) }) })
	@RequestMapping(value = "/notes", method = RequestMethod.PUT)
	public NotesApiResponse<Note> updateNote(
			@io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Note to update", required = true, content = @Content(mediaType = "application/json", schema = @Schema(implementation = Note.class), examples = @ExampleObject(value = """
					{
						"id":3,
						"title":"create note 2",
						"content":"note application created this note 2",
						"tags":["beginner","second"]
					}
					"""))) @RequestBody @Valid Note note) {

		LOGGER.info("updateNote request :: {} ", note);

		Note theUpdatedNote = noteService.updateNote(note);
		NotesApiResponse<Note> notesApiResponse = null;
		if (theUpdatedNote != null) {
			notesApiResponse = new NotesApiResponse<>();
			notesApiResponse.setCode(200);
			notesApiResponse.setData(theUpdatedNote);
			notesApiResponse.setMessage("Note was successfully updated!");
		} else {
			notesApiResponse = new NotesApiResponse<>();
			notesApiResponse.setCode(500);
			notesApiResponse.setData(theUpdatedNote);
			notesApiResponse.setStatus("failed");
			notesApiResponse.setMessage("Note update failed.");
		}

		return notesApiResponse;
	}

	@Operation(summary = "Delete a note by its id")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Successful API call", content = {
					@Content(mediaType = "application/json", schema = @Schema(implementation = NotesApiResponse.class), examples = @ExampleObject(value = """
								     {
							    "status": "success",
							    "code": 200,
							    "message": "Note was successfully deleted!",
							    "data": null
							}
								       """)) }),
			@ApiResponse(responseCode = "500", description = "Failed API call", content = {
					@Content(mediaType = "application/json", schema = @Schema(implementation = NotesApiResponse.class)) }) })
	@RequestMapping(value = "/notes/{note_id}", method = RequestMethod.DELETE)
	public NotesApiResponse<Note> deleteNote(
			@Parameter(description = "The id of a created note", example = "1") @PathVariable("note_id") int noteId) {
		LOGGER.info("deleteNote request :: {} ", noteId);

		byte status = noteService.deleteNote(noteId);
		NotesApiResponse<Note> notesApiResponse = null;
		if (status != 0) {
			notesApiResponse = new NotesApiResponse<>();
			notesApiResponse.setCode(200);
			notesApiResponse.setStatus("success");
			notesApiResponse.setData(null);
			notesApiResponse.setMessage("Note was successfully deleted!");
		} else {
			notesApiResponse = new NotesApiResponse<>();
			notesApiResponse.setCode(500);
			notesApiResponse.setData(null);
			notesApiResponse.setStatus("failed");
			notesApiResponse.setMessage("delete note failed.");
		}

		return notesApiResponse;

	}
}
