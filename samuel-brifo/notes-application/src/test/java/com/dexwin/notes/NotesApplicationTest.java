package com.dexwin.notes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.dexwin.notes.dao.NoteRepository;
import com.dexwin.notes.entity.Note;
import com.dexwin.notes.service.NoteService;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class NotesApplicationTest {

	@Test
	void contextLoads() {
	}
	

	@MockitoBean
	NoteService noteService;
	
    @Autowired
    private NoteRepository noteRepository;
    

    
    @Test
    void testCreateNote() {
        // Given
        Note note = new Note();
        note.setContent("note application created this mocked note");
        note.setCreatedAt(LocalDateTime.parse("2025-10-22T16:05:52.104725"));
        note.setUpdatedAt(LocalDateTime.parse("2025-10-22T16:11:30.770109"));
        note.setTitle("mock note");
        note.setTags(new String[]{"basic","user-guide"});
         
       note = noteRepository.save(note);
       
       assertNotNull(note);

    }
   
    @Test
    void testThatSearchPaginationReturnsSetFixedOfCreatedNotes() throws Exception {
        
        int page = 0;
       final int size = 5;
		PageRequest paginationRequest = PageRequest.of(page, size);
		
		String title = "mock note";
		String content = "note application";

		Note note1 = new Note();
		note1.setContent("note application created this beta note");
		note1.setCreatedAt(LocalDateTime.parse("2025-10-22T16:05:52.104725"));
		note1.setUpdatedAt(LocalDateTime.parse("2025-10-22T16:11:30.770109"));
		note1.setTitle("come on note");
		note1.setTags(new String[]{"basic","user-guide"});
		note1 = noteRepository.save(note1);

        
		Note note2 = new Note();
		note2.setContent("note application created this free note");
		note2.setCreatedAt(LocalDateTime.parse("2025-10-22T16:05:52.104725"));
		note2.setUpdatedAt(LocalDateTime.parse("2025-10-22T16:11:30.770109"));
		note2.setTitle("mock note");
		note2.setTags(new String[]{"basic","user-guide"});
		note2 = noteRepository.save(note2);

		Note note3 = new Note();
		note3.setContent("note application created this red note");
		note3.setCreatedAt(LocalDateTime.parse("2025-10-22T16:05:52.104725"));
		note3.setUpdatedAt(LocalDateTime.parse("2025-10-22T16:11:30.770109"));
		note3.setTitle("mock note beta");
		note3.setTags(new String[]{"basic","user-guide"});
		note3 = noteRepository.save(note3);

		Note note4 = new Note();
		note4.setContent("note application created this warning note");
		note4.setCreatedAt(LocalDateTime.parse("2025-10-22T16:05:52.104725"));
		note4.setUpdatedAt(LocalDateTime.parse("2025-10-22T16:11:30.770109"));
		note4.setTitle("mock note");
		note4.setTags(new String[]{"basic","user-guide"});
		note4 = noteRepository.save(note4);

		
		Note note5 = new Note();
		note5.setContent("note application created this official note");
		note5.setCreatedAt(LocalDateTime.parse("2025-10-22T16:05:52.104725"));
		note5.setUpdatedAt(LocalDateTime.parse("2025-10-22T16:11:30.770109"));
		note5.setTitle("mock note");
		note5.setTags(new String[]{"basic","user-guide"});
		note5 = noteRepository.save(note5);

		
		
	     List<Note> list = noteRepository.findNoteByTitleContainingOrContentContaining(title, content, paginationRequest);

	     assertEquals(size, list.size());
    }
    
    
    
    @Test
    void testThatSearchPaginationFailsReturnsForLimitedSetOfCreatedNotes() throws Exception {
        
        int page = 0;
       final int size = 5 - 1;
		PageRequest paginationRequest = PageRequest.of(page, size);
		
		String title = "mock note";
		String content = "note application";

		Note note1 = new Note();
		note1.setContent("xxxxxxxxxxx");
		note1.setCreatedAt(LocalDateTime.parse("2025-10-22T16:05:52.104725"));
		note1.setUpdatedAt(LocalDateTime.parse("2025-10-22T16:11:30.770109"));
		note1.setTitle("different title");
		note1.setTags(new String[]{"basic","user-guide"});
		note1 = noteRepository.save(note1);

        
		Note note2 = new Note();
		note2.setContent("note application created this free note");
		note2.setCreatedAt(LocalDateTime.parse("2025-10-22T16:05:52.104725"));
		note2.setUpdatedAt(LocalDateTime.parse("2025-10-22T16:11:30.770109"));
		note2.setTitle("mock note");
		note2.setTags(new String[]{"basic","user-guide"});
		note2 = noteRepository.save(note2);

		Note note3 = new Note();
		note3.setContent("note application created this red note");
		note3.setCreatedAt(LocalDateTime.parse("2025-10-22T16:05:52.104725"));
		note3.setUpdatedAt(LocalDateTime.parse("2025-10-22T16:11:30.770109"));
		note3.setTitle("mock note beta");
		note3.setTags(new String[]{"basic","user-guide"});
		note3 = noteRepository.save(note3);

		Note note4 = new Note();
		note4.setContent("note application created this warning note");
		note4.setCreatedAt(LocalDateTime.parse("2025-10-22T16:05:52.104725"));
		note4.setUpdatedAt(LocalDateTime.parse("2025-10-22T16:11:30.770109"));
		note4.setTitle("mock note");
		note4.setTags(new String[]{"basic","user-guide"});
		note4 = noteRepository.save(note4);

		
		Note note5 = new Note();
		note5.setContent("note application created this official note");
		note5.setCreatedAt(LocalDateTime.parse("2025-10-22T16:05:52.104725"));
		note5.setUpdatedAt(LocalDateTime.parse("2025-10-22T16:11:30.770109"));
		note5.setTitle("mock note");
		note5.setTags(new String[]{"basic","user-guide"});
		note5 = noteRepository.save(note5);

		
		
	     List<Note> list = noteRepository.findNoteByTitleContainingOrContentContaining(title, content, paginationRequest);

	     assertEquals(size, list.size());
    }




}
