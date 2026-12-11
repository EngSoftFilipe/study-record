package br.com.projects.studyrecord.exceptions;

public class StudySessionNotFoundException extends RuntimeException{
    public StudySessionNotFoundException(String message){
        super(message);
    }
}
