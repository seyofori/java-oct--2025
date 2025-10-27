package com.dexwin.notes.security;

import org.springframework.security.core.userdetails.UserDetailsService;

public interface NotesUserDetailsService extends UserDetailsService {
	
	
	User createUser(User user);
	

}
