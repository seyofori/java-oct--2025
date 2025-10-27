package com.dexwin.notes_api.integration;

import com.dexwin.notes_api.helpers.JwtUtil;
import com.dexwin.notes_api.models.dtos.Note;
import com.dexwin.notes_api.models.dtos.User;
import com.dexwin.notes_api.repositories.NoteRepository;
import com.dexwin.notes_api.repositories.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration test for Notes API using Testcontainers
 * Tests full stack with real PostgreSQL database
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class NotesIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
        registry.add("spring.flyway.enabled", () -> "true");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String authToken;
    private User testUser;

    @BeforeEach
    void setUp() {
        // Clean up database
        noteRepository.deleteAll();
        userRepository.deleteAll();

        // Create test user
        testUser = new User();
        testUser.setEmail("integration@test.com");
        testUser.setFullName("Integration Test User");
        testUser.setPassword(passwordEncoder.encode("password123"));
        testUser = userRepository.save(testUser);

        // Generate JWT token
        authToken = jwtUtil.generateToken(testUser.getEmail(), testUser.getId());
    }

    @Test
    @Order(1)
    public void shouldCreateNoteWithRealDatabase() throws Exception {
        Note newNote = new Note();
        newNote.setTitle("Integration Test Note");
        newNote.setContent("This note is created in a real PostgreSQL database");
        newNote.setTags(Arrays.asList("integration", "test", "database"));

        mockMvc.perform(post("/api/notes")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newNote)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Integration Test Note"))
                .andExpect(jsonPath("$.content").value("This note is created in a real PostgreSQL database"))
                .andExpect(jsonPath("$.tags", hasSize(3)))
                .andExpect(jsonPath("$.tags", hasItems("integration", "test", "database")))
                .andExpect(jsonPath("$.version").value(0))
                .andExpect(jsonPath("$.createdAt").isNotEmpty());

        List<Note> notes = noteRepository.findAll();
        Assertions.assertEquals(1, notes.size());
        Assertions.assertEquals("Integration Test Note", notes.get(0).getTitle());
    }

    @Test
    @Order(2)
    void shouldRetrieveNotesWithSearchAndPagination() throws Exception {
        createTestNote("First Note", "Content about Java programming", Arrays.asList("java", "programming"));
        createTestNote("Second Note", "Content about Spring Boot", Arrays.asList("spring", "boot", "java"));
        createTestNote("Third Note", "Content about Docker containers", Arrays.asList("docker", "containers"));
        createTestNote("Fourth Note", "More Java content here", Arrays.asList("java", "tutorial"));
        createTestNote("Fifth Note", "Python programming guide", Arrays.asList("python", "programming"));

        mockMvc.perform(get("/api/notes")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(5)))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.pageable.pageNumber").value(0))
                .andExpect(jsonPath("$.pageable.pageSize").value(10));

        mockMvc.perform(get("/api/notes")
                        .param("search", "Java")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[*].title", hasItem("First Note")))
                .andExpect(jsonPath("$.content[*].title", hasItem("Fourth Note")));

        mockMvc.perform(get("/api/notes")
                        .param("search", "Docker")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Third Note"));

        mockMvc.perform(get("/api/notes")
                        .param("tag", "java")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(3)))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.content[*].tags", everyItem(hasItem("java"))));

        mockMvc.perform(get("/api/notes")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sortBy", "title")
                        .param("sortDir", "ASC")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.pageable.pageNumber").value(0))
                .andExpect(jsonPath("$.pageable.pageSize").value(2))
                .andExpect(jsonPath("$.content[0].title").value("Fifth Note"))
                .andExpect(jsonPath("$.content[1].title").value("First Note"));

        mockMvc.perform(get("/api/notes")
                        .param("page", "1")
                        .param("size", "2")
                        .param("sortBy", "title")
                        .param("sortDir", "ASC")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.pageable.pageNumber").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Fourth Note"))
                .andExpect(jsonPath("$.content[1].title").value("Second Note"));

        mockMvc.perform(get("/api/notes")
                        .param("search", "programming")
                        .param("page", "0")
                        .param("size", "1")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    @Order(3)
    @DisplayName("Should update note with optimistic locking")
    void shouldUpdateNoteWithOptimisticLocking() throws Exception {
        Note note = createTestNote("Original Title", "Original content", Arrays.asList("original"));

        Note updateRequest = new Note();
        updateRequest.setTitle("Updated Title");
        updateRequest.setContent("Updated content");
        updateRequest.setTags(Arrays.asList("updated"));

        mockMvc.perform(put("/api/notes/" + note.getId())
                        .param("version", "0")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(note.getId()))
                .andExpect(jsonPath("$.title").value("Updated Title"))
                .andExpect(jsonPath("$.content").value("Updated content"))
                .andExpect(jsonPath("$.version").value(1))
                .andExpect(jsonPath("$.updatedAt").isNotEmpty());

        Note updatedNote = noteRepository.findById(note.getId()).orElseThrow();
        Assertions.assertEquals("Updated Title", updatedNote.getTitle());
        Assertions.assertEquals(1L, updatedNote.getVersion());
    }

    @Test
    @Order(4)
    @DisplayName("Should soft delete and restore note")
    void shouldSoftDeleteAndRestoreNote() throws Exception {
        Note note = createTestNote("Note to Delete", "This will be soft deleted", Arrays.asList("delete"));
        Long noteId = note.getId();

        mockMvc.perform(delete("/api/notes/" + noteId)
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isNoContent());

        Note deletedNote = noteRepository.findById(noteId).orElseThrow();
        Assertions.assertNotNull(deletedNote.getDeletedAt());

        mockMvc.perform(get("/api/notes")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.id == " + noteId + ")]").doesNotExist());

        mockMvc.perform(post("/api/notes/" + noteId + "/restore")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk());

        Note restoredNote = noteRepository.findById(noteId).orElseThrow();
        Assertions.assertNull(restoredNote.getDeletedAt());

        mockMvc.perform(get("/api/notes")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.id == " + noteId + ")]").exists());
    }

    @Test
    @Order(5)
    void shouldIsolateNotesByUser() throws Exception {
        // Create a note for the first user
        Note user1Note = new Note();
        user1Note.setTitle("User 1 Note");
        user1Note.setContent("Content for user 1");
        user1Note.setTags(List.of("user1"));

        mockMvc.perform(post("/api/notes")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user1Note)))
                .andExpect(status().isCreated());

        // Create a second user
        User user2 = new User();
        user2.setEmail("user2@test.com");
        user2.setFullName("User 2");
        user2.setPassword(passwordEncoder.encode("password123"));
        user2 = userRepository.save(user2);
        String user2Token = jwtUtil.generateToken(user2.getEmail(), user2.getId());

        // User 2 should have no notes initially
        mockMvc.perform(get("/api/notes")
                        .header("Authorization", "Bearer " + user2Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements").value(0));

        // Create a note for user 2
        Note user2Note = new Note();
        user2Note.setTitle("User 2 Note");
        user2Note.setContent("Content for user 2");
        user2Note.setTags(List.of("user2"));

        mockMvc.perform(post("/api/notes")
                        .header("Authorization", "Bearer " + user2Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user2Note)))
                .andExpect(status().isCreated());

        // User 1 should only see their own note
        mockMvc.perform(get("/api/notes")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title").value("User 1 Note"));

        // User 2 should only see their own note
        mockMvc.perform(get("/api/notes")
                        .header("Authorization", "Bearer " + user2Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title").value("User 2 Note"));

        // Database should have 2 notes total
        Assertions.assertEquals(2, noteRepository.count());
    }

    @Test
    @Order(6)
    void shouldHandleUnauthorizedAccess() throws Exception {
        mockMvc.perform(get("/api/notes"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/notes")
                        .header("Authorization", "Bearer invalid_token"))
                .andExpect(status().isForbidden());
    }

    private Note createTestNote(String title, String content, List<String> tags) {
        Note note = new Note();
        note.setTitle(title);
        note.setContent(content);
        note.setTags(tags);
        note.setUser(testUser);
        note.setCreatedAt(LocalDateTime.now());
        return noteRepository.save(note);
    }
}