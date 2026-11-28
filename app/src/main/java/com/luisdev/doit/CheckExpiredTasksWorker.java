package com.luisdev.doit;

import static androidx.core.content.ContextCompat.getSystemService;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.luisdev.doit.Model.ToDoModel;
import com.luisdev.doit.Utils.DatabaseHandler;

import java.util.Date;
import java.util.List;

public class CheckExpiredTasksWorker extends Worker {

    private DatabaseHandler db;

    public CheckExpiredTasksWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
        db = new DatabaseHandler(context);
    }

    @NonNull
    @Override
    public Result doWork() {
        db.openDatabase();
        List<ToDoModel> allTasks = db.getAllTasks(); // Obtener todas las tareas
        Date currentDate = new Date();  // Fecha actual
        createNotificationChannel();  // Crear el canal solo una vez

        for (ToDoModel task : allTasks) {
            if (task.getDueDate() != null && task.getDueDate().before(currentDate)) {
                // Si la tarea ha vencido, verificar si no está realizada
                if (task.getStatus() == 0) {  // Si el estado no es 1 (realizado)
                    // Actualizar el estado de la tarea a 2 (vencida)
                    db.updateStatus(task.getId(), 2);

                    // Crear notificación para la tarea vencida
                    NotificationManager notificationManager = (NotificationManager) getApplicationContext().getSystemService(NotificationManager.class);
                    Notification notification = new NotificationCompat.Builder(getApplicationContext(), CHANNEL_ID)
                            .setContentTitle("Tarea vencida")
                            .setContentText("La tarea '" + task.getTitle() + "' ha vencido.")
                            .setSmallIcon(R.drawable.ic_notification)
                            .build();

                    // Usar el ID de la tarea para notificación única
                    notificationManager.notify(task.getId(), notification);  // Notificación con ID único por tarea
                }
            }
        }
        db.closeDatabase();  // Asegurar de cerrar la base de datos
        return Result.success();  // Indicar que el trabajo se completó correctamente
    }

    private static final String CHANNEL_ID = "task_expiration_channel";  // ID único para el canal

    // Crear canal de notificación
    private void createNotificationChannel() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            CharSequence name = "Tareas vencidas";
            String description = "Notificaciones para tareas vencidas";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            NotificationManager notificationManager = (NotificationManager) getApplicationContext().getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);  // Crear solo una vez
        }
    }
}
