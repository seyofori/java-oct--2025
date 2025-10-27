package com.dexwin.notes.exception;

import java.util.HashMap;
import java.util.Map;

import org.hibernate.NonUniqueResultException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.dexwin.notes.response.NotesApiResponse;

@RestControllerAdvice
public class NotesExceptionHandler {
	
	
	   @ExceptionHandler(MethodArgumentNotValidException.class)
	    public ResponseEntity<NotesApiResponse<Map<String,String>>> handleValidationExceptions(
	            MethodArgumentNotValidException ex) {
	        Map<String, String> errors = new HashMap<>();
	        
	        ex.getBindingResult().getFieldErrors().forEach(error -> 
	            errors.put(error.getField(), error.getDefaultMessage()));
	        
	        NotesApiResponse<Map<String,String>> notesApiExceptionResponse = new NotesApiResponse<>();
	        notesApiExceptionResponse.setCode(HttpStatus.BAD_REQUEST.value());
	        notesApiExceptionResponse.setData(errors);
	        notesApiExceptionResponse.setStatus("failed");
	        notesApiExceptionResponse.setMessage("validation error, please fulfil constraints");

	        
	        return new ResponseEntity<>(notesApiExceptionResponse, HttpStatus.BAD_REQUEST);
	    }
	   
	   

	   @ExceptionHandler(HttpMessageNotReadableException.class)
	    public ResponseEntity<NotesApiResponse<?>> handleJsonError(
	    		HttpMessageNotReadableException ex) {
	        
	        NotesApiResponse<?> notesApiExceptionResponse = new NotesApiResponse<>();
	        notesApiExceptionResponse.setCode(HttpStatus.BAD_REQUEST.value());
	        notesApiExceptionResponse.setStatus("failed");
	        notesApiExceptionResponse.setMessage("json error, please check request");

	        
	        return new ResponseEntity<>(notesApiExceptionResponse, HttpStatus.BAD_REQUEST);
	    }
	   
	   
	   @ExceptionHandler(NullPointerException.class)
	    public ResponseEntity<NotesApiResponse<String>> handleInternalServerError(
	    		NullPointerException ex) {
	        	       
	        NotesApiResponse<String> notesApiExceptionResponse = new NotesApiResponse<>();
	        notesApiExceptionResponse.setCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
	        notesApiExceptionResponse.setData(ex.getMessage());
	        notesApiExceptionResponse.setStatus("failed");
	        notesApiExceptionResponse.setMessage(ex.getMessage());
	        return new ResponseEntity<>(notesApiExceptionResponse, HttpStatus.INTERNAL_SERVER_ERROR);
	    }
	   


}
