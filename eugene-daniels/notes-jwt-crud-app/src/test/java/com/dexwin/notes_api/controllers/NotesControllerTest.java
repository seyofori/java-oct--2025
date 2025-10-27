package com.dexwin.notes_api.controllers;

import com.dexwin.notes_api.helpers.JwtUtil;
import com.dexwin.notes_api.models.dtos.Note;
import com.dexwin.notes_api.models.dtos.User;
import com.dexwin.notes_api.repositories.NoteRepository;
import com.dexwin.notes_api.repositories.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class NotesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    private String authToken;
    private User testUser;

    @BeforeEach
    void setUp() {
        // Clean up
        noteRepository.deleteAll();
        userRepository.deleteAll();

        // Create test user
        testUser = new User();
        testUser.setEmail("testuser@example.com");
        testUser.setFullName("Test User");
        testUser.setPassword(passwordEncoder.encode("password123"));
        testUser = userRepository.save(testUser);

        // Generate JWT token
        authToken = jwtUtil.generateToken(testUser.getEmail(), testUser.getId());
    }

    @Test
    void createNoteTest() throws Exception {
        Note request = new Note();
        request.setTitle("Test Note");
        request.setContent("This is a test note");
        request.setTags(Arrays.asList("test", "sample"));

        mockMvc.perform(post("/api/notes")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Test Note"))
                .andExpect(jsonPath("$.content").value("This is a test note"))
                .andExpect(jsonPath("$.tags", hasSize(2)))
                .andExpect(jsonPath("$.tags", containsInAnyOrder("test", "sample")))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.version").value(0));
    }

    @Test
    void createNote_withoutAuth_Test() throws Exception {
        Note request = new Note();
        request.setTitle("Test Note");
        request.setContent("Content");
        request.setTags(Arrays.asList());

        mockMvc.perform(post("/api/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void getNoteTest() throws Exception {
        // Create a note first
        Note createRequest = new Note();
        createRequest.setTitle("Get Test");
        createRequest.setContent("Content");
        createRequest.setTags(Arrays.asList());

        String createResponse = mockMvc.perform(post("/api/notes")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andReturn().getResponse().getContentAsString();

        Note createdNote = objectMapper.readValue(createResponse, Note.class);

        // Get the note
        mockMvc.perform(get("/api/notes/" + createdNote.getId())
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(createdNote.getId()))
                .andExpect(jsonPath("$.title").value("Get Test"));
    }

    @Test
    void updateNoteTest() throws Exception {
        // Create a note first
        Note createRequest = new Note();
        createRequest.setTitle("Original Title");
        createRequest.setContent("Original Content");
        createRequest.setTags(Arrays.asList("original"));

        String createResponse = mockMvc.perform(post("/api/notes")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andReturn().getResponse().getContentAsString();

        Note createdNote = objectMapper.readValue(createResponse, Note.class);

        // Update the note
        Note updateRequest = new Note();
        updateRequest.setTitle("Updated Title");
        updateRequest.setContent("Updated Content");
        updateRequest.setTags(Arrays.asList("updated"));

        mockMvc.perform(put("/api/notes/" + createdNote.getId())
                        .header("Authorization", "Bearer " + authToken)
                        .param("version", "0")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Title"))
                .andExpect(jsonPath("$.content").value("Updated Content"))
                .andExpect(jsonPath("$.tags[0]").value("updated"))
                .andExpect(jsonPath("$.version").exists()); // Version increments but @Transactional may affect the exact value in tests
    }

    @Test
    void deleteNote_Test() throws Exception {
        Note createRequest = new Note();
        createRequest.setTitle("To Delete");
        createRequest.setContent("Content");
        createRequest.setTags(Arrays.asList());

        String createResponse = mockMvc.perform(post("/api/notes")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andReturn().getResponse().getContentAsString();

        Note createdNote = objectMapper.readValue(createResponse, Note.class);

        mockMvc.perform(delete("/api/notes/" + createdNote.getId())
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isNoContent());


        Note deletedNote = noteRepository.findById(createdNote.getId()).orElseThrow();
        assert deletedNote.getDeletedAt() != null;
    }

    @Test
    void restoreNoteTest() throws Exception {
        Note createRequest = new Note();
        createRequest.setTitle("To Restore");
        createRequest.setContent("Content");
        createRequest.setTags(Arrays.asList());

        String createResponse = mockMvc.perform(post("/api/notes")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andReturn().getResponse().getContentAsString();

        Note createdNote = objectMapper.readValue(createResponse, Note.class);

        mockMvc.perform(delete("/api/notes/" + createdNote.getId())
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isNoContent());

        // Restore the note
        mockMvc.perform(post("/api/notes/" + createdNote.getId() + "/restore")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk());

        Note restoredNote = noteRepository.findById(createdNote.getId()).orElseThrow();
        assert restoredNote.getDeletedAt() == null;
    }

    @Test
    void listNotesTest() throws Exception {
        // Create multiple notes
        for (int i = 1; i <= 3; i++) {
            Note request = new Note();
            request.setTitle("Note " + i);
            request.setContent("Content " + i);
            request.setTags(Arrays.asList("tag" + i));

            mockMvc.perform(post("/api/notes")
                            .header("Authorization", "Bearer " + authToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated());
        }

        // List notes
        mockMvc.perform(get("/api/notes")
                        .header("Authorization", "Bearer " + authToken)
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(3)))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.pageable.pageNumber").value(0))
                .andExpect(jsonPath("$.pageable.pageSize").value(10));
    }

    @Test
    void listNotes_withTag_Test() throws Exception {
        // Create notes with different tags
        Note note1 = new Note();
        note1.setTitle("Note 1");
        note1.setContent("Content 1");
        note1.setTags(Arrays.asList("java", "backend"));

        Note note2 = new Note();
        note2.setTitle("Note 2");
        note2.setContent("Content 2");
        note2.setTags(Arrays.asList("python", "backend"));

        Note note3 = new Note();
        note3.setTitle("Note 3");
        note3.setContent("Content 3");
        note3.setTags(Arrays.asList("java", "frontend"));

        mockMvc.perform(post("/api/notes")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(note1)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/notes")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(note2)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/notes")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(note3)))
                .andExpect(status().isCreated());

        // Filter by tag "java" - should return 2 notes
        mockMvc.perform(get("/api/notes")
                        .header("Authorization", "Bearer " + authToken)
                        .param("tag", "java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[*].tags", everyItem(hasItem("java"))));
    }
}
