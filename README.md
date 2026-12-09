# VecinoVigilante - App Móvil de Alerta Vecinal

**VecinoVigilante** es una aplicación móvil nativa para Android desarrollada en **Kotlin** con **Jetpack Compose**, diseñada bajo los principios de **Clean Architecture**, **Soporte Híbrido Offline (Room + Supabase)** e **Inyección de Dependencias con Hilt**. Permite a los ciudadanos reportar incidencias urbanas, geolocalizarlas en un mapa interactivo (OpenStreetMap), adjuntar evidencia fotográfica comprimida, respaldar reportes comunitariamente y dar seguimiento a su ciclo de vida en tiempo real.

---

## 🏛 Diagrama de Arquitectura y Estructura por Capas

La aplicación sigue estrictamente **Clean Architecture** y la regla de dependencia unidireccional: `presentation` ➔ `domain` ⟵ `data`.

```mermaid
graph TD
    subgraph Presentation ["Capa Presentation (UI & Jetpack Compose)"]
        UI[Screens Compose: AuthScreen, MapScreen, NewReportScreen, DetailScreen, SettingsScreen]
        VM[ViewModels: AuthViewModel, MapViewModel, NewReportViewModel, etc.]
        UDF[Unidirectional Data Flow: UiState / StateFlow]
        UI --> VM
    end

    subgraph Domain ["Capa Domain (Reglas de Negocio - Kotlin Puro)"]
        UC[Casos de Uso: GetNearbyIncidents, CreateReport, VoteIncident, etc.]
        M[Modelos de Dominio: IncidentReport, UserPreferences, UserSession]
        IR[Contratos de Repositorio: IncidentRepository, AuthRepository, PreferencesRepository]
        UC --> IR
        UC --> M
    end

    subgraph Data ["Capa Data (Fuentes de Datos, Persistence & Mappers)"]
        RepoImpl[Implementaciones de Repositorio: IncidentRepositoryImpl, AuthRepositoryImpl]
        Room[Persistencia Local Room: AppDatabase, IncidentDao, IncidentEntity]
        DS[DataStore Preferences: Radio de Búsqueda, Categoría, Tema]
        SupaRemote[Cliente Supabase: Auth, Postgrest Database, Storage]
        Location[GPS: LocationTracker & FusedLocationProviderClient]
        
        RepoImpl --> Room
        RepoImpl --> DS
        RepoImpl --> SupaRemote
        RepoImpl --> Location
    end

    subgraph DI ["Capa DI (Dagger Hilt Container)"]
        Modules[Modules: DatabaseModule, NetworkModule, LocationModule, RepositoryModule, UseCaseModule]
    end

    VM --> UC
    RepoImpl ..|> IR
```

---

## 🛠 Tecnologías y Librerías Principales

- **Lenguaje & UI**: Kotlin `2.0.21` + Jetpack Compose con Material 3.
- **Inyección de Dependencias**: Dagger Hilt `2.55` + KSP.
- **Persistencia en Nube / Backend**: Supabase Kotlin SDK `3.0.3` (Postgrest Database, Auth Email/Password & Anonymous, Storage para imágenes).
- **Persistencia Local**: Room Database `2.6.1` (caché de incidencias y cola de sincronización sin conexión).
- **Preferencias de Usuario**: Jetpack DataStore Preferences `1.1.1`.
- **Mapas Interactivos**: OpenStreetMap (osmdroid-android `6.1.20`).
- **GPS & Sensores**: Google Play Services Location (`FusedLocationProviderClient`).
- **Carga de Imágenes**: Coil Compose `2.7.0`.
- **Navegación**: Navigation Compose `2.8.5`.
- **Pruebas Unitarias**: JUnit 4, Kotlinx Coroutines Test y MockK.

---

## 🔑 Configuración de Credenciales de Supabase

Las credenciales del proyecto en la nube están inyectadas en `app/build.gradle.kts` a través de `BuildConfig`:

```kotlin
buildConfigField("String", "SUPABASE_URL", "\"https://gkwwrogewodcnwwbbyin.supabase.co\"")
buildConfigField("String", "SUPABASE_KEY", "\"sb_publishable_bQczXYnFblYDBTiPOWlALQ_W_KBpnwq\"")
```

### Tabla en Supabase Postgrest (`incidents`):

Para replicar o consultar la tabla en Supabase, la estructura SQL es:

```sql
create table public.incidents (
  id uuid default gen_random_uuid() primary key,
  title text not null,
  description text not null,
  category text not null,
  status text default 'PENDING' not null,
  latitude double precision not null,
  longitude double precision not null,
  image_url text,
  author_id text not null,
  upvotes_count integer default 0,
  user_voted_ids text[] default '{}'::text[],
  created_at bigint default (extract(epoch from now()) * 1000)::bigint
);
```

### Storage Bucket:
- Nombre del bucket: `evidence-images` (Público para lectura de imágenes).

---

## 📱 Funcionalidades Clave

1. **Autenticación e Inicio de Sesión**:
   - Registro e Inicio de sesión con correo y contraseña.
   - Opción de **Inicio de sesión anónimo / Modo Invitado**.
2. **Exploración en Mapa Interactivo (Online / Offline)**:
   - Visualización de incidencias cercanas mediante marcadores diferenciados en OpenStreetMap.
   - Filtrado dinámico por categoría y radio de cobertura en kilómetros.
   - Modo Offline: Carga de reportes almacenados en caché Room si no hay conexión a internet.
3. **Creación de Reportes con Evidencia**:
   - Captura de título, descripción, categoría y coordenadas GPS automáticas.
   - Captura de fotografía desde la cámara con compresión optimizada en formato JPEG (80% calidad) antes de subir a Supabase Storage.
   - Cola de sincronización en Room si el reporte se realiza sin señal.
4. **Validación Comunitaria y Seguimiento**:
   - Voto único por usuario por cada incidencia para respaldo comunitario.
   - Transición de ciclo de vida de la incidencia (`PENDING` -> `IN_REVIEW` -> `RESOLVED`).
5. **Pantalla de Ajustes Persistida**:
   - Ajuste de radio de búsqueda (1 km a 50 km) guardado localmente en DataStore Preferences.
   - Preferencia de categoría por defecto y modo oscuro.

---

## 🧪 Ejecución del Proyecto y Pruebas Unitarias

### Compilar el APK de Desarrollo:
```bash
./gradlew app:assembleDebug
```

### Ejecutar Pruebas Unitarias (Casos de Uso y ViewModel):
```bash
./gradlew app:testDebugUnitTest
```

Las pruebas cubren:
- **`GetNearbyIncidentsUseCaseTest`**: Filtrado y retorno correcto de flujo de incidencias.
- **`CreateReportUseCaseTest`**: Validaciones de negocio (campos obligatorios) y delegación al repositorio.
- **`MapViewModelTest`**: Flujo reactivo de estado de UI, observación de preferencias y coordenadas GPS.
