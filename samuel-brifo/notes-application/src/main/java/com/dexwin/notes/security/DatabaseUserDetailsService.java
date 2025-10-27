package com.dexwin.notes.security;

import static com.dexwin.notes.security.NotesSecurityConfiguration.passwordEncoder;
import static org.springframework.security.core.userdetails.User.builder;


import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.hibernate.NonUniqueResultException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.dexwin.notes.dao.UserRepository;

@Service
public class DatabaseUserDetailsService implements NotesUserDetailsService  {
	
	private UserRepository userRepository;
			
	private PasswordEncoder passwordEncoder;

	 public DatabaseUserDetailsService(UserRepository userRepository) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder(); 
	}
	 

	 public User createUser(User user) {		
		
		UserDetails userDetail = builder()
				.username(user.getUsername())
				.password(passwordEncoder.encode(user.getPassword()))
				.build();
	
		user.setUsername(userDetail.getUsername());
		user.setPassword(userDetail.getPassword());
		
		user = userRepository.save(user); // no authorities
		
		
		return user;

	}


	 @Override
	 public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		 User user = null;
		 UserDetails userDetail = null;

		 user = userRepository.findUserByUsername(username);
		
		 if(user == null) {
			 // does not exist
		 }else {
				 userDetail = builder()
						.username(user.getUsername())
						.password(user.getPassword())
						.build();
		 }
	
		 return userDetail;
	 }

	

	




}
