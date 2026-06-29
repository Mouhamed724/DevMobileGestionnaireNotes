package com.example.gestionnairenotes;

import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerNotes;
    private TextView txtAucuneNote;
    private TextView txtCompteur;
    private EditText editRecherche;
    private Button btnFavoris;
    private Button btnTri;
    private Button btnModeSombre;
    private FloatingActionButton fabAjouter;
    private ConstraintLayout layoutPrincipal;

    private NoteAdapter adapter;
    private NoteRepository repository;

    private boolean filtreActivé = false;
    private boolean paletteVisible = false;
    private boolean triParTitre = false;
    private boolean modeSombre = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        repository = new NoteRepository(this);

        layoutPrincipal = findViewById(R.id.layoutPrincipal);
        recyclerNotes = findViewById(R.id.recyclerNotes);
        txtAucuneNote = findViewById(R.id.txtAucuneNote);
        txtCompteur = findViewById(R.id.txtCompteur);
        editRecherche = findViewById(R.id.editRecherche);
        btnFavoris = findViewById(R.id.btnFavoris);
        btnTri = findViewById(R.id.btnTri);
        btnModeSombre = findViewById(R.id.btnModeSombre);
        fabAjouter = findViewById(R.id.fabAjouter);

        recyclerNotes.setLayoutManager(new LinearLayoutManager(this));

        chargerNotes();

        editRecherche.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                rechercherNotes(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        btnFavoris.setOnClickListener(v -> {
            filtreActivé = !filtreActivé;
            if (filtreActivé) {
                btnFavoris.setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(Color.parseColor("#219653")));
                afficherFavoris();
            } else {
                btnFavoris.setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(Color.parseColor("#000000")));
                chargerNotes();
            }
        });

        btnTri.setOnClickListener(v -> {
            triParTitre = !triParTitre;
            if (triParTitre) {
                btnTri.setText("A→Z");
                btnTri.setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(Color.parseColor("#2F80ED")));
                List<Note> notes = repository.getToutesLesNotesParTitre();
                afficherNotes(notes);
            } else {
                btnTri.setText("Trier");
                btnTri.setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(Color.parseColor("#828282")));
                chargerNotes();
            }
        });

        btnModeSombre.setOnClickListener(v -> {
            modeSombre = !modeSombre;
            appliquerModeSombre();
        });

        fabAjouter.setOnClickListener(v -> {
            if (paletteVisible) {
                cacherPalette();
            } else {
                afficherPalette();
            }
        });

        configurerPalette();
    }

    private void appliquerModeSombre() {
        if (modeSombre) {
            btnModeSombre.setText("☀️");
            layoutPrincipal.setBackgroundColor(Color.parseColor("#121212"));
            txtAucuneNote.setTextColor(Color.parseColor("#FFFFFF"));
            txtCompteur.setTextColor(Color.parseColor("#AAAAAA"));
            editRecherche.setTextColor(Color.parseColor("#FFFFFF"));
            editRecherche.setHintTextColor(Color.parseColor("#AAAAAA"));
            editRecherche.setBackgroundResource(R.drawable.bg_recherche_sombre);
        } else {
            btnModeSombre.setText("🌙");
            layoutPrincipal.setBackgroundColor(Color.parseColor("#FFFFFF"));
            txtAucuneNote.setTextColor(Color.parseColor("#828282"));
            txtCompteur.setTextColor(Color.parseColor("#828282"));
            editRecherche.setTextColor(Color.parseColor("#000000"));
            editRecherche.setHintTextColor(Color.parseColor("#828282"));
            editRecherche.setBackgroundResource(R.drawable.bg_recherche);
        }
    }

    private void chargerNotes() {
        List<Note> notes = repository.getToutesLesNotes();
        afficherNotes(notes);
    }

    private void rechercherNotes(String texte) {
        List<Note> notes = repository.rechercherParTitre(texte);
        afficherNotes(notes);
    }

    private void afficherFavoris() {
        List<Note> notes = repository.getFavoris();
        afficherNotes(notes);
    }

    private void afficherNotes(List<Note> notes) {
        txtCompteur.setText(notes.size() + " note(s)");

        if (notes.isEmpty()) {
            txtAucuneNote.setVisibility(View.VISIBLE);
            recyclerNotes.setVisibility(View.GONE);
        } else {
            txtAucuneNote.setVisibility(View.GONE);
            recyclerNotes.setVisibility(View.VISIBLE);
        }

        adapter = new NoteAdapter(notes, this, repository, () -> chargerNotes());
        recyclerNotes.setAdapter(adapter);

        // Swipe avec fond rouge + Snackbar annulation
        ItemTouchHelper.SimpleCallback swipeCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {

            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            // Fond rouge pendant le swipe
            @Override
            public void onChildDraw(@NonNull Canvas c,
                                    @NonNull RecyclerView recyclerView,
                                    @NonNull RecyclerView.ViewHolder viewHolder,
                                    float dX, float dY,
                                    int actionState, boolean isCurrentlyActive) {

                View itemView = viewHolder.itemView;
                Paint paint = new Paint();
                paint.setColor(Color.parseColor("#EB5757"));
                c.drawRect(
                        itemView.getRight() + dX,
                        itemView.getTop(),
                        itemView.getRight(),
                        itemView.getBottom(),
                        paint
                );

                // Icône poubelle
                Paint textPaint = new Paint();
                textPaint.setColor(Color.WHITE);
                textPaint.setTextSize(50f);
                c.drawText("🗑", itemView.getRight() - 100,
                        itemView.getTop() + (itemView.getHeight() / 2f) + 15f, textPaint);

                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Note noteSuppr = adapter.getNoteAt(position);

                adapter.supprimerNote(position);

                // Snackbar avec option Annuler
                Snackbar.make(recyclerNotes, "Note supprimée", Snackbar.LENGTH_LONG)
                        .setAction("Annuler", v -> {
                            repository.inserer(noteSuppr);
                            chargerNotes();
                        })
                        .setActionTextColor(Color.parseColor("#219653"))
                        .show();
            }
        };

        new ItemTouchHelper(swipeCallback).attachToRecyclerView(recyclerNotes);
    }

    private void afficherPalette() {
        paletteVisible = true;
        LinearLayout layout = findViewById(R.id.layoutPalette);
        layout.setVisibility(View.VISIBLE);
    }

    private void cacherPalette() {
        paletteVisible = false;
        LinearLayout layout = findViewById(R.id.layoutPalette);
        layout.setVisibility(View.GONE);
    }

    private void configurerPalette() {
        findViewById(R.id.btnCouleurVert).setOnClickListener(v -> ouvrirCreation("#219653"));
        findViewById(R.id.btnCouleurRouge).setOnClickListener(v -> ouvrirCreation("#EB5757"));
        findViewById(R.id.btnCouleurBleu).setOnClickListener(v -> ouvrirCreation("#2F80ED"));
        findViewById(R.id.btnCouleurJaune).setOnClickListener(v -> ouvrirCreation("#F2C94C"));
        findViewById(R.id.btnCouleurOrange).setOnClickListener(v -> ouvrirCreation("#F2994A"));
        findViewById(R.id.btnCouleurGris).setOnClickListener(v -> ouvrirCreation("#828282"));
    }

    public void ouvrirCreation(String couleur) {
        cacherPalette();
        Intent intent = new Intent(this, CreateNoteActivity.class);
        intent.putExtra("couleur", couleur);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerNotes();
    }
}