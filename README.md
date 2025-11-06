# Examen Final - Aplicación de Registro y Auditoría

Esta es una aplicación para Android desarrollada como parte del examen final de Programación II. El proyecto demuestra la implementación de funcionalidades clave del desarrollo moderno en Android, cumpliendo con todos los requisitos del examen y añadiendo mejoras significativas de arquitectura y experiencia de usuario.

## Funcionalidades Principales

La aplicación está dividida en cuatro requerimientos principales, todos implementados con éxito.

### 1. Registro de Cliente con Fotos (Requerimiento 1)

- **Formulario Completo:** Una pantalla dedicada permite registrar la Cédula de Identidad, Nombre Completo, Dirección y Teléfono de un cliente.
- **Captura de Fotos:** Permite capturar 3 fotos directamente desde la cámara del dispositivo.
- **Vistas Previas:** Muestra una vista previa en miniatura de cada foto tomada antes de enviarla.
- **Envío a Servidor:** Los datos del formulario se serializan a formato **JSON** y se envían junto a las tres imágenes como una petición **Multipart** a un endpoint de prueba, utilizando la librería `Retrofit`.

### 2. Carga Múltiple de Archivos (Requerimiento 2)

- **Formulario de Carga:** Una segunda pantalla permite asociar múltiples archivos a un cliente existente, identificado por su CI.
- **Selección Múltiple:** El usuario puede seleccionar varios archivos de cualquier tipo (documentos, imágenes, videos) desde el almacenamiento del dispositivo.
- **Compresión Automática:** Todos los archivos seleccionados se comprimen automáticamente en un **único archivo `.zip`**.
- **Envío Eficiente:** El CI del cliente y el archivo `.zip` se envían al servidor en una sola petición **Multipart**.

### 3. Sistema de Auditoría Local (Requerimiento 3)

- **Base de Datos Local:** Se utiliza **Room** para persistir un registro de todos los eventos y errores importantes que ocurren en la aplicación.
- **Registro Detallado:** Cada log guarda información clave como la fecha/hora, la descripción del evento, la clase de origen y un **ID de operación** para agrupar eventos relacionados.
- **Visualizador de Logs:** Una pantalla dedicada muestra todos los logs almacenados, con un diseño profesional que agrupa visualmente las operaciones y usa colores para diferenciar el estado.

### 4. Sincronización Automática en Segundo Plano (Requerimiento 4)

- **Tarea Programada:** Se utiliza **WorkManager** para ejecutar una tarea periódica cada 5 minutos.
- **Sincronización Silenciosa:** La tarea se ejecuta en segundo plano y se encarga de:
    1. Recopilar todos los logs de la base de datos local.
    2. Enviarlos a un endpoint de prueba.
    3. **Eliminar los logs** de la base de datos local solo si el envío al servidor fue exitoso, garantizando que no se pierda información.

## Mejoras Adicionales (UI/UX y Buenas Prácticas)

Además de los requisitos básicos, se implementaron numerosas mejoras para elevar la calidad del proyecto:

- **Tema Claro y Oscuro:** Soporte completo para ambos modos, con un **interruptor en la barra de título** para cambiar el tema manualmente. La preferencia del usuario se guarda y se restaura al reiniciar la app.
- **Notificaciones Modernas:** Uso de `Snackbars` en lugar de `Toasts` para una retroalimentación al usuario más integrada y profesional.
- **Indicadores de Progreso:** Se muestran animaciones de carga (`ProgressBar`) durante las operaciones de red, mejorando la experiencia de usuario.
- **Navegación Fluida:** Transiciones suaves de desvanecimiento ("fade-in/fade-out") entre pantallas.
- **Organización de Código:** Se utiliza una `BaseActivity` para centralizar la lógica común (como el menú de temas y las transiciones) y se organiza el código en paquetes por funcionalidad (`ui`, `database`, `network`, `worker`).
- **Teclado Inteligente:** Los campos numéricos (CI, Teléfono) abren automáticamente el teclado numérico.
