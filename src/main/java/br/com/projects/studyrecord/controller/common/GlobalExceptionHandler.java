package br.com.projects.studyrecord.controller.common;

import br.com.projects.studyrecord.exceptions.StudySessionAlreadyExistsException;
import br.com.projects.studyrecord.exceptions.StudySessionNotFoundException;
import br.com.projects.studyrecord.exceptions.UserAlreadyExistsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(StudySessionNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleStudySessionNotFound(StudySessionNotFoundException e){
        return buildProblem(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(StudySessionAlreadyExistsException.class)
    public ResponseEntity<ProblemDetail> handleStudySessionAlreadyExists(StudySessionAlreadyExistsException e){
        return buildProblem(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ProblemDetail> handleUserAlreadyExists(UserAlreadyExistsException e){
        return buildProblem(HttpStatus.CONFLICT, e.getMessage());
    }

    private ResponseEntity<ProblemDetail> buildProblem(HttpStatus status, String message){
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, message);
        return ResponseEntity.status(status).body(problem);
    }
}
