# Do-It Aplicación de Gestión de Tareas
## Descripción
La aplicación "Do-It" es una herramienta de gestión de tareas pensada para ayudar a los usuarios a organizar y manejar sus responsabilidades de manera eficiente. La funcionalidad de la aplicación está habilitada por varias actividades clave y componentes de soporte que trabajan juntos para proporcionar una experiencia de usuario fluida y ligera. Aplica

## Información del Proyecto
* **Desarrollador:** Luis Gerardo Rivera Bravo, registro 22110174.
* **Institución:** Centro de Enseñanza Técnica Industrial (CETI).
* **Materia:** Desarrollo para Dispositivos Móviles I.
* **Docente:** Luis Alberto Castañeda Rubio.
* **Fecha de entrega:** 17 de junio de 2024.
* **Versión:** 1.0.

## Interfaz y Actividades Principales
* **SplashActivity:** Pantalla de bienvenida que muestra el logo y prepara el entorno antes de abrir la aplicación.
* **MainActivity:** Interfaz central equipada con un `RecyclerView` donde los usuarios pueden visualizar, añadir y marcar sus tareas como completadas.
* **AddNewTask:** Formulario dedicado para que el usuario ingrese los detalles de una nueva tarea y la guarde en la base de datos.
* **CreditsActivity:** Pantalla diseñada para dar reconocimiento y mostrar la información de los desarrolladores.

## Arquitectura y Componentes Técnicos
* **Base de Datos:** Emplea SQLite a través de un `DatabaseHandler` para realizar operaciones CRUD (Crear, Leer, Actualizar, Eliminar) y asegurar el almacenamiento persistente.
* **Modelo de Datos:** Utiliza la estructura `ToDoModel` para definir atributos como el título, la descripción y el estado de cada tarea.
* **Adaptadores:** Implementa `ToDoAdapter` para enlazar los datos del modelo con las vistas visuales de la aplicación de manera dinámica.
* **Diseño UI:** Integra componentes de Material Design como `CardView` y `Floating Action Button` (FAB) para una interfaz moderna y accesible.
* **Interactividad Táctil:** Incorpora `RecyclerItemTouchHelper` para permitir gestos intuitivos, como deslizamientos para eliminar y arrastres para reordenar la lista.
* **Navegación:** Hace uso de `Intent` para lanzar nuevas actividades y comunicar datos entre los diferentes componentes.
* **Almacenamiento Local:** Utiliza `SharedPreferences` para mantener preferencias temporales o configuraciones de usuario en pares clave-valor.

## Herramientas de Pruebas
* **Pruebas Unitarias:** Se utiliza JUnit para asegurar que la lógica interna de la aplicación funcione correctamente.
* **Pruebas de Interfaz (UI):** Se emplea Espresso para realizar pruebas instrumentadas y verificar que la interfaz responda adecuadamente a la interacción del usuario.
