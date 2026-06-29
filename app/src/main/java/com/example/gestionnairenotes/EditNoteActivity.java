package com.example.gestionnairenotes;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;

public class EditNoteActivity extends AppCompatActivity {

    private EditText editTitre, editContenu;
    private Button btnModifier, btnPartager;
    private LinearLayout layoutFormulaire;
    private NoteRepository repository;
    private Note note;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_note);

        repository = new NoteRepository(this);

        editTitre = findViewById(R.id.editTitre);
        editContenu = findViewById(R.id.editContenu);
        btnModifier = findViewById(R.id.btnModifier);
        btnPartager = findViewById(R.id.btnPartager);
        layoutFormulaire = findViewById(R.id.layoutFormulaire);

        int id = getIntent().getIntExtra("id", -1);
        String titre = getIntent().getStringExtra("titre");
        String contenu = getIntent().getStringExtra("contenu");
        String couleur = getIntent().getStringExtra("couleur");
        String date = getIntent().getStringExtra("date");
        boolean estFavori = getIntent().getBooleanExtra("estFavori", false);

        editTitre.setText(titre);
        editContenu.setText(contenu);

        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(Color.parseColor(couleur));
        drawable.setCornerRadius(24f);
        layoutFormulaire.setBackground(drawable);

        note = new Note(titre, contenu, couleur, date, estFavori);
        note.setId(id);

        btnModifier.setOnClickListener(v -> sauvegarderModification());
        btnPartager.setOnClickListener(v -> partagerNote());
    }

    private void sauvegarderModification() {
        String titre = editTitre.getText().toString().trim();
        String contenu = editContenu.getText().toString().trim();

        if (titre.isEmpty() || contenu.isEmpty()) {
            Snackbar.make(layoutFormulaire, "Titre et contenu obligatoires", Snackbar.LENGTH_SHORT)
                    .setBackgroundTint(Color.parseColor("#EB5757"))
                    .show();
            return;
        }

        note.setTitre(titre);
        note.setContenu(contenu);
        repository.modifier(note);

        Snackbar.make(layoutFormulaire, "Note modifiée !", Snackbar.LENGTH_SHORT)
                .setBackgroundTint(Color.parseColor("#219653"))
                .show();

        finish();
    }

    private void partagerNote() {
        String titre = editTitre.getText().toString().trim();
        String contenu = editContenu.getText().toString().trim();

        if (titre.isEmpty() || contenu.isEmpty()) {
            Snackbar.make(layoutFormulaire, "La note est vide", Snackbar.LENGTH_SHORT)
                    .setBackgroundTint(Color.parseColor("#EB5757"))
                    .show();
            return;
        }

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, titre);
        intent.putExtra(Intent.EXTRA_TEXT, titre + "\n\n" + contenu);
        startActivity(Intent.createChooser(intent, "Partager via"));
    }
}

