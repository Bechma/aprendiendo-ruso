# Aprendiendo Ruso (Ру́сский язы́к) — Aplicación Android

Aplicación Android nativa (Kotlin + Jetpack Compose + Material 3) diseñada específicamente para **hispanohablantes que quieren aprender ruso desde cero (A0 → A1+)** mediante juegos, retos progresivos, práctica de escritura en cirílico, comprensión auditiva y pronunciación oral, con **trazabilidad completa hacia fuentes lingüísticas gratuitas y verificadas**.

---

## Características Principales

### 1. Ruta Progresiva desde Cero (13 Unidades · Estándar TORFL / ТРКИ A0 → A2)
- **Unidades 1–3 (A0 · Alfabeto y Fonética):** Las 33 letras del alfabeto cirílico divididas pedagógicamente en *letras amigas*, *falsos amigos* (`В, Н, Р, С, У, Х`), nuevas consonantes, vocales iotizadas y signos (`Ъ`, `Ь`). Incluye reglas críticas para hispanohablantes como el **ákaniye** (reducción de la `о` átona) y el **ensordecimiento final**.
- **Unidades 4–6 (A1 · Comunicación y Presente):** Saludos formales/informales (`вы` / `ты`), presentaciones (`Меня́ зову́т...`), los 3 géneros gramaticales, posesivos (`мой/моя́/моё/мои́`), regla ortográfica de las 7 letras y conjugaciones verbales I y II en presente.
- **Unidades 7–9 (A1 · Primeros Casos):** Caso **Prepositivo** (`Где?`, `в / на`), Caso **Acusativo** (objeto directo y dirección `Куда́?`), Caso **Genitivo** (`У меня́ есть / нет...` y concordancia con números).
- **Unidad 10 (A1+ · Tiempos y Aspecto Verbal):** Pasado por género (`-л / -ла / -ло / -ли`), futuro compuesto (`бу́ду` + infinitivo) e introducción al aspecto imperfectivo/perfectivo (`чита́ть / прочита́ть`, `де́лать / сде́лать`).
- **Unidades 11–13 (A2 · Todos los 6 Casos y Movimiento):** Caso **Dativo** (`Мне нра́вится`, edad y destinatario `Кому́?`), Caso **Instrumental** (`с молоко́м`, profesiones e instrumentos `Кем? Чем?`), **Verbos de Movimiento** (`идти́/ходи́ть`, `е́хать/е́здить`) y **Tabla Maestra de los 6 Casos Rusos**.

### 2. Importación Directa de Datos Abiertos (Tatoeba & OpenRussian)
- Desde **Fuentes → Open Data**, la aplicación consulta en vivo las APIs públicas de **[Tatoeba](https://tatoeba.org/es/)** (oraciones reales ruso ↔ español con licencia `CC BY 2.0 FR`) y **[OpenRussian](https://openrussian.org/)** (lemas con acento tónico, frecuencia y nivel CEFR bajo `CC BY-SA`), además de incluir un paquete inicial verificable offline.
- Todo lo importado se guarda en **Mi Mazo Abierto** (DataStore), conserva su enlace y licencia original, se puede escuchar con TTS y se convierte al instante en una sesión interactiva de juegos (traducción, escritura cirílica, construcción de frases y pronunciación oral).

### 2. Juegos y Retos para Hablar, Escuchar, Leer y Escribir
- **Taller de Escritura Cirílica:** Incluye un **teclado cirílico ruso integrado (ЙЦУКЕН)** con pistas fonéticas opcionales en español para aprender a escribir sin depender del teclado del sistema.
- **Reto de Voz y Pronunciación:** Usa `TextToSpeech` (`ru-RU`) con velocidad normal y lenta (`0.65x`) + `SpeechRecognizer` (`ru-RU`) para hablar en voz alta y medir la precisión fonética (con autoevaluación de respaldo offline).
- **Memoria Cirílica:** Juego de emparejamiento cronometrado ruso ↔ español con audio al revelar tarjetas.
- **Constructor de Frases:** Ordena bloques en cirílico para interiorizar sintaxis y terminaciones de casos.
- **Duelo Gramatical y Entrenamiento Auditivo:** Retos de comprensión oral pura y gramática aplicada con explicación inmediata.
- **Repetición Espaciada (Sistema Leitner SRS):** Programación inteligente de repasos, racha diaria, niveles XP y logros persistidos localmente con Jetpack DataStore.

### 3. Fuentes Lingüísticas Fidedignas y Verificables
Cada letra, palabra, tabla gramatical y reto dentro de la app enlaza directamente con sus fuentes verificadas (botón **«Fuente verificada»** y pestaña **Fuentes**). Consulta el catálogo completo de recursos gratuitos en [docs/RECURSOS_Y_REFERENCIAS.md](docs/RECURSOS_Y_REFERENCIAS.md), incluyendo:
- **Instituto Estatal de la Lengua Rusa A. S. Pushkin** (Estándar TORFL / ТРКИ)
- **Gramota.ru** (Normativa ortográfica y de acentuación avalada por el Instituto Vinográdov RAN)
- **OpenRussian.org** (Diccionario morfológico abierto CC BY-SA)
- **Wiktionary / Wikcionario / Wikilibros / Wikipedia en español** (IPA, fonología y gramática libre CC BY-SA 4.0)
- **Tatoeba** (Corpus abierto de frases ruso-español CC BY 2.0 FR)
- **RusoGratis.com**, **Loecsen**, **Forvo** y **RussianForFree**

---

## Arquitectura del Proyecto

```text
app/src/main/java/com/bechma/aprendiendoruso/
├── audio/                # Motor nativo TextToSpeech (normal / 0.65x) y SpeechRecognizer (ru-RU)
├── data/
│   ├── curriculum/       # Registro de fuentes, 33 letras cirílicas y currículo A0–A1+ (10 unidades)
│   ├── model/            # Modelos de dominio y progreso serializable
│   └── progress/         # Persistencia local con Jetpack DataStore
├── domain/               # Evaluador de escritura/voz cirílica, motor SRS Leitner y generador de retos
└── ui/
    ├── components/       # Teclado cirílico ЙЦУКЕН, controles de audio y visor de fuentes verificadas
    ├── screens/          # Ruta, Laboratorio Cirílico, Arena de Retos, Unidad, Sesión, Memoria, Fuentes, Progreso
    ├── theme/            # Tema Material 3 (claro y oscuro)
    └── viewmodel/        # Estado reactivo MVVM
```

---

## Cómo Compilar y Ejecutar

### Requisitos
- Android Studio (Koala / Ladybug o superior) o JDK 17+ con Android SDK configurado.
- Dispositivo físico o emulador con **Android 8.0 (API 26)** o superior.
- *(Recomendado para audio offline)* Paquete de voz **Ruso (ru-RU)** en *Ajustes de Android → Accesibilidad / Texto a voz*.

### Comandos desde terminal
```bash
# Ejecutar pruebas unitarias (integridad del currículo, fuentes, SRS y evaluador cirílico)
./gradlew testDebugUnitTest

# Compilar el APK de depuración
./gradlew assembleDebug
```
El APK generado se ubicará en `app/build/outputs/apk/debug/app-debug.apk`.
