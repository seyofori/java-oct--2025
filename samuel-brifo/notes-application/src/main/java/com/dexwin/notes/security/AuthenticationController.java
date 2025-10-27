package com.dexwin.notes.security;

import static org.springframework.security.core.userdetails.User.builder;

import org.hibernate.NonUniqueResultException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.dexwin.notes.entity.Note;
import com.dexwin.notes.response.NotesApiResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import static com.dexwin.notes.security.NotesSecurityConfiguration.passwordEncoder;


@RestController
@Tag(name = "Authentication Controller", description = "API security")
public class AuthenticationController {
	
	
	private NotesJwtUtil notesJwtUtil;
	
	private DatabaseUserDetailsService databaseUserDetailsService;
	
	public AuthenticationController(NotesJwtUtil notesJwtUtil, DatabaseUserDetailsService databaseUserDetailsService) {
		this.notesJwtUtil = notesJwtUtil;
		this.databaseUserDetailsService = databaseUserDetailsService;
	}

	@Operation(summary = "Signup as a new user")
	@ApiResponses(value = { 
	   @ApiResponse(responseCode = "200", description = "Successful API call.",
	    content = { @Content(mediaType = "application/json",
	     schema = @Schema(implementation = NotesApiResponse.class),
	     examples=	 @ExampleObject(value = """
	     	{
	     	"status": "success",
	     	"code": 200,
	     	"message": "user signup was successful.",
	     	"data": {
	     		"id": 52,
	     		"username": "Jorge58",
	     		"password": "$2a$10$KAJAARqLDTogJBLdqH4wB.wqCJ6Lt/TwCH/tKMkC2aFQw/A1/16uK"
	     		}
	        }
	       """)) }),
	   @ApiResponse(responseCode = "500", description = "Failed API call", 
	    content = { @Content(mediaType = "application/json",
	  	      schema = @Schema(implementation = NotesApiResponse.class)) })
	   })
	@RequestMapping(value = "/user/signup", method = RequestMethod.POST)
	public NotesApiResponse<User> doUserSignup(@io.swagger.v3.oas.annotations.parameters.RequestBody(
		    description = "User request signup", required = true,
		    content = @Content(mediaType = "application/json",
		      schema = @Schema(implementation = User.class),
		      examples =  @ExampleObject(value = """
		      		{
		      		   "username":"james_bond",
		      		   "password":"007"
		      		}
		       """)))@RequestBody User user) {
		NotesApiResponse<User> notesApiResponse = null;
		   	

			UserDetails userDetail = databaseUserDetailsService.loadUserByUsername(user.getUsername());
			//check profile exists
			  if(userDetail != null) {
				notesApiResponse = new NotesApiResponse<>();
				notesApiResponse.setCode(500);
				notesApiResponse.setStatus("failed");
				notesApiResponse.setData(null);
				notesApiResponse.setMessage("signup failed. duplicate profile.");
				return notesApiResponse;
			}
			
	
		
		User theCreatedUser = databaseUserDetailsService.createUser(user);

		if (theCreatedUser != null) {
			notesApiResponse = new NotesApiResponse<>();
			notesApiResponse.setCode(200);
			notesApiResponse.setStatus("success");
			notesApiResponse.setData(theCreatedUser);
			notesApiResponse.setMessage("user signup was successful.");
		} else {
			notesApiResponse = new NotesApiResponse<>();
			notesApiResponse.setCode(500);
			notesApiResponse.setData(theCreatedUser);
			notesApiResponse.setMessage("user signup failed.");
		}

		return notesApiResponse;

	}

	
	
	@Operation(summary = "Login as a user")
	@ApiResponses(value = { 
	   @ApiResponse(responseCode = "200", description = "Successful API call.",
	    content = { @Content(mediaType = "application/json",
	      schema = @Schema(implementation = NotesApiResponse.class),
	      examples=	 @ExampleObject(value = """
	     {
	      		"status": "success",
	      		"code": 200,
	      		"message": "user token generated successfully",
	      		"data": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJKb3JnZTU4IiwiaWF0IjoxNzYxMTk2MzI4LCJleHAiOjE3NjExOTk5Mjh9.-gyaYBKPbMqJ4jJvamrzGKVjcV5ZoC2uun6rjyCXJyU"
	     }
	       """)) }),
	   @ApiResponse(responseCode = "500", description = "Failed API call", 
	    content = { @Content(mediaType = "application/json",
	  	      schema = @Schema(implementation = NotesApiResponse.class)) })
	   })
	@RequestMapping(value="/user/authentication", method=RequestMethod.POST)
	public NotesApiResponse<String> authenticateUser(@io.swagger.v3.oas.annotations.parameters.RequestBody(
		    description = "User login request", required = true,
		    content = @Content(mediaType = "application/json",
		      schema = @Schema(implementation = User.class),
		      examples =  @ExampleObject(value = """
		      		{
		      		   "username":"james_bond",
		      		   "password":"007"
		      		}
		       """)))@RequestBody User user) {
		
		UserDetails userDetail = builder()
				.username(user.getUsername())
				.password(user.getPassword())
				.build();
		
		// valid user exist
		   userDetail =	databaseUserDetailsService.loadUserByUsername(user.getUsername());
		   if(userDetail == null) {
			   NotesApiResponse<String>	notesApiResponse = new NotesApiResponse<>();
				notesApiResponse.setCode(500);
				notesApiResponse.setStatus("failed");
				notesApiResponse.setData("user account not found");
				notesApiResponse.setMessage("user token generated failed!");
				return notesApiResponse;
		   }
	   	
		// invalid credentials   
	   if(!passwordEncoder().matches(user.getPassword(), userDetail.getPassword())) {
		   NotesApiResponse<String>	notesApiResponse = new NotesApiResponse<>();
			notesApiResponse.setCode(500);
			notesApiResponse.setStatus("failed");
			notesApiResponse.setData("invalid user credentials");
			notesApiResponse.setMessage("user token generated failed!");
			return notesApiResponse;
	   }

		String token = notesJwtUtil.generateToken(userDetail);
	    NotesApiResponse<String>	notesApiResponse = new NotesApiResponse<>();
		notesApiResponse.setCode(200);
		notesApiResponse.setStatus("success");
		notesApiResponse.setData(token);
		notesApiResponse.setMessage("user token generated successfully");
		
		return notesApiResponse;
		
		
	}
	
	
	
	
	
}
