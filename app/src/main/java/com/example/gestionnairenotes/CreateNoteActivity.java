package com.example.gestionnairenotes;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CreateNoteActivity extends AppCompatActivity {

    private EditText editTitre, editContenu;
    private Button btnCreer;
    private LinearLayout layoutFormulaire;
    private NoteRepository repository;
    private String couleur;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_note);

        repository = new NoteRepository(this);

        editTitre = findViewById(R.id.editTitre);
        editContenu = findViewById(R.id.editContenu);
        btnCreer = findViewById(R.id.btnCreer);
        layoutFormulaire = findViewById(R.id.layoutFormulaire);

        couleur = getIntent().getStringExtra("couleur");
        if (couleur == null) couleur = "#219653";

        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(Color.parseColor(couleur));
        drawable.setCornerRadius(24f);
        layoutFormulaire.setBackground(drawable);

        btnCreer.setOnClickListener(v -> sauvegarderNote());
    }

    private void sauvegarderNote() {
        String titre = editTitre.getText().toString().trim();
        String contenu = editContenu.getText().toString().trim();

        if (titre.isEmpty() || contenu.isEmpty()) {
            Snackbar.make(layoutFormulaire, "Titre et contenu obligatoires", Snackbar.LENGTH_SHORT)
                    .setBackgroundTint(Color.parseColor("#EB5757"))
                    .show();
            return;
        }

        String date = new SimpleDateFormat("dd MMMM yyyy", Locale.FRENCH).format(new Date());
        Note note = new Note(titre, contenu, couleur, date, false);
        repository.inserer(note);

        Snackbar.make(layoutFormulaire, "Note créée !", Snackbar.LENGTH_SHORT)
                .setBackgroundTint(Color.parseColor("#219653"))
                .show();

        finish();
    }
}