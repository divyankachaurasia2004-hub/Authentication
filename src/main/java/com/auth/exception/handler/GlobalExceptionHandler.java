package com.auth.exception.handler;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.auth.exception.ResourceNotFoundException;
import com.auth.model.response.ErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

	
	/**
	 * Handles ResourceAlreadyExistException and returns a 406 Not Acceptable
	 * response.
	 *
	 * @param raee the ResourceAlreadyExistException
	 * @return ResponseEntity with error details
	 */
//	@ExceptionHandler(ResourceAlreadyExistException.class)
//	public ResponseEntity<ErrorResponse> resourceAlreadyExistException(ResourceAlreadyExistException raee) {
//		return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE)
//				.body((ErrorResponse.builder().statusCode(HttpStatus.NOT_ACCEPTABLE.value())
//						.status(HttpStatus.NOT_ACCEPTABLE).message(raee.getMessage()).date(LocalDateTime.now())
//						.build()));
//	}

	/**
	 * Handles ResourceNotFoundException and returns a 404 Not Found response.
	 *
	 * @param rnfe the ResourceNotFoundException
	 * @return ResponseEntity with error details
	 */
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ErrorResponse> resourceNotFoundException(ResourceNotFoundException rnfe) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body((ErrorResponse.builder().statusCode(HttpStatus.NOT_FOUND.value()).status(HttpStatus.NOT_FOUND)
						.message(rnfe.getMessage()).date(LocalDateTime.now()).build()));
	}
	
}
