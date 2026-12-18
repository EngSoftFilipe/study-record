package br.com.projects.studyrecord.exceptions;

public class StudySessionAlreadyExistsException extends RuntimeException {
    public StudySessionAlreadyExistsException(String message) {
        super(message);
    }
}
