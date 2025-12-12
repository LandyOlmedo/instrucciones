# Instrucciones para usar el JSON en Android

## 📁 Estructura de archivos

### 1. **Coloca el archivo JSON en tu proyecto Android**
Copia `manos_poker.json` a la carpeta `assets` de tu proyecto:
```
app/src/main/assets/manos_poker.json
```

Si la carpeta `assets` no existe, créala en `app/src/main/`.

### 2. **Agrega la dependencia de Gson en build.gradle**
En tu archivo `app/build.gradle`, agrega:

```gradle
dependencies {
    implementation 'com.google.code.gson:gson:2.10.1'
}
```

### 3. **Copia las clases Kotlin a tu proyecto**
- `ManoPoker.kt` → `app/src/main/java/com/tuapp/poker/`
- `JsonHelper.kt` → `app/src/main/java/com/tuapp/poker/`

Cambia el package al de tu aplicación.

## 🚀 Uso básico

```kotlin
// En cualquier Activity o Fragment
val manos = JsonHelper.cargarManosDesdeAssets(context)

manos?.forEach { mano ->
    Log.d("Poker", "${mano.mano}: ${mano.puntos} puntos")
}
```

## 📊 Ejemplos de uso

### Buscar una mano específica
```kotlin
val poker = manos?.find { it.mano == "Poker" }
poker?.let {
    println("Poker vale ${it.puntos} puntos")
}
```

### Ordenar por puntos
```kotlin
val mejoresManos = manos?.sortedByDescending { it.puntos }
```

### Filtrar manos
```kotlin
val manosAltas = manos?.filter { it.puntos >= 4 }
```

### Obtener la mano más valiosa
```kotlin
val mejorMano = manos?.maxByOrNull { it.puntos }
```

## 🎯 Uso en RecyclerView

```kotlin
class ManosAdapter(private val manos: List<ManoPoker>) : 
    RecyclerView.Adapter<ManosAdapter.ViewHolder>() {
    
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvMano: TextView = view.findViewById(R.id.tvMano)
        val tvPuntos: TextView = view.findViewById(R.id.tvPuntos)
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mano, parent, false)
        return ViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val mano = manos[position]
        holder.tvMano.text = mano.mano
        holder.tvPuntos.text = "${mano.puntos} puntos"
    }
    
    override fun getItemCount() = manos.size
}
```

## ⚡ Alternativa: Usar Raw Resources

Si prefieres usar la carpeta `raw` en lugar de `assets`:

1. Coloca el JSON en: `app/src/main/res/raw/manos_poker.json`
2. Modifica el helper:

```kotlin
fun cargarManosDesdeRaw(context: Context): List<ManoPoker>? {
    return try {
        val inputStream = context.resources.openRawResource(R.raw.manos_poker)
        val json = inputStream.bufferedReader().use { it.readText() }
        val gson = Gson()
        val tipoLista = object : TypeToken<List<ManoPoker>>() {}.type
        gson.fromJson(json, tipoLista)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
```

## 🔧 Notas importantes

- Los nombres de archivos en `assets` son sensibles a mayúsculas/minúsculas
- Asegúrate de tener permisos de lectura (no necesitas permisos especiales para assets)
- El JSON se carga de forma síncrona, considera usar coroutines para proyectos grandes:

```kotlin
viewModelScope.launch(Dispatchers.IO) {
    val manos = JsonHelper.cargarManosDesdeAssets(context)
    withContext(Dispatchers.Main) {
        // Actualizar UI
    }
}
```

## 🌐 Cargar JSON desde GitHub (remoto)

Si prefieres que tu app lea el JSON directamente desde este repositorio (sin empaquetarlo en `assets/raw`), puedes descargarlo desde GitHub RAW.

- URL RAW: https://raw.githubusercontent.com/LandyOlmedo/instrucciones/main/manos_poker.json

### Dependencias (Gradle)

```gradle
dependencies {
    implementation 'com.squareup.okhttp3:okhttp:4.12.0'
    implementation 'com.google.code.gson:gson:2.10.1'
}
```

### Permiso en el manifiesto

```xml
<uses-permission android:name="android.permission.INTERNET"/>
```

### Helper con coroutines (OkHttp + Gson)

```kotlin
object RemoteJsonHelper {
    private const val URL =
        "https://raw.githubusercontent.com/LandyOlmedo/instrucciones/main/manos_poker.json"

    private val client = okhttp3.OkHttpClient()
    private val gson = com.google.gson.Gson()

    suspend fun cargarManosDesdeGitHub(): List<ManoPoker> =
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            val request = okhttp3.Request.Builder().url(URL).build()
            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) error("HTTP ${'$'}{resp.code}")
                val body = resp.body?.string() ?: error("Respuesta vacía")
                val tipoLista = object : com.google.gson.reflect.TypeToken<List<ManoPoker>>() {}.type
                gson.fromJson<List<ManoPoker>>(body, tipoLista)
            }
        }
}
```

### Uso en una Activity/Fragment

```kotlin
class EjemploRemotoActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        lifecycleScope.launch {
            try {
                val manos = RemoteJsonHelper.cargarManosDesdeGitHub()
                // Actualiza UI
                manos.forEach { println("${'$'}{it.mano}: ${'$'}{it.puntos}") }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
```

### Notas
- La URL es HTTPS, por lo que no requiere configuración de tráfico claro.
- Considera cachear el resultado (p. ej., usando Room o un archivo local) para uso offline.
- Maneja errores de red y timeouts según tu UX.
