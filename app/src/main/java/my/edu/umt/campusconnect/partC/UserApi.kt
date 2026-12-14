package my.edu.umt.campusconnect.partC

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import my.edu.umt.campusconnect.databinding.ItemUserBinding
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

data class User(val id: Int, val name: String, val email: String)

interface UserApi {
    @GET("users")
    suspend fun getUsers(): List<User>

    @GET("users/{id}")
    suspend fun getUser(@Path("id") id: Int): User

    @GET("users")
    fun getUsersCall(): Call<List<User>> // callback style, used in Break it
}

object ApiClient {
    private val okHttp = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    val userApi: UserApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://jsonplaceholder.typicode.com/") // must end with /
            .client(okHttp)
            .addConverterFactory(GsonConverterFactory.create()) // JSON to User objects
            .build()
            .create(UserApi::class.java)
    }
}

class UserAdapter : RecyclerView.Adapter<UserAdapter.VH>() {
    private var items = emptyList<User>()

    fun submit(list: List<User>) {
        items = list
        notifyDataSetChanged()
    }

    class VH(val b: ItemUserBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemUserBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.b.tvName.text = items[position].name
        holder.b.tvEmail.text = items[position].email
    }
}
