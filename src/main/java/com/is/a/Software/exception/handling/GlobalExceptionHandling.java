package com.is.a.Software.exception.handling;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.is.a.Software.Application;
import com.is.a.Software.dto.DuplicateUserExceptionResponse;
import com.is.a.Software.exception.DuplicateUserException;

@RestControllerAdvice
public class GlobalExceptionHandling {

   

	
	@ExceptionHandler(DuplicateUserException.class)
	public ResponseEntity<DuplicateUserExceptionResponse> handleDuplicateUserException(DuplicateUserException users) {
  
		 DuplicateUserExceptionResponse response = DuplicateUserExceptionResponse
				.builder()
				.message(users.getMessage())
				.httpstatus(HttpStatus.CONFLICT)
				.build();
		
		 return new ResponseEntity<>(response,HttpStatus.CONFLICT);	
	}
	
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> MethodArgumentNotValidExceptionhandling(MethodArgumentNotValidException me){
		Map<String , String> map=new HashMap<>();
           List<ObjectError> allErrors = me.getBindingResult().getAllErrors();
           allErrors.forEach(errors -> {
        	   String field = ((FieldError)errors).getField();
        	   String defaultMessage = errors.getDefaultMessage();
        	   map.put(field, defaultMessage);
           });
		return new ResponseEntity<>(map,HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(RuntimeException.class)
	public ResponseEntity<Map<String, Object>> handleRuntimeException(RuntimeException ex) {
		Map<String, Object> body = new HashMap<>();
		body.put("message", ex.getMessage() == null ? "Request failed" : ex.getMessage());
		return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
	}
}

