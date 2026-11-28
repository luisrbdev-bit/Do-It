package com.luisdev.doit.Adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import com.luisdev.doit.AddNewTask;
import net.penguincoders.doit.BuildConfig;
import com.luisdev.doit.MainActivity;
import com.luisdev.doit.Model.ToDoModel;
import com.luisdev.doit.R;
import com.luisdev.doit.Utils.DatabaseHandler;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class ToDoAdapter extends RecyclerView.Adapter<ToDoAdapter.ViewHolder> {

    private List<ToDoModel> todoList;
    private DatabaseHandler db;
    private MainActivity activity;



    public ToDoAdapter(DatabaseHandler db, MainActivity activity) {
        this.db = db;
        this.activity = activity;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.new_task_layout, parent, false);
        return new ViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder holder, int position) {
        db.openDatabase();

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

        final ToDoModel item = todoList.get(position);
        holder.task.setText(item.getTask());
        // Verificar si la fecha es válida
        if (item.getDueDate() != null && item.getDueDate().getTime() != 0) {
            holder.dueDate.setText(sdf.format(item.getDueDate()));
        } else {
            holder.dueDate.setText("N/A"); // Mostrar "N/A" cuando la fecha no esté disponible
        }
        holder.tittle.setText(item.getTitle());
        holder.task.setChecked(toBoolean(item.getStatus()));



        //nuevo, mapas
        // Coordenadas por defecto si no están definidas
        //double latitude = (item.getLatitude() != 0) ? item.getLatitude() : 1.797;
        //double longitude = (item.getLongitude() != 0) ? item.getLongitude() : 1.797;

        boolean showImage = item.isShowImage();

        if (showImage) {
            // Mostrar imagen, ocultar mapa
            holder.taskImage.setVisibility(View.VISIBLE);
            holder.mapThumbnail.setVisibility(View.GONE);

            String imagePath = item.getImagePath();
            if (imagePath != null && !imagePath.trim().isEmpty()) {
                if (imagePath.startsWith("content://")) {
                    Glide.with(holder.itemView.getContext())
                            .load(Uri.parse(imagePath))
                            .skipMemoryCache(true)
                            .diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.NONE)
                            .into(holder.taskImage);
                } else {
                    Glide.with(holder.itemView.getContext())
                            .load(new java.io.File(imagePath)) // Aquí usamos File si es una imagen guardada localmente
                            .skipMemoryCache(true)
                            .diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.NONE)
                            .into(holder.taskImage);
                }
            } else {
                holder.taskImage.setImageDrawable(null);
            }

        } else {
            // Mostrar mapa, ocultar imagen
            holder.taskImage.setVisibility(View.GONE);

            double latitude = item.getLatitude();
            double longitude = item.getLongitude();

            // Verificar si la ubicación es el valor predeterminado (no válida)
            if (latitude == 1.797 && longitude == 1.797) {
                // Ocultar el mapa si no hay una ubicación válida
                holder.mapThumbnail.setVisibility(View.GONE);
                Log.d("MAP_DEBUG", "Ubicación no válida. No se muestra el mapa.");
            } else {
                // Mostrar el mapa
                holder.mapThumbnail.setVisibility(View.VISIBLE);
                Log.d("MAP_DEBUG", "Latitud: " + latitude + ", Longitud: " + longitude);

                String mapUrl = "https://maps.googleapis.com/maps/api/staticmap?center=" + latitude + "," + longitude +
                        "&zoom=15&size=400x300&markers=color:red|" + latitude + "," + longitude +
                        "&key=" + BuildConfig.MAPS_API_KEY;
                Log.d("MAP_DEBUG", "Mapa URL: " + mapUrl);

                Glide.with(holder.mapThumbnail.getContext())
                        .load(mapUrl)
                        .placeholder(R.drawable.map_placeholder)
                        .into(holder.mapThumbnail);

                holder.mapThumbnail.setOnClickListener(v -> {
                    Uri gmmIntentUri = Uri.parse("geo:" + latitude + "," + longitude + "?q=" + latitude + "," + longitude);
                    Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                    mapIntent.setPackage("com.google.android.apps.maps");
                    if (mapIntent.resolveActivity(v.getContext().getPackageManager()) != null) {
                        v.getContext().startActivity(mapIntent);
                    }
                });
            }
        }

        /*holder.task.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    db.updateStatus(item.getId(), 1);
                } else {
                    db.updateStatus(item.getId(), 0);
                }
                //activity.handleDialogClose(null); Refrescar la lista en MainActivity
            }
        });*/

        holder.task.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                // Actualizar el estado en la base de datos
                if (isChecked) {
                    db.updateStatus(item.getId(), 1);
                    item.setStatus(1);  // Actualizar el objeto en la lista
                } else {
                    db.updateStatus(item.getId(), 0);
                    item.setStatus(0);  // Actualizar el objeto en la lista
                }

                // Utilizar post() para evitar conflictos con el layout
                buttonView.post(new Runnable() {
                    @Override
                    public void run() {
                        // Notificar al adaptador para actualizar la vista
                        notifyItemChanged(holder.getAdapterPosition());
                    }
                });
            }
        });

        int priorityColor;
        switch (item.getPriority()) {
            case 1: // High priority
                priorityColor = ContextCompat.getColor(holder.cardView.getContext(), R.color.red);
                break;
            case 2: // Medium priority
                priorityColor = ContextCompat.getColor(holder.cardView.getContext(), R.color.yellow);
                break;
            case 3: // Low priority
                priorityColor = ContextCompat.getColor(holder.cardView.getContext(), R.color.green);
                break;
            default:
                // Default color
                priorityColor = ContextCompat.getColor(holder.cardView.getContext(), R.color.design_default_color_background);
                break;
        }
        holder.cardView.setCardBackgroundColor(priorityColor);

    }

    private boolean toBoolean(int n) {
        return n != 0;
    }

    @Override
    public int getItemCount() {
        return todoList.size();
    }

    public Context getContext() {
        return activity;
    }

    public void setTasks(List<ToDoModel> todoList) {
        this.todoList = todoList;
        notifyDataSetChanged();
    }

    public void deleteItem(int position) {
        ToDoModel item = todoList.get(position);
        db.deleteTask(item.getId());
        todoList.remove(position);
        notifyItemRemoved(position);
    }

    public void editItem(int position) {
        ToDoModel item = todoList.get(position);
        Bundle bundle = new Bundle();
        bundle.putInt("id", item.getId());
        bundle.putString("task", item.getTask());
        bundle.putString("title", item.getTitle());

        // Convertir fecha a String
        if (item.getDueDate() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            bundle.putString("dueDate", sdf.format(item.getDueDate()));
        }

        bundle.putInt("priority", item.getPriority());
        bundle.putDouble("latitude", item.getLatitude());
        bundle.putDouble("longitude", item.getLongitude());
        bundle.putString("imagePath", item.getImagePath());

        AddNewTask fragment = new AddNewTask();
        fragment.setArguments(bundle);
        fragment.show(activity.getSupportFragmentManager(), AddNewTask.TAG);
    }


    public static class ViewHolder extends RecyclerView.ViewHolder {

        CardView cardView;
        CheckBox task;
        TextView tittle;
        TextView dueDate;
        //nuevo
        ImageView mapThumbnail;
        ImageView taskImage;  // Agregamos el ImageView






        ViewHolder(View view) {
            super(view);
            task = view.findViewById(R.id.todoCheckBox);
            tittle = view.findViewById(R.id.taskTitle);
            dueDate =view.findViewById(R.id.DueDate);
            cardView = itemView.findViewById(R.id.task_card);
            //nuevo
            mapThumbnail = view.findViewById(R.id.mapThumbnail);
            taskImage = view.findViewById(R.id.taskImage);
        }

    }
}
