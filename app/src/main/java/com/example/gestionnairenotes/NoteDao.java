package com.example.gestionnairenotes;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Update;
import androidx.room.Delete;
import androidx.room.Query;

import java.util.List;

@Dao
public interface NoteDao {

    @Insert
    void inserer(Note note);

    @Update
    void modifier(Note note);

    @Delete
    void supprimer(Note note);

    @Query("SELECT * FROM notes ORDER BY id DESC")
    List<Note> getToutesLesNotes();

    @Query("SELECT * FROM notes ORDER BY titre ASC")
    List<Note> getToutesLesNotesParTitre();

    @Query("SELECT * FROM notes WHERE titre LIKE '%' || :recherche || '%' ORDER BY id DESC")
    List<Note> rechercherParTitre(String recherche);

    @Query("SELECT * FROM notes WHERE estFavori = 1 ORDER BY id DESC")
    List<Note> getFavoris();
}