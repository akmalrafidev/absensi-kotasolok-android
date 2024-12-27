import android.content.Context
import android.util.Log
import com.arafinsandbox.e_presensikotasolok.data.api.RetrofitInstance
import com.arafinsandbox.e_presensikotasolok.utils.SharedPreferencesHelper
import retrofit2.HttpException

object TokenValidator {

    private const val TAG = "TokenValidator"

    suspend fun validateToken(context: Context): Boolean {
        val token = SharedPreferencesHelper.getAccessToken(context)
        if (token.isNullOrEmpty()) {
            Log.e(TAG, "No token found in SharedPreferences")
            return false
        }

        return try {
            val response = RetrofitInstance.apiService.validateToken("Bearer $token")
            if (response.isSuccessful) {
                val contentType = response.headers()["Content-Type"]
                val responseBody = response.body()?.toString()

                if (contentType?.contains("text/html") == true || responseBody?.contains("<html>", true) == true) {
                    Log.e(TAG, "Invalid token. Response contains HTML content.")
                    false
                } else {
                    Log.d(TAG, "Token is valid.")
                    true
                }
            } else {
                Log.e(TAG, "Invalid token. HTTP Status: ${response.code()}")
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error: ${e.message}")
            false
        }

    }
}
