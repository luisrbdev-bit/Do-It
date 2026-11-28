package com.luisdev.doit;

import android.graphics.drawable.ColorDrawable;
import androidx.annotation.NonNull;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import android.content.DialogInterface;
import android.view.Gravity;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.view.View;
import android.content.Intent;
import android.view.Menu;
import android.view.MenuItem;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.luisdev.doit.Adapters.ToDoAdapter;
import com.luisdev.doit.Model.ToDoModel;
import com.luisdev.doit.Utils.DatabaseHandler;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import androidx.appcompat.widget.Toolbar;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.WorkRequest;

public class MainActivity extends AppCompatActivity implements DialogCloseListener{

    private DatabaseHandler db;
    private RecyclerView tasksRecyclerView;
    private ToDoAdapter tasksAdapter;
    private FloatingActionButton fab;
    private List<ToDoModel> taskList;
    Toolbar toolbar;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        //Objects.requireNonNull(getSupportActionBar()).hide();

        db = new DatabaseHandler(this);
        db.openDatabase();

        toolbar = findViewById(R.id.my_toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setBackgroundDrawable(new ColorDrawable(getResources().getColor(R.color.colorPrimaryDark)));


        tasksRecyclerView = findViewById(R.id.tasksRecyclerView);
        tasksRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        tasksAdapter = new ToDoAdapter(db,MainActivity.this);
        tasksRecyclerView.setAdapter(tasksAdapter);

        ItemTouchHelper itemTouchHelper = new
                ItemTouchHelper(new RecyclerItemTouchHelper(tasksAdapter));
        itemTouchHelper.attachToRecyclerView(tasksRecyclerView);

        fab = findViewById(R.id.fab);

        taskList = db.getAllTasks();
        Collections.reverse(taskList);

        tasksAdapter.setTasks(taskList);

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AddNewTask.newInstance().show(getSupportFragmentManager(), AddNewTask.TAG);
            }
        });

        // Programar el Worker para tareas vencidas
        scheduleTaskExpirationCheck();

    }


    @Override
    public void handleDialogClose(DialogInterface dialog){
        taskList = db.getAllTasks();
        Collections.reverse(taskList);
        tasksAdapter.setTasks(taskList);
        tasksAdapter.notifyDataSetChanged();
    }

    public boolean mostrarMensaje(String msj) {
        Toast toast = Toast.makeText(this, msj, Toast.LENGTH_LONG);
        toast.setGravity(Gravity.BOTTOM | Gravity.CENTER, 0, 0);
        toast.show();
        return true;
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()) {
            case R.id.show_accomplished:
                // Acción para mostrar tareas completadas
                int countCompleted = countCompletedTasks();
                int countExpired = countExpiredTasks();
                showAlertWithCount(countCompleted, countExpired);
                return true;
            case R.id.credits:
                mostrarCreditos();
                mostrarMensaje("Credits selected");
                return true;
            case R.id.sort:
                // Acción para ordenar tareas
                mostrarDialogoOrdenamiento();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }
    private int countCompletedTasks() {
        int count = 0;
        for (ToDoModel task : taskList) {
            if (task.getStatus() == 1) {
                count++;
            }
        }
        return count;
    }
    private int countExpiredTasks() {
        int count = 0;
        for (ToDoModel task : taskList) {
            if (task.getStatus() == 2) {
                count++;
            }
        }
        return count;
    }
    private void showAlertWithCount(int countCompleted, int countExpired) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Información");
        builder.setMessage("Número de tareas completadas: " + countCompleted +
                            "\nNúmero de tareas vencidas: " + countExpired);
        builder.setPositiveButton("Aceptar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.show();
    }
    private void mostrarCreditos() {
        Intent intent = new Intent(MainActivity.this, CreditsActivity.class);
        startActivity(intent);
    }
    private void mostrarDialogoOrdenamiento() {
        final String[] opciones = {"Estado", "Fecha de vencimiento", "Prioridad"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Ordenar tareas por:");
        builder.setItems(opciones, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                switch (which) {
                    case 0: // Estado
                        Collections.sort(taskList, (t1, t2) -> Integer.compare(t1.getStatus(), t2.getStatus()));
                        break;
                    case 1: // Fecha de vencimiento
                        Collections.sort(taskList, (t1, t2) -> {
                            if (t1.getDueDate() == null) return 1;
                            if (t2.getDueDate() == null) return -1;
                            return t1.getDueDate().compareTo(t2.getDueDate());
                        });
                        break;
                    case 2: // Prioridad
                        Collections.sort(taskList, (t1, t2) -> Integer.compare(t1.getPriority(), t2.getPriority())); // De mayor a menor

                        break;
                }

                tasksAdapter.setTasks(taskList);
                tasksAdapter.notifyDataSetChanged();
            }
        });

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void scheduleTaskExpirationCheck() {
        WorkRequest checkExpiredTasksRequest = new PeriodicWorkRequest.Builder(CheckExpiredTasksWorker.class, 15, TimeUnit.MINUTES)
                .build();

        WorkManager.getInstance(this).enqueue(checkExpiredTasksRequest);
    }

}