import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys

class PassKeyManager(context: Context) {
    private val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)

    private val sharedPreferences = EncryptedSharedPreferences.create(
        "secure_pass_prefs",
        masterKeyAlias,
        context,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun isPassKeySet(): Boolean = sharedPreferences.contains("PASS_KEY")

    fun savePassKey(pin: String) {
        sharedPreferences.edit().putString("PASS_KEY", pin).apply()
    }

    fun validatePassKey(pin: String): Boolean {
        return sharedPreferences.getString("PASS_KEY", null) == pin
    }

    fun clearPassKey() {
        sharedPreferences.edit().remove("PASS_KEY").apply()
    }
}