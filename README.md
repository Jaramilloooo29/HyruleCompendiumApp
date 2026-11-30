# Hyrule Compendium App

Aplicación nativa para Android desarrollada en **Kotlin** con **Jetpack Compose** que consume la API REST v3 de [Hyrule Compendium](https://hyrule-compendium.com/) bajo la temática de *The Legend of Zelda*. La interfaz de usuario se encuentra completamente en inglés y centralizada en recursos de cadenas (`strings.xml`).

---

## Especificaciones técnicas

- **Lenguaje:** Kotlin
- **Interfaz de usuario:** Jetpack Compose + Material Design 3
- **Arquitectura:** MVVM (*Model-View-ViewModel*) con patrón Repositorio
- **SDK mínimo:** API 24 (Android 7.0 Nougat)
- **API consumida:** `https://api.hyrule-compendium.com/v3/compendium/`
- **Permisos requeridos:** `INTERNET` y `ACCESS_NETWORK_STATE`

### Dependencias principales
- **Retrofit 2 (`2.11.0`) + Gson Converter (`2.11.0`):** Consumo de endpoints REST y deserialización JSON.
- **Coil Compose (`2.7.0`):** Descarga y renderizado asíncrono de imágenes con estados de carga y error (`SubcomposeAsyncImage`).
- **Navigation Compose (`2.8.5`):** Grafo de navegación declarativo y paso de argumentos tipados entre pantallas.
- **Lifecycle ViewModel Compose (`2.8.7`):** Conservación de estado y ejecución de corrutinas ligadas al ciclo de vida (`viewModelScope` y `StateFlow`).
- **Material Icons Extended:** Íconos para formulario, categorías, detalles y alertas de red.

---

## Arquitectura y estructura del proyecto

El código fuente dentro de `com.jaramillo.hyrulecompendium` se divide por responsabilidades:

```text
com.jaramillo.hyrulecompendium
├── data
│   ├── CompendiumCategory.kt   # Enum con las 5 categorías y sus recursos de texto
│   ├── CompendiumModels.kt     # Data classes para mapear las respuestas JSON
│   ├── HyruleApiService.kt     # Endpoints GET de Retrofit
│   ├── RetrofitClient.kt       # Instancia singleton de Retrofit y OkHttpClient
│   ├── NetworkUtils.kt         # Verificación de conectividad validada (API 24+)
│   └── CompendiumRepository.kt # Lógica de red, deserialización flexible y manejo de errores
├── navigation
│   └── AppNavigation.kt        # Rutas y NavHost de la aplicación
├── ui
│   ├── screens
│   │   ├── LoginScreen.kt        # Inicio de sesión con validaciones
│   │   ├── HomeScreen.kt         # Menú principal con las 5 categorías
│   │   ├── CategoryListScreen.kt # Cuadrícula dinámica (LazyVerticalGrid)
│   │   └── EntryDetailScreen.kt  # Vista detallada de cada entrada
│   └── theme
│       ├── Color.kt              # Paleta fija (modo claro y oscuro) inspirada en Zelda
│       ├── Theme.kt              # Esquemas de color Material 3 sin color dinámico
│       └── Type.kt               # Configuración tipográfica
├── viewmodel
│   └── CompendiumViewModel.kt  # Estados reactivos (CategoryUiState / DetailUiState)
└── MainActivity.kt             # Punto de entrada que carga el tema y AppNavigation
```

---

## Flujo de trabajo de la aplicación

```text
LoginScreen ──(credenciales válidas)──► HomeScreen ──(categoría)──► CategoryListScreen ──(elemento)──► EntryDetailScreen
     ▲                                      │
     └──────────(Log out / limpia pila)─────┘
```

### 1. Inicio de sesión (`LoginScreen`)
- Solicita correo electrónico y contraseña mediante campos `OutlinedTextField` con estado persistente ante rotaciones (`rememberSaveable`) y botón para alternar la visibilidad de la contraseña.
- Ejecuta tres validaciones secuenciales antes de conceder acceso:
  1. Comprobación de campos no vacíos.
  2. Validación de formato de correo con `Patterns.EMAIL_ADDRESS`.
  3. Verificación exacta de credenciales:
    - **Correo:** `tallercmovil@gmail.com`
    - **Contraseña:** `t4ll3rcm0v1l?`
- Al autenticarse correctamente, navega a `HomeScreen` pasando el correo como argumento y elimina `login` del historial (`popUpTo`) para que el botón *Atrás* no regrese al formulario.

### 2. Pantalla principal (`HomeScreen`)
- Muestra un encabezado con el logotipo personalizado (`logo_app2.png`), un banner de bienvenida con el correo autenticado y un botón de cierre de sesión que limpia toda la pila de navegación (`popUpTo(0)`).
- Renderiza mediante `LazyColumn` las cinco categorías oficiales definidas en `CompendiumCategory`:
  - **Creatures** (`creatures`)
  - **Equipment** (`equipment`)
  - **Materials** (`materials`)
  - **Monsters** (`monsters`)
  - **Treasure** (`treasure`)

### 3. Listado dinámico por categoría (`CategoryListScreen`)
- Al seleccionar una categoría, `CompendiumViewModel` consulta `GET category/{category}` dentro de `viewModelScope` evitando recargas redundantes si la misma categoría ya se encuentra cargada en memoria.
- Despliega los resultados ordenados por `id` en una cuadrícula de dos columnas (`LazyVerticalGrid`), mostrando la imagen remota (con degradado de carga y respaldo ante error de imagen) y el nombre capitalizado de cada elemento.

### 4. Visualización de detalles (`EntryDetailScreen`)
- Al pulsar cualquier tarjeta del listado, navega a `detail/{identificador}` y consulta `GET entry/{id}`.
- Presenta imagen ampliada, número de entrada, insignia de juego base o DLC, nombre, categoría, descripción y lista de ubicaciones comunes. Cuando la API devuelve `null` o una lista vacía en descripción o ubicaciones, muestra mensajes de respaldo definidos en `strings.xml`.

---

## Conexión a la API y manejo de errores de red

1. **Configuración del cliente (`RetrofitClient`):** Configura `OkHttpClient` con tiempos de espera de 15 segundos usando `TimeUnit.SECONDS` para garantizar compatibilidad total con Android API 24.
2. **Validación previa de red (`NetworkUtils`):** Antes de lanzar cada petición, verifica mediante `ConnectivityManager` y `NetworkCapabilities` que exista una red activa con `NET_CAPABILITY_INTERNET` y `NET_CAPABILITY_VALIDATED`.
3. **Deserialización tolerante (`CompendiumRepository`):** Recibe el campo `data` como `JsonElement` para soportar tanto arreglos JSON directos como objetos subdivididos en múltiples subarreglos.
4. **Estados reactivos y recuperación (`ApiResult` / `StateFlow`):** Las respuestas se encapsulan en `Exito`, `SinInternet` (sin red o `IOException`) y `Error` (errores HTTP o de conversión). Ante cualquier fallo, tanto el listado como el detalle muestran una vista informativa con un botón **Retry** que fuerza una nueva consulta a la API.

---

## Ejecución local

1. Clonar el repositorio:
   ```bash
   git clone [https://github.com/Jaramilloooo29/HyruleCompendiumApp.git](https://github.com/Jaramilloooo29/HyruleCompendiumApp.git)
   ```
2. Abrir la carpeta del proyecto en **Android Studio**.
3. Esperar a que finalice la sincronización de Gradle.
4. Ejecutar en un emulador o dispositivo físico con **Android 7.0 (API 24) o superior** y conexión a Internet.

---

## Uso de Inteligencia Artificial

En el desarrollo de este proyecto se utilizó la herramienta de Inteligencia Artificial **Gemini Neon** exclusivamente para dos tareas de apoyo:

1. Definir una paleta de colores en formato hexadecimal acorde con la temática de *The Legend of Zelda* (modo claro y modo oscuro) compatible con Material Design 3, empleada posteriormente en `Color.kt` y `Theme.kt`.
2. Redactar y depurar los comentarios ya existentes dentro del código fuente para obtener descripciones más limpias, breves y directas, sin alterar la implementación.

Toda la arquitectura, lógica de negocio, consumo de API, navegación y componentes de interfaz fueron implementados a partir de los conocimientos del curso y la documentación técnica citada.

### Consulta 1: Paleta de colores temática

**Prompt utilizado:**
> *"Sugiere una paleta de colores en código hexadecimal para una aplicación Android en Material Design 3 inspirada en la estética de The Legend of Zelda (tonos verde oscuro/jade y dorado), incluyendo colores para fondo, superficies, texto y estados de error tanto en modo claro como en modo oscuro."*

**Respuesta de la IA:**
> Para una interfaz inspirada en *The Legend of Zelda* con buen contraste y compatibilidad con Material Design 3, puedes emplear la siguiente paleta basada en tonos Zonai (verde oscuro y jade) combinados con acentos dorados hylianos:
>
> **Colores principales y acentos:**
> - Verde oscuro principal (Primary Light / PrimaryContainer Dark): `#1E3D3A`
> - Verde profundo (OnPrimaryContainer Light): `#132927`
> - Jade secundario (Secondary Light / Primary Dark): `#4E9A84`
> - Jade claro (PrimaryContainer Light / OnPrimaryContainer Dark): `#D6ECE5`
> - Dorado hyliano (Tertiary Light / Secondary Dark): `#C49A3D`
> - Dorado claro (TertiaryContainer Light / Tertiary Dark): `#F5ECD4`
>
> **Modo claro (superficies y tipografía):**
> - Fondo (`background`): `#F3F6F5`
> - Superficie (`surface`): `#FFFFFF`
> - Variante de superficie (`surfaceVariant`): `#E6EFEC`
> - Texto principal (`onBackground` / `onSurface`): `#182422`
> - Texto secundario (`onSurfaceVariant`): `#566865`
> - Bordes (`outline`): `#C8D6D3`
> - Error (`error`): `#B3261E`
>
> **Modo oscuro (superficies y tipografía):**
> - Fondo (`background`): `#101918`
> - Superficie (`surface`): `#182524`
> - Variante de superficie (`surfaceVariant`): `#243533`
> - Texto principal (`onBackground` / `onSurface`): `#E5EEEC`
> - Texto secundario (`onSurfaceVariant`): `#B3C5C1`
> - Bordes (`outline`): `#3E524F`
> - Error (`error`): `#F2B8B5` (texto sobre error: `#601410`)
>
> **Recomendación de uso:** Desactiva el color dinámico (`dynamicColor`) en el tema principal de Compose para garantizar que la paleta temática se mantenga consistente en cualquier versión de Android.

### Consulta 2: Redacción y limpieza de comentarios existentes

**Prompt utilizado:**
> *"Mejora la redacción de los comentarios que ya escribí en mis archivos Kotlin para que sean más limpios, breves, directos y concretos, sin numerarlos y sin modificar el código."*

**Respuesta resumida de la IA:**
> Aquí tienes una versión más concisa y clara de tus comentarios existentes, enfocada únicamente en explicar la intención técnica de cada bloque:
>
> - **`RetrofitClient.kt`:** `// Usa TimeUnit para mantener compatibilidad completa con API 24`
> - **`CompendiumRepository.kt`:** `// Coordina la validación de conectividad, peticiones de red y conversión JSON` y `// Convierte listas directas o categorías divididas en varias listas`
> - **`CompendiumViewModel.kt`:** `// Consulta la API evitando recargas redundantes si la categoría ya está en memoria`
> - **`LoginScreen.kt`:** `// Valida campos vacíos, formato de correo y coincidencia de credenciales`
> - **`AppNavigation.kt`:** `// Elimina el login de la pila para evitar regresar con el botón atrás` y `// Limpia toda la pila al cerrar sesión y vuelve al inicio de sesión`
>
> **Recomendación de uso:** Conserva comentarios de una sola línea únicamente en validaciones, decisiones de compatibilidad y manejo de estado, omitiendo explicaciones redundantes sobre código autoexplicativo.

---

## Referencias (Formato IEEE)

### Documentación y recursos web

- [1] A. Borthakur, "Hyrule Compendium API v3 Documentation," *Hyrule Compendium API*. [En línea]. Disponible en: https://hyrule-compendium.com/ [Accedido: 29-nov-2026].
- [2] Google LLC, "Jetpack Compose Documentation," *Android Developers*. [En línea]. Disponible en: https://developer.android.com/compose [Accedido: 29-nov-2026].
- [3] Google LLC, "Material Design 3 Guidelines," *Material Design*. [En línea]. Disponible en: https://m3.material.io/ [Accedido: 29-nov-2026].
- [4] Google LLC, "Guide to app architecture (MVVM, ViewModel & StateFlow)," *Android Developers*. [En línea]. Disponible en: https://developer.android.com/topic/architecture [Accedido: 29-nov-2026].
- [5] Google LLC, "Navigating with Compose," *Android Developers*. [En línea]. Disponible en: https://developer.android.com/develop/ui/compose/navigation [Accedido: 29-nov-2026].
- [6] Google LLC, "Lists and grids in Compose (LazyColumn and LazyVerticalGrid)," *Android Developers*. [En línea]. Disponible en: https://developer.android.com/develop/ui/compose/lists [Accedido: 29-nov-2026].
- [7] Square, Inc., "Retrofit: A type-safe HTTP client for Android and Java," *Square Open Source*. [En línea]. Disponible en: https://square.github.io/retrofit/ [Accedido: 29-nov-2026].
- [8] Coil Contributors, "Coil for Jetpack Compose: Image loading for Android backed by Kotlin Coroutines," *Coil Documentation*. [En línea]. Disponible en: https://coil-kt.github.io/coil/compose/ [Accedido: 29-nov-2026].
- [9] Google LLC, "Monitor connectivity status and connection metering (NetworkCapabilities)," *Android Developers*. [En línea]. Disponible en: https://developer.android.com/training/monitoring-device-state/connectivity-status-type [Accedido: 29-nov-2026].
- [10] Google LLC, "Android Basics with Compose," *Android Developers Training Courses*. [En línea]. Disponible en: https://developer.android.com/courses/android-basics-compose/course [Accedido: 29-nov-2026].

### Videos y tutoriales puntuales en YouTube

- [11] Easy Tuto, "Simple Login Page | Jetpack Compose | Android Studio | 2024," *YouTube*, 1 mar. 2024. [Video en línea]. Disponible en: https://www.youtube.com/watch?v=-Kj9T1sa6zk [Accedido: 29-nov-2026].
- [12] Programación by AristiDevs, "MVVM con JETPACK COMPOSE desde CERO - TUTORIAL - Ejemplo Login con arquitectura MVVM en Android," *YouTube*, 25 ago. 2022. [Video en línea]. Disponible en: https://www.youtube.com/watch?v=EmUx8wgRxJw [Accedido: 29-nov-2026].
- [13] DroidScripter, "Building a Dynamic Jetpack Compose App with Retrofit | Fetch and Display Data from API," *YouTube*, 3 feb. 2025. [Video en línea]. Disponible en: https://www.youtube.com/watch?v=w6TIg_LzIxU [Accedido: 29-nov-2026].
- [14] DevExpert - IA para Desarrolladores, "Retrofit y Kotlin: La Guía Definitiva para Conectar tu App con APIs [Actualizado 2023]," *YouTube*, 28 sep. 2023. [Video en línea]. Disponible en: https://www.youtube.com/watch?v=2_DnhfQrwXQ [Accedido: 29-nov-2026].
- [15] P. Lackner, "Type-Safe Navigation with the OFFICIAL Compose Navigation Library," *YouTube*, 15 may. 2024. [Video en línea]. Disponible en: https://www.youtube.com/watch?v=AIC_OFQ1r3k [Accedido: 29-nov-2026].
- [16] Make it Easy, "Grid in Jetpack Compose | Android | Make It Easy," *YouTube*, 6 sep. 2021. [Video en línea]. Disponible en: https://www.youtube.com/watch?v=WybrpHOZ5hs [Accedido: 29-nov-2026].

### Clases grabadas del curso (material privado)

- [17] A. H. Perea Matsumura, "6 - Clase de taller 02-Oct-2026 - Continuación de aplicación Counter App con Compose, aplicando state hoisting, manejo de pantallas con diferentes tamaños, visibilidad de componentes y scrolling. Inicio de ejercicio Es primo con vistas XML," *Portal educativo de comunicación*, 2 oct. 2026. [Video privado].
- [18] A. H. Perea Matsumura, "7 - Clase de taller 09-Oct-2026 - Ejercicio Es primo con mensajes de error y localización. Inicio de ejercicio Es primo con Compose," *Portal educativo de comunicación*, 9 oct. 2026. [Video privado].
- [19] A. H. Perea Matsumura, "8 - Clase de taller 16-Oct-2026 - Ejercicio Es primo con Compose finalizado con internacionalización y validaciones. Ejercicio Views Nav con Activities e inicio de ejercicio Compose Nav," *Portal educativo de comunicación*, 16 oct. 2026. [Video privado].
- [20] A. H. Perea Matsumura, "9 - Clase de taller 23-Oct-2026 - Ejercicio Compose Nav con paso de parámetros, ejercicio Views Nav 2 con navegación con fragments y paso de parámetros e inicio de ejercicio Recycler CM," *Portal educativo de comunicación*, 23 oct. 2026. [Video privado].
- [21] A. H. Perea Matsumura, "10 - Clase de taller 30-Oct-2026 - Ejercicio Recycler CM y LazyColumn CM para listados dinámicos finalizados," *Portal educativo de comunicación*, 30 oct. 2026. [Video privado].
- [22] A. H. Perea Matsumura, "11 - Clase de taller 06-Nov-2026 - Inicio de ejercicio VideoGames CM con uso de retrofit y gson," *Portal educativo de comunicación*, 6 nov. 2026. [Video privado].
- [23] A. H. Perea Matsumura, "12 - Clase de taller 13-Nov-2026 - Finalización del ejercicio VideoGames CM, ejercicio Pokémon e inicio de ejercicio VideoGames CM con compose," *Portal educativo de comunicación*, 13 nov. 2026. [Video privado].
- [24] A. H. Perea Matsumura, "13 - Clase de taller 20-Nov-2026 - Finalización del ejercicio VideoGames CM con compose," *Portal educativo de comunicación*, 20 nov. 2026. [Video privado].
