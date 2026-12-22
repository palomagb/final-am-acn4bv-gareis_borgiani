# Aplicaciones Móviles - "Pet Care Tracker"

**Institución:** Escuela de Arte Multimedial Da Vinci  
**Materia:** Aplicaciones Móviles  
**Integrante:** Paloma Gareis Borgiani 

**Informe del proyecto:** "Pet Care Tracker" es una aplicación mobile diseñada para la gestión y seguimiento de la salud y rutina diaria de una mascota. Surge de la necesidad de centralizar y gestionar la información esencial de una mascota en una plataforma móvil. El objetivo principal es centralizar la información principal del animal (edad, peso, actividades) en una interfaz intuitiva que garantice la **persistencia de los datos** y en donde se pueda hacer un seguimiento del mismo, colocando información sobre el día a día de la mascota.

Para el desarrollo de la interfaz se trabajó bajo un **concepto minimalista y orgánico**. La elección de la paleta de colores, como tonos verdes suaves y crema, busca transmitir una sensación de bienestar y cuidado animal.

## 1. Introducción y arquitectura del proyecto

**Pet Care Tracker** es una aplicación móvil Android desarrollada en Java, orientada a la gestión integral y al seguimiento diario del cuidado de mascotas. El proyecto prioriza una arquitectura modular, una interfaz limpia centrada en la experiencia de usuario y persistencia híbrida en la nube y local.

### Stack tecnológico y buenas prácticas

| Aspecto | Implementación |
| :--- | :--- |
| **Lenguaje y plataforma** | Android nativo en Java (`AppCompatActivity`, XML) |
| **Autenticación** | **Firebase Authentication** (inicio de sesión, registro, cierre de sesión y recuperación de contraseña por correo con `sendPasswordResetEmail()`) |
| **Base de datos en la nube** | **Cloud Firestore** (colecciones `Usuarios`, `Mascotas` y subcolección `Mascotas/{uid}/Actividades` ordenada por `timestamp`) |
| **Persistencia local** | `SharedPreferences` segmentado por usuario (`PetCarePrefs_{uid}`) para caché local y preferencias |
| **Consumo de datos remotos** | **Retrofit + Gson** consumiendo `tips_mascotas.json` alojado en GitHub |
| **Carga de imágenes remotas** | **Glide** para descarga y renderizado asíncrono de imágenes por especie con respaldo local (`img_generica`) |
| **Organización de recursos** | Textos (incluyendo formateo HTML y parámetros dinámicos), medidas y colores centralizados en `strings.xml`, `dimens.xml` y `colors.xml` (sin valores hardcodeados) |
| **Arquitectura modular** | Separación de responsabilidades en paquetes `model` (`ActividadMascota`, `PetTip`) y `network` (`PetTipsApi`, `RetrofitClient`) |
| **Control de versiones** | GitHub con commits iterativos bajo la convención **Conventional Commits** (`feat:`, `fix:`, `refactor:`, `ui:`, `docs:`) |

---

## 2. Flujo de navegación y pasaje de datos

La aplicación cuenta con **6 pantallas** conectadas mediante `Intents` y banderas de optimización de pila (`FLAG_ACTIVITY_CLEAR_TOP`, `FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK`):

> `SplashActivity` → `LoginActivity` ⇄ `RegisterActivity` → `SetupPetActivity` → `MainActivity` ⇄ `ProfileActivity`

* **Pasaje de datos (`Extras`):** Desde `MainActivity` se envían `EXTRA_PET_NAME`, `EXTRA_PET_SPECIES` y `EXTRA_ACTIVITY_COUNT` hacia `ProfileActivity` mediante `Intent.putExtra()`, con respaldo en Firestore ante cualquier eventualidad.
* **Persistencia híbrida:** Todos los datos principales del usuario, su mascota y el historial de cuidados se sincronizan en Cloud Firestore, mientras que las preferencias de la cuenta y la caché de lectura rápida se mantienen en `SharedPreferences` por `UID`.

---

## 3. Descripción funcional por pantallas

### Pantalla de bienvenida: Splash Screen
<img width="300" alt="Pet Care Tracker (1)" src="https://github.com/user-attachments/assets/de03c867-ec19-4d15-afec-c8e0fcba002a" />
      
Se mantuvo la implementación de una **Splash Screen** como punto de entrada a la aplicación para que al iniciarla se pueda visualizar el nombre y logo de la app, teniendo una transición que dura unos segundos para luego pasar a la pantalla principal, generando una mejor experiencia UX.



### Pantalla 1: Login y Autenticación (`LoginActivity.java`)
<img width="300" alt="Screenshot_20260701_181406" src="https://github.com/user-attachments/assets/e9b19442-1341-409f-ab7a-bc1b0b432d5c" />
<img width="300" alt="Screenshot_20261222_165439" src="https://github.com/user-attachments/assets/bbc4ff32-5ad3-45e9-ace8-7a22557b0573" />
<img width="300" alt="resetpass" src="https://github.com/user-attachments/assets/07eb4a13-cce1-4302-86bb-8664294cd55a" />


* **Funcionalidad:** Permite el ingreso seguro del usuario, la recuperación de contraseña ante olvidos o el acceso a la pantalla de registro.
* **Comportamiento dinámico y validaciones:** Valida credenciales mediante Firebase Authentication mostrando un `ProgressBar` durante la consulta y notificaciones `Toast` ante campos vacíos o errores. Al autenticar, consulta `Mascotas/{uid}` en Firestore para redirigir automáticamente a `MainActivity` (si ya registró mascota) o a `SetupPetActivity` (si es la primera vez).
* **Recuperación de contraseña:** El `TextView` interactivo (`textRecuperar`) invoca `sendPasswordResetEmail()`, validando que el correo esté ingresado y enviando un enlace oficial a la casilla del usuario con confirmación vía `Toast`.
* **Layouts y Views:** `ConstraintLayout`, `EditText`, `TextView`, `ProgressBar` y `Button`.

### Pantalla 2: Creación de Cuenta (`RegisterActivity.java`)
<img width="300" alt="Screenshot_20260701_181444" src="https://github.com/user-attachments/assets/c1f8ee95-89b1-4fe9-a991-def8b172a8ae" />


* **Funcionalidad:** Permite dar de alta un nuevo usuario en el sistema.
* **Comportamiento dinámico y Firebase:** Valida campos obligatorios y longitud mínima de contraseña (con feedback por `Toast`), crea la cuenta en Firebase Auth, actualiza el nombre visible del perfil y registra el documento correspondiente en la colección `Usuarios` de Cloud Firestore, redirigiendo luego a la configuración inicial de la mascota.
* **Layouts y Views:** `ConstraintLayout`, `EditText`, `TextView`, `ProgressBar` y `Button`.

### Pantalla 3: Registro de la Mascota (`SetupPetActivity.java`)
<img width="300" alt="Screenshot_20261222_164748" src="https://github.com/user-attachments/assets/524f080d-3b65-40a6-bbdf-bb302e3fd8db" />


* **Funcionalidad:** Recopila los datos iniciales reales de la mascota para el usuario recién registrado.
* **Comportamiento dinámico y Firebase:** Valida y captura nombre, especie, edad, peso y género (mediante `RadioGroup` con opciones *Macho / Hembra*), guardando el documento en `Mascotas/{uid}` en Cloud Firestore e informando el resultado mediante `Toast`.
* **Layouts y Views:** `ConstraintLayout`, `LinearLayout`, `TextView`, `EditText`, `RadioGroup` / `RadioButton`, `ProgressBar` y `Button`.

### Pantalla 4: Dashboard Principal (`MainActivity.java`)
<img width="300" alt="Screenshot_20261222_175535" src="https://github.com/user-attachments/assets/04269bb0-973b-4cef-b9ec-1e149278fb18" />
<img width="300" alt="Screenshot_20261222_184902" src="https://github.com/user-attachments/assets/03f82752-02b2-4822-93cc-ac39939cb98f" />
<img width="300" alt="Screenshot_20261222_165033" src="https://github.com/user-attachments/assets/57b63087-85ec-4a42-8603-50aaeef3a47a" />
<img width="300" alt="Screenshot_20261222_165049" src="https://github.com/user-attachments/assets/b85c75e4-a100-4fa8-bacc-289b885bb6c1" />


* **Funcionalidad:** Pantalla central operativa que exhibe la ficha de la mascota, permite editar edad y peso, registra actividades diarias en la nube, refleja las preferencias del usuario y muestra consejos personalizados desde una URL remota.
* **Imágenes remotas (Glide):** Descarga y renderiza con **Glide** la imagen correspondiente a la especie de la mascota dentro de un `ImageView` con bordes redondeados (`setClipToOutline`), manteniéndola fija una vez cargada y utilizando `img_generica` como `placeholder` y respaldo ante errores de red.
* **Actividades dinámicas y Firestore:** Incluye una grilla 2x3 de botones de acción rápida (`+ COMIDA`, `+ AGUA`, `+ PASEO`, `+ JUEGO`, `+ HIGIENE`, `+ REMEDIO`). Al pulsarlos, calcula la hora actual, inserta dinámicamente un nuevo `TextView` al inicio del `ScrollView` (`container_historial`), persiste el registro en la subcolección `Mascotas/{uid}/Actividades` (consultada por `timestamp` descendente), actualiza la caché local y notifica con `Toast`.
* **Edición en tiempo real:** El botón flotante (`FloatingActionButton`) abre un `AlertDialog` para actualizar edad y peso en Firestore usando `SetOptions.merge()`, reflejando los cambios al instante.
* **Contenido remoto (Retrofit + Gson):** Tarjeta dinámica *"Consejo para tu mascota"* que consume `tips_mascotas.json` remoto, filtra los consejos según la especie de la mascota y permite rotarlos con el botón *"Otro consejo"*.
* **Integración con preferencias (`onResume`):** Lee las preferencias guardadas desde `ProfileActivity` para mostrar u ocultar la tarjeta de consejos y desplegar un banner dinámico con los recordatorios activos (*Alimentación*, *Hidratación*, *Medicación*).
* **Layouts y menú:** `ConstraintLayout` raíz combinado con `LinearLayout` verticales/horizontales, `ScrollView` con control de scroll anidado y `Toolbar` con menú de opciones para ir a *Mi Perfil* (enviando extras) o cerrar sesión.

### Pantalla 5: Perfil de Usuario y Preferencias (`ProfileActivity.java`)
<img width="300" alt="Screenshot_20260701_181622" src="https://github.com/user-attachments/assets/7fc1ac5e-a157-46a2-9c87-1f41a6044eb0" />


* **Funcionalidad:** Muestra la información de la cuenta, un resumen estadístico de la mascota, los ajustes de preferencias y la opción de cierre de sesión.
* **Recepción de extras y estadísticas:** Recibe `EXTRA_PET_NAME` y `EXTRA_ACTIVITY_COUNT` desde `MainActivity` (con consulta de respaldo a Firestore) para mostrar el nombre de la mascota y el total de actividades registradas.
* **Preferencias interactivas:** Cuatro controles `Switch` (*Recordatorio de alimentación*, *Recordatorio de hidratación*, *Recordatorio de medicación* y *Tips de cuidado natural y enriquecimiento*) con `OnCheckedChangeListener`. Cada cambio se persiste por usuario en `SharedPreferences`, notifica mediante `Toast` e impacta directamente en `MainActivity` al regresar.
* **Layouts y navegación:** `ConstraintLayout` con bloques `LinearLayout` modulares, `Toolbar` superior con flecha de retorno y menú de opciones, y botón dedicado para cerrar sesión en Firebase.

---

## 4. Conclusión

Con el desarrollo de **Pet Care Tracker** se alcanzó una aplicación móvil funcional, escalable y centrada en la experiencia del usuario, cumpliendo integralmente con los requisitos técnicos de la cátedra. La combinación de Firebase Authentication y Cloud Firestore para la gestión de usuarios, mascotas y actividades en la nube, junto con el consumo de datos e imágenes remotas mediante Retrofit y Glide, el pasaje de información con Extras, la sincronización de preferencias locales y la organización modular de recursos y código, consolidan un producto sólido y listo para su uso cotidiano.



## Demo app Pet Care Tracker:
https://drive.google.com/drive/folders/1jq76qCbzTChJ61su1-jqfGMpfrAnAH1W?usp=sharing
