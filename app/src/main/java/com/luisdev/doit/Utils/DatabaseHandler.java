package com.luisdev.doit.Utils;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.luisdev.doit.Model.ToDoModel;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class DatabaseHandler extends SQLiteOpenHelper {

    private static final int VERSION = 1;
    private static final String NAME = "toDoListDatabase";
    private static final String TODO_TABLE = "todo";
    private static final String ID = "id";
    private static final String TITLE = "title";
    private static final String DUEDATE = "dueDate";
    private static final String TASK = "task";
    private static final String STATUS = "status";
    private static final String PRIORITY = "priority";
    private static final String LATITUDE = "latitude"; // Nueva columna
    private static final String LONGITUDE = "longitude"; // Nueva columna
    private static final double DEFAULT_LOCATION = 1.797; // Valor por defecto
    private static final String IMAGE_PATH = "imagePath";
    private static final String SHOW_IMAGE = "showImage"; // true = imagen, false = ubicación



    private static final String CREATE_TODO_TABLE = "CREATE TABLE " + TODO_TABLE + "(" + ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + TASK + " TEXT, "
            + TITLE + " TEXT,"  + DUEDATE + " INTEGER , "+ PRIORITY + " INTEGER, "+ STATUS + " INTEGER, " + LATITUDE + " REAL, " + LONGITUDE + " REAL,  " + IMAGE_PATH + " TEXT, " + SHOW_IMAGE + " INTEGER)";



    private SQLiteDatabase db;

    public DatabaseHandler(Context context) {
        super(context, NAME, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TODO_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop older table if existed
        db.execSQL("DROP TABLE IF EXISTS " + TODO_TABLE);
        // Create tables again
        onCreate(db);
    }

    public void openDatabase() {
        db = this.getWritableDatabase();
    }

    public void insertTask(ToDoModel task){
        ContentValues cv = new ContentValues();
        cv.put(TITLE, task.getTitle());
        cv.put(TASK, task.getTask());
        if (task.getDueDate() != null) {
            cv.put(DUEDATE, task.getDueDate().getTime());  // Convertir Date a milisegundos Solo si la fecha no es null
        } else {
            cv.put(DUEDATE, 0); // O usar otro valor por defecto, como 0
        }
        cv.put(STATUS, 0);
        cv.put(PRIORITY, task.getPriority());
        cv.put(LATITUDE, task.getLatitude()); // Guardamos la latitud
        cv.put(LONGITUDE, task.getLongitude()); // Guardamos la longitud
        cv.put(IMAGE_PATH, task.getImagePath());
        cv.put(SHOW_IMAGE, task.isShowImage() ? 1 : 0); // guardar true/false como 1/0

        db.insert(TODO_TABLE, null, cv);
    }

    @SuppressLint("Range")
    public List<ToDoModel> getAllTasks(){
        List<ToDoModel> taskList = new ArrayList<>();
        Cursor cur = db.query(TODO_TABLE, null, null, null, null, null, null, null);
        if(cur != null){
            if(cur.moveToFirst()){
                do{
                    ToDoModel task = new ToDoModel();
                    task.setId(cur.getInt(cur.getColumnIndex(ID)));
                    task.setTask(cur.getString(cur.getColumnIndex(TASK)));
                    task.setTitle(cur.getString(cur.getColumnIndex(TITLE)));
                    long dueDateMillis = cur.getLong(cur.getColumnIndex(DUEDATE));  // Obtener milisegundos
                    if (dueDateMillis != -1) {
                        task.setDueDate(new Date(dueDateMillis));  // Convertir milisegundos a Date
                    } else {
                        task.setDueDate(null); // No hay fecha
                    }
                    task.setStatus(cur.getInt(cur.getColumnIndex(STATUS)));
                    task.setPriority(cur.getInt(cur.getColumnIndex(PRIORITY)));
                    task.setLatitude(cur.getDouble(cur.getColumnIndex(LATITUDE))); // Recuperamos latitud
                    task.setLongitude(cur.getDouble(cur.getColumnIndex(LONGITUDE))); // Recuperamos longitud
                    task.setImagePath(cur.getString(cur.getColumnIndex(IMAGE_PATH))); // Recuperamos la imagen
                    int showImageValue = cur.getInt(cur.getColumnIndex(SHOW_IMAGE));
                    task.setShowImage(showImageValue == 1); // convertir 1/0 a true/false

                    taskList.add(task);
                }
                while(cur.moveToNext());
            }
            cur.close();
        }
        return taskList;
    }


    public void updateStatus(int id, int status){
        ContentValues cv = new ContentValues();
        cv.put(STATUS, status);
        db.update(TODO_TABLE, cv, ID + "= ?", new String[] {String.valueOf(id)});
    }

    public void updateTask(int id, String task, String title, Date dueDate,int priority, double latitude, double longitude, String imagePath, boolean showImage) {
        ContentValues cv = new ContentValues();
        cv.put(TASK, task);
        cv.put(TITLE, title);
        if (dueDate != null) {
            cv.put(DUEDATE, dueDate.getTime());  // Convertir Date a milisegundos Solo si la fecha no es null
        } else {
            cv.put(DUEDATE, 0); // O usar otro valor por defecto, como 0
        }

        cv.put(PRIORITY, priority);
        cv.put(LATITUDE, latitude); // Guardamos la nueva latitud
        cv.put(LONGITUDE, longitude); // Guardamos la nueva longitud
        cv.put(IMAGE_PATH, imagePath);
        cv.put(SHOW_IMAGE, showImage ? 1 : 0);

        db.update(TODO_TABLE, cv, ID + "= ?", new String[] {String.valueOf(id)});
    }


    public void deleteTask(int id){
        db.delete(TODO_TABLE, ID + "= ?", new String[] {String.valueOf(id)});
    }
    public void closeDatabase() {
        if (db != null && db.isOpen()) {
            db.close();
        }
    }
}
