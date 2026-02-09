import android.content.Context
import com.example.prmp_labs.domain.HistoryItem
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.GenericTypeIndicator
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class DBRepository(context: Context) {
    private val prefs = context.getSharedPreferences("calculator_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    private val _historyUpdates = MutableSharedFlow<List<HistoryItem>>(replay = 1)
    val historyUpdates = _historyUpdates.asSharedFlow()
    private val database = FirebaseDatabase
        .getInstance("https://prmp-labs-default-rtdb.europe-west1.firebasedatabase.app/")
    fun getHistory(): List<HistoryItem> {
        val json = prefs.getString("history_list", null) ?: return emptyList()
        val type = object : TypeToken<List<HistoryItem>>() {}.type
        return gson.fromJson(json, type)
    }

    fun saveHistory(history: List<HistoryItem>) {
        val json = gson.toJson(history)
        prefs.edit().putString("history_list", json).apply()
        _historyUpdates.tryEmit(history)
    }

    fun clearHistory() {
        prefs.edit().remove("history_list").apply()
        _historyUpdates.tryEmit(emptyList())
    }

    fun uploadToCloud(onComplete: (String) -> Unit) {
        val currentHistory = getHistory()

        database.getReference("history").setValue(currentHistory)
            .addOnSuccessListener {
                onComplete( "Pushed successfully")
            }
            .addOnFailureListener { e ->
                onComplete( "Fail on push")
            }
    }
    fun fetchFromCloud(onComplete: (String) -> Unit) {
        database.getReference("history").get().addOnSuccessListener { snapshot ->
            try {
                val typeIndicator = object : GenericTypeIndicator<List<HistoryItem>>() {}
                val cloudHistory = snapshot.getValue(typeIndicator) ?: emptyList()

                saveHistory(cloudHistory)
                _historyUpdates.tryEmit(cloudHistory)
                onComplete( "Fetched successfully")
            } catch (e: Exception) {
                onComplete( "Fail on fetch")
            }
        }.addOnFailureListener {
            onComplete( "Fail on fetch")
        }
    }

    fun getCloudTheme(onResult: (String) -> Unit) {
        database.getReference("theme_color")
            .get()
            .addOnSuccessListener { snapshot ->
                val colorHex = snapshot.getValue(String::class.java) ?: "#6200EE"
                onResult(colorHex)
            }
    }
}