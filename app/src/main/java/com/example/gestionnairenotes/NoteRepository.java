package com.example.gestionnairenotes;

import android.content.Context;

import java.util.List;

public class NoteRepository {

    private NoteDao noteDao;

    public NoteRepository(Context context) {
        NoteDatabase db = NoteDatabase.getInstance(context);
        noteDao = db.noteDao();
    }

    public void inserer(Note note) {
        noteDao.inserer(note);
    }

    public void modifier(Note note) {
        noteDao.modifier(note);
    }

    public void supprimer(Note note) {
        noteDao.supprimer(note);
    }

    public List<Note> getToutesLesNotes() {
        return noteDao.getToutesLesNotes();
    }

    public List<Note> getToutesLesNotesParTitre() {
        return noteDao.getToutesLesNotesParTitre();
    }

    public List<Note> rechercherParTitre(String recherche) {
        return noteDao.rechercherParTitre(recherche);
    }

    public List<Note> getFavoris() {
        return noteDao.getFavoris();
    }
}