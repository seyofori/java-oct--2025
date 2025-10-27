package com.dexwin.notes;

import static org.springframework.security.core.userdetails.User.builder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;

import com.dexwin.notes.controller.NoteController;
import com.dexwin.notes.entity.Note;
import com.dexwin.notes.security.DatabaseUserDetailsService;
import com.dexwin.notes.security.NotesJwtFilter;
import com.dexwin.notes.security.NotesJwtUtil;
import com.dexwin.notes.security.NotesUserDetailsService;
import com.dexwin.notes.security.User;
import com.dexwin.notes.service.NoteService;


@WebMvcTest(NoteController.class)
class NoteControllerTest {
	

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean 
	private NoteService noteService;
    
    @MockitoBean 
   	private DaoAuthenticationProvider databaseAuthentication;
    
    
    @MockitoBean 
   	private AuthenticationManager authenticationManager;
    
    @MockitoBean 
  	private NotesJwtFilter notesJwtFilter;
      
    @MockitoBean 
   	private SecurityFilterChain securityFilterChain; 
       
    
    @MockitoBean 
    private NotesJwtUtil notesJwtUtil;
    
    @MockitoBean 
	private NotesUserDetailsService notesUserDetailsService; 
    
    @MockitoBean 
   	private DatabaseUserDetailsService databaseUserDetailsService; 
       
    // get user authentication   
    String getUserAuthentication() throws Exception {
    	
        User user = new User();
        user.setUsername("Jorge58");
        user.setPassword("007");

    	UserDetails userDetail = builder()
				.username(user.getUsername())
				.password(user.getPassword())
				.build();
    	
    	 Mockito.when(notesJwtUtil.generateToken(userDetail))
         .thenReturn("eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJKb3JnZTU4IiwiaWF0IjoxNzYxMjE0OTU2LCJleHAiOjE3NjEyMTg1NTZ9.CBbYG2udg-qqbO9mnzh6NIUcTTBRxl-0FzmRLJdruss");
		
    	return notesJwtUtil.generateToken(userDetail);
   
    }
  
    @Test
    void testListNote() throws Exception {
    
    Note note = new Note();
    note.setContent("note application created this mocked note");
    note.setCreatedAt(LocalDateTime.parse("2025-10-22T16:05:52.104725"));
    note.setUpdatedAt(LocalDateTime.parse("2025-10-22T16:11:30.770109"));
    note.setId(2);
    note.setTitle("mock note");
    note.setTags(new String[]{"basic","user-guide"});
     
    Mockito.when(noteService.listNote(2))
      .thenReturn(note);
      
     mockMvc.perform(get("/api/notes/{note_id}", 2).header("Authorization", "Bearer "+getUserAuthentication()))
        .andDo(print())       
        .andExpect(status().isOk()).andDo(print());
     
     
        
    }
}