
import android.content.Context
import android.content.SharedPreferences
import com.example.travelapp3.model.TravelProposal
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import androidx.core.content.edit
import com.example.travelapp3.model.User
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonPrimitive
import com.google.gson.JsonSerializationContext
import com.google.gson.JsonSerializer
import java.lang.reflect.Type
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import android.util.Log

object UserStorage {
    private const val PREF_NAME = "TravelAppPrefsUser"
    private const val KEY_PROPOSALS = "saved_user"
    private const val KEY_FIRST_LAUNCH = "first_launch_user"
    private val gson : Gson = GsonBuilder()
        .registerTypeAdapter(LocalDate::class.java, object : JsonSerializer<LocalDate>, JsonDeserializer<LocalDate>{
            private val formatter = DateTimeFormatter.ISO_LOCAL_DATE
            override fun serialize(src: LocalDate?, typeOfSrc: Type?, context: JsonSerializationContext?): JsonElement{
                return JsonPrimitive(src?.format(formatter))
            }

            override fun deserialize(json: JsonElement?, typeOfT: Type?, context: JsonDeserializationContext?): LocalDate {
                return LocalDate.parse(json?.asString, formatter)
            }
        })
        .create()

    fun save(context: Context, users: List<User>) {
        val json = gson.toJson(users)
        val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_PROPOSALS, json).apply()
    }

    fun load(context: Context): List<User> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_PROPOSALS, null) ?: return emptyList()
        val type = object : TypeToken<List<User>>() {}.type
        Log.d("load", "load: $json")
        return gson.fromJson(json, type)
    }

    fun isFirstLaunch(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return !prefs.getBoolean(KEY_FIRST_LAUNCH, false)
    }

    fun setFirstLaunchDone(context: Context) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_FIRST_LAUNCH, true).apply()
    }
}
