package com.devst.appfirebase.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.devst.appfirebase.R;
import com.devst.appfirebase.model.JuegoDeseado;

import java.util.ArrayList;
import java.util.List;

// Adaptador que muestra los juegos guardados en SQLite (modo sin conexión)
public class WishlistAdapter extends RecyclerView.Adapter<WishlistAdapter.WishViewHolder> {

    public interface OnWishListener {
        void onEditar(JuegoDeseado item);
        void onEliminar(JuegoDeseado item);
    }

    private List<JuegoDeseado> lista = new ArrayList<>();
    private final OnWishListener listener;

    public WishlistAdapter(OnWishListener listener) {
        this.listener = listener;
    }

    public void actualizar(List<JuegoDeseado> nueva) {
        this.lista = nueva != null ? nueva : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public WishViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_wishlist, parent, false);
        return new WishViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull WishViewHolder holder, int position) {
        JuegoDeseado item = lista.get(position);
        holder.tvTitulo.setText(item.getTitulo());
        holder.tvInfo.setText(item.getPlataforma() + " • Presupuesto: $" + item.getPrecioEstimado());
        holder.btnEditar.setOnClickListener(v -> listener.onEditar(item));
        holder.btnEliminar.setOnClickListener(v -> listener.onEliminar(item));
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    static class WishViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvInfo;
        Button btnEditar, btnEliminar;

        public WishViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitulo = itemView.findViewById(R.id.tvWishItemTitulo);
            tvInfo = itemView.findViewById(R.id.tvWishItemInfo);
            btnEditar = itemView.findViewById(R.id.btnWishItemEditar);
            btnEliminar = itemView.findViewById(R.id.btnWishItemEliminar);
        }
    }
}