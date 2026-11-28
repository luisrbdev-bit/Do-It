package com.luisdev.doit;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.ParseException;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import com.luisdev.doit.Model.ToDoModel;
import com.luisdev.doit.Utils.DatabaseHandler;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;


public class AddNewTask extends BottomSheetDialogFragment {

    public static final String TAG = "ActionBottomDialog";
    private EditText newTaskText;
    private EditText newTitle;
    private EditText newDueDate;
    private Button newTaskSaveButton;
    private Button selectLocationButton;
    private Button cancelTaskButton;
    private DatabaseHandler db;
    private RadioGroup priorityGroup;
    private int selectedPriority;
    private TextView selectedLocationText;
    private SwitchCompat switchOption;
    private static final int REQUEST_LOCATION = 1; // Código de solicitud para la actividad de selección de ubicación.
    private double latitude = 1.797;
    private double longitude = 1.797;
    private static final int REQUEST_CAMERA = 2;
    private static final int REQUEST_GALLERY = 3;

    private Button selectImageButton;
    private Button deleteSelectionButton;
    private ImageView previewImageView;
    private String imagePath = " ";






    public static AddNewTask newInstance(){
        return new AddNewTask();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(STYLE_NORMAL, R.style.DialogStyle);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.new_task_form, container, false);
        getDialog().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Verificar permisos al iniciar el fragmento
        checkPermissions();

        // Formato de fecha y hora
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());



        // Inicialización de vistas
        newTaskText = Objects.requireNonNull(getView()).findViewById(R.id.taskDescription);
        newTitle = Objects.requireNonNull(getView()).findViewById(R.id.taskTitle);
        newDueDate = Objects.requireNonNull(getView()).findViewById(R.id.taskDueDate);
        newTaskSaveButton = Objects.requireNonNull(getView()).findViewById(R.id.saveTaskButton);
        priorityGroup = view.findViewById(R.id.taskPriority);
        switchOption = view.findViewById(R.id.switchOption);
        //ubicación
        selectedLocationText = view.findViewById(R.id.selectedLocationText); // Inicializar el TextView para mostrar la ubicación.
        selectLocationButton = view.findViewById(R.id.selectLocationButton); // Inicializar el botón.
        //imagenes
        selectImageButton = view.findViewById(R.id.selectImageButton);
        previewImageView = view.findViewById(R.id.previewImageView);
        deleteSelectionButton = view.findViewById(R.id.deleteSelectionButton);
        //cancel button
        cancelTaskButton = view.findViewById(R.id.cancelTaskButton);
        cancelTaskButton.setOnClickListener(v -> dismiss());

        boolean isUpdate = false;

        LinearLayout locationLayout = view.findViewById(R.id.locationLayout);
        LinearLayout imageLayout = view.findViewById(R.id.ImageLayout);

        // Establecer estado inicial del switch
        switchOption.setChecked(true); // true = imagen, false = ubicación
        switchOption.setText("Agregar imagen"); // texto inicial coherente con estado
        imageLayout.setVisibility(View.VISIBLE);
        locationLayout.setVisibility(View.GONE);

        switchOption.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                switchOption.setText("Agregar imagen");
                imageLayout.setVisibility(View.VISIBLE);
                locationLayout.setVisibility(View.GONE);
            } else {
                switchOption.setText("Agregar ubicación");
                locationLayout.setVisibility(View.VISIBLE);
                imageLayout.setVisibility(View.GONE);
            }
        });

        switchOption.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                // Mostrar imagen, ocultar ubicación
                switchOption.setText("Agregar imagen");
                imageLayout.setVisibility(View.VISIBLE);
                locationLayout.setVisibility(View.GONE);
            } else {
                // Mostrar ubicación, ocultar imagen
                switchOption.setText("Agregar ubicación");
                locationLayout.setVisibility(View.VISIBLE);
                imageLayout.setVisibility(View.GONE);
            }
        });


        selectLocationButton.setOnClickListener(v -> {
            // Abrir la actividad SelectLocation
            Intent intent = new Intent(getActivity(), SelectLocation.class);
            startActivityForResult(intent, REQUEST_LOCATION);
        });


        // Verificación del bundle de argumentos y configuración de vistas
        final Bundle bundle = getArguments();
        if (bundle != null) {
            isUpdate = true;

            String task = bundle.getString("task");
            if (task != null) {
                newTaskText.setText(task);
            }

            String title = bundle.getString("title");
            if (title != null) {
                newTitle.setText(title);
            }

            String dueDateString = bundle.getString("dueDate");
            if (dueDateString != null) {
                // Convertir el String a Date
                Date dueDate = convertStringToDate(dueDateString);

                // Convertir la Date de nuevo a String con el formato adecuado
                //SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

                String formattedDate = sdf.format(dueDate);

                // Mostrar la fecha en el EditText
                newDueDate.setText(formattedDate);
            }
            // Recuperar prioridad y marcar el radio correspondiente
            int priority = bundle.getInt("priority", 0);
            if (priority != 0) {
                selectedPriority = priority;
                switch (priority) {
                    case 1:
                        priorityGroup.check(R.id.priorityHigh);
                        break;
                    case 2:
                        priorityGroup.check(R.id.priorityMedium);
                        break;
                    case 3:
                        priorityGroup.check(R.id.priorityLow);
                        break;
                }
            }

            // Recuperar imagen y ubicación
            imagePath = bundle.getString("imagePath", " ");
            latitude = bundle.getDouble("latitude", 1.797);
            longitude = bundle.getDouble("longitude", 1.797);

            if (imagePath != null && !imagePath.trim().isEmpty()) {
                previewImageView.setImageURI(Uri.parse(imagePath));
                previewImageView.setVisibility(View.VISIBLE);
                deleteSelectionButton.setVisibility(View.VISIBLE);
                switchOption.setChecked(true);
            } else if (latitude != 1.797 && longitude != 1.797) {
                selectedLocationText.setText("Ubicación: " + latitude + ", " + longitude);
                selectedLocationText.setVisibility(View.VISIBLE);
                switchOption.setChecked(false);
            }



            if (task != null && task.length() > 0) {
                newTaskSaveButton.setTextColor(ContextCompat.getColor(Objects.requireNonNull(getContext()), R.color.colorPrimaryDark));
            }
        }

        // Inicialización de la base de datos
        db = new DatabaseHandler(getActivity());
        db.openDatabase();

        // Configuración del TextWatcher para habilitar o deshabilitar el botón
        newTaskText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.toString().isEmpty()) {
                    newTaskSaveButton.setEnabled(false);
                    newTaskSaveButton.setTextColor(Color.GRAY);
                } else {
                    newTaskSaveButton.setEnabled(true);
                    newTaskSaveButton.setTextColor(ContextCompat.getColor(Objects.requireNonNull(getContext()), R.color.colorPrimaryDark));
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });


        newDueDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance(); // Usa una sola instancia

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    getActivity(),
                    (datePicker, selectedYear, selectedMonth, selectedDay) -> {
                        calendar.set(Calendar.YEAR, selectedYear);
                        calendar.set(Calendar.MONTH, selectedMonth);
                        calendar.set(Calendar.DAY_OF_MONTH, selectedDay);

                        TimePickerDialog timePickerDialog = new TimePickerDialog(
                                getActivity(),
                                (timePicker, hourOfDay, minute) -> {  // Renombramos 'view' a 'timePicker'
                                    calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                                    calendar.set(Calendar.MINUTE, minute);

                                    String selectedDate = sdf.format(calendar.getTime());
                                    newDueDate.setText(selectedDate);  // Muestra la fecha y hora
                                },
                                calendar.get(Calendar.HOUR_OF_DAY),
                                calendar.get(Calendar.MINUTE),
                                true
                        );
                        timePickerDialog.show();
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );
            datePickerDialog.show();
        });



        priorityGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                switch (checkedId) {
                    case R.id.priorityHigh:
                        selectedPriority = 1;
                        break;
                    case R.id.priorityMedium:
                        selectedPriority = 2;
                        break;
                    case R.id.priorityLow:
                        selectedPriority = 3;
                        break;
                }
                Log.d(TAG, "Prioridad seleccionada: " + selectedPriority);
            }
        });
        selectImageButton.setOnClickListener(v -> {
            // Verificar permisos antes de mostrar las opciones
            checkPermissions();
            // Opciones para seleccionar la imagen (cámara o galería)
            String[] options = {"Tomar foto", "Seleccionar desde galería"};
            AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
            builder.setItems(options, (dialog, which) -> {
                if (which == 0) {
                    openCamera();
                } else {
                    openGallery();
                }
            });
            deleteSelectionButton.setVisibility(View.VISIBLE);
            builder.show();
        });

        deleteSelectionButton.setOnClickListener(v -> {
            previewImageView.setVisibility(View.GONE);
            deleteSelectionButton.setVisibility(View.GONE);
            imagePath = " "; // Limpiar la ruta de la imagen
        });

        // Configuración del botón de guardado
        final boolean finalIsUpdate = isUpdate;
        newTaskSaveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String text = newTaskText.getText().toString();
                String title = newTitle.getText().toString();
                String dueDateString = newDueDate.getText().toString();
                // Verificar si la fecha está vacía
                Date dueDate = null;
                if (!dueDateString.isEmpty()) {
                    dueDate = convertStringToDate(dueDateString); // Convertir el String a Date
                }


                if (finalIsUpdate) {
                    int id = bundle.getInt("id");
                    Log.d("UPDATE_IMAGE_PATH", "Ruta de imagen al guardar: " + imagePath);
                    db.updateTask(id, text, title, dueDate, selectedPriority, latitude, longitude, imagePath, switchOption.isChecked());
                } else {
                    ToDoModel task = new ToDoModel();
                    task.setTask(text);
                    task.setTitle(title);
                    task.setDueDate(dueDate); // Usar el Date convertido
                    task.setStatus(0);
                    task.setPriority(selectedPriority);
                    task.setLatitude(latitude);
                    task.setLongitude(longitude);
                    task.setImagePath(imagePath);
                    task.setShowImage(switchOption.isChecked());
                    db.insertTask(task);
                }
                dismiss();
            }
        });
    }
    private Date convertStringToDate(String dateString) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        try {
            return sdf.parse(dateString);
        } catch (ParseException | java.text.ParseException e) {
            e.printStackTrace();
        }
        return null;
    }
    private void openCamera() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (cameraIntent.resolveActivity(getActivity().getPackageManager()) != null) {
            startActivityForResult(cameraIntent, REQUEST_CAMERA);
        }
    }
    private void openGallery() {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(galleryIntent, REQUEST_GALLERY);
    }
    /*@Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == REQUEST_CAMERA) {
                Bitmap photo = (Bitmap) data.getExtras().get("data");
                previewImageView.setImageBitmap(photo);
                previewImageView.setVisibility(View.VISIBLE);
                deleteSelectionButton.setVisibility(View.VISIBLE);
                imagePath = saveImage(photo); // Implementa un método para guardar la imagen si es necesario
            } else if (requestCode == REQUEST_GALLERY) {
                Uri selectedImage = data.getData();
                previewImageView.setImageURI(selectedImage);
                previewImageView.setVisibility(View.VISIBLE);
                deleteSelectionButton.setVisibility(View.VISIBLE);
                imagePath = getPathFromUri(selectedImage); // Métodos para obtener la ruta de la imagen
            }
        }
    }*/
    private String saveImage(Bitmap bitmap) {
        String fileName = "task_image_" + System.currentTimeMillis() + ".jpg";
        File imageFile = new File(getContext().getFilesDir(), fileName);
        try (FileOutputStream outStream = new FileOutputStream(imageFile)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outStream);
            outStream.flush();
            return imageFile.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
    private void checkPermissions() {
        if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.CAMERA}, 100);
        }

        if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 101);
        }
    }

    // Manejo del resultado de la actividad de selección de ubicación
    /*@Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_LOCATION && resultCode == Activity.RESULT_OK && data != null) {
            latitude = data.getDoubleExtra("latitude", 1.797);
            longitude = data.getDoubleExtra("longitude", 1.797);

            // Hacer visible el TextView y mostrar las coordenadas
            selectedLocationText.setVisibility(View.VISIBLE);
            selectedLocationText.setText("Ubicación: " + latitude + ", " + longitude);
        }
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permiso de cámara concedido
                openCamera();
            } else {
                // Permiso de cámara denegado
                Toast.makeText(getActivity(), "Permiso de cámara denegado", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == 101) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permiso de almacenamiento concedido
            } else {
                // Permiso de almacenamiento denegado
                Toast.makeText(getActivity(), "Permiso de almacenamiento denegado", Toast.LENGTH_SHORT).show();
            }
        }
    }
    */
    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == Activity.RESULT_OK && data != null) {
            switch (requestCode) {
                case REQUEST_LOCATION:
                    latitude = data.getDoubleExtra("latitude", 1.797);
                    longitude = data.getDoubleExtra("longitude", 1.797);

                    // Mostrar la ubicación seleccionada
                    selectedLocationText.setVisibility(View.VISIBLE);
                    selectedLocationText.setText("Ubicación: " + latitude + ", " + longitude);
                    break;

                case REQUEST_CAMERA:
                    Bitmap photo = (Bitmap) data.getExtras().get("data");
                    previewImageView.setImageBitmap(photo);
                    previewImageView.setVisibility(View.VISIBLE);
                    deleteSelectionButton.setVisibility(View.VISIBLE);
                    imagePath = saveImage(photo); // Guardar imagen
                    break;

                case REQUEST_GALLERY:
                    Uri selectedImage = data.getData();
                    previewImageView.setImageURI(selectedImage);
                    previewImageView.setVisibility(View.VISIBLE);
                    deleteSelectionButton.setVisibility(View.VISIBLE);
                    imagePath = selectedImage.toString(); // Obtener ruta
                    break;
            }
        }
    }

    @Override
    public void onDismiss(@NonNull DialogInterface dialog){
        Activity activity = getActivity();
        if(activity instanceof DialogCloseListener)
            ((DialogCloseListener)activity).handleDialogClose(dialog);
    }
}
