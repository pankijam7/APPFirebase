package com.devst.appfirebase.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.devst.appfirebase.R;
import com.devst.appfirebase.model.Videojuego;

import java.util.ArrayList;
import java.util.List;

// Adaptador que dibuja cada videojuego como una tarjeta moderna dentro del RecyclerView
public class VideojuegoAdapter extends RecyclerView.Adapter<VideojuegoAdapter.JuegoViewHolder> {

    public interface OnJuegoAccionListener {
        void onVerDetalle(Videojuego juego);
        void onEditar(Videojuego juego);
        void onEliminar(Videojuego juego);
    }

    private List<Videojuego> lista = new ArrayList<>();
    private final OnJuegoAccionListener listener;

    public VideojuegoAdapter(OnJuegoAccionListener listener) {
        this.listener = listener;
    }

    public void actualizarLista(List<Videojuego> nuevaLista) {
        this.lista = nuevaLista != null ? nuevaLista : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public JuegoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_videojuego, parent, false);
        return new JuegoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull JuegoViewHolder holder, int position) {
        Videojuego juego = lista.get(position);

        holder.tvTitulo.setText(juego.getTitulo());
        holder.tvDetalle.setText(juego.getPlataforma() + " • " + juego.getGenero() + " (" + juego.getEstado() + ")");
        holder.rbCalificacion.setRating(juego.getCalificacion());

        // Muestra etiqueta especial si está marcado como edición coleccionista
        if (juego.isColeccionista()) {
            holder.tvBadge.setVisibility(View.VISIBLE);
            holder.tvBadge.setText("★ EDICIÓN COLECCIONISTA");
            holder.ivIcono.setImageResource(R.drawable.ic_trophy);
        } else {
            holder.tvBadge.setVisibility(View.GONE);
            holder.ivIcono.setImageResource(R.drawable.ic_gamepad);
        }

        // Eventos de los botones de cada tarjeta
        holder.btnDetalle.setOnClickListener(v -> listener.onVerDetalle(juego));
        holder.btnEditar.setOnClickListener(v -> listener.onEditar(juego));
        holder.btnEliminar.setOnClickListener(v -> listener.onEliminar(juego));
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    static class JuegoViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcono;
        TextView tvTitulo, tvDetalle, tvBadge;
        RatingBar rbCalificacion;
        Button btnDetalle, btnEditar, btnEliminar;

        public JuegoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcono = itemView.findViewById(R.id.ivPlataformaIcon);
            tvTitulo = itemView.findViewById(R.id.tvItemTitulo);
            tvDetalle = itemView.findViewById(R.id.tvItemDetalle);
            tvBadge = itemView.findViewById(R.id.tvItemBadge);
            rbCalificacion = itemView.findViewById(R.id.rbItemCalificacion);
            btnDetalle = itemView.findViewById(R.id.btnItemDetalle);
            btnEditar = itemView.findViewById(R.id.btnItemEditar);
            btnEliminar = itemView.findViewById(R.id.btnItemEliminar);
        }
    }
}