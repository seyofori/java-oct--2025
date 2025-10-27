package com.dexwin.notes.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.dexwin.notes.security.User;

@Repository
public interface UserRepository extends JpaRepository<User,Integer> {

	User findUserByUsername(String username);    
	
}
