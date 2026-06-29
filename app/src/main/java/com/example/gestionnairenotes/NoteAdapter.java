package com.example.gestionnairenotes;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    private List<Note> notes;
    private Context context;
    private NoteRepository repository;
    private Runnable onRefresh;

    public NoteAdapter(List<Note> notes, Context context, NoteRepository repository, Runnable onRefresh) {
        this.notes = notes;
        this.context = context;
        this.repository = repository;
        this.onRefresh = onRefresh;
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note note = notes.get(position);

        holder.txtTitre.setText(note.getTitre());
        holder.txtDate.setText(note.getDateCreation());
        holder.layoutNote.setBackgroundColor(Color.parseColor(note.getCouleur()));

        // Animation d'apparition
        holder.itemView.setAnimation(
                AnimationUtils.loadAnimation(context, android.R.anim.fade_in)
        );

        if (note.isEstFavori()) {
            holder.imgFavori.setVisibility(View.VISIBLE);
        } else {
            holder.imgFavori.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            private static final long DOUBLE_CLICK_DELAY = 300;
            private long lastClick = 0;

            @Override
            public void onClick(View v) {
                long now = System.currentTimeMillis();
                if (now - lastClick < DOUBLE_CLICK_DELAY) {
                    // Double clic → toggle favori avec animation
                    note.setEstFavori(!note.isEstFavori());
                    repository.modifier(note);
                    holder.imgFavori.setAnimation(
                            AnimationUtils.loadAnimation(context, android.R.anim.fade_in)
                    );
                    onRefresh.run();
                } else {
                    v.postDelayed(() -> {
                        long after = System.currentTimeMillis();
                        if (after - now >= DOUBLE_CLICK_DELAY) {
                            // Clic simple → ouvrir modification avec animation
                            Intent intent = new Intent(context, EditNoteActivity.class);
                            intent.putExtra("id", note.getId());
                            intent.putExtra("titre", note.getTitre());
                            intent.putExtra("contenu", note.getContenu());
                            intent.putExtra("couleur", note.getCouleur());
                            intent.putExtra("date", note.getDateCreation());
                            intent.putExtra("estFavori", note.isEstFavori());
                            context.startActivity(intent);
                        }
                    }, DOUBLE_CLICK_DELAY);
                }
                lastClick = now;
            }
        });
    }

    public void supprimerNote(int position) {
        Note note = notes.get(position);
        repository.supprimer(note);
        notes.remove(position);
        notifyItemRemoved(position);
        onRefresh.run();
    }

    public Note getNoteAt(int position) {
        return notes.get(position);
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    public static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitre, txtDate;
        ImageView imgFavori;
        RelativeLayout layoutNote;

        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitre = itemView.findViewById(R.id.txtTitre);
            txtDate = itemView.findViewById(R.id.txtDate);
            imgFavori = itemView.findViewById(R.id.imgFavori);
            layoutNote = itemView.findViewById(R.id.layoutNote);
        }
    }
}