package mx.itson.practicaautenticacioncastrof.presentation.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import mx.itson.practicaautenticacioncastrof.presentation.model.Artist

class HomeViewModel : ViewModel() {

    private val db: FirebaseFirestore = Firebase.firestore

    private val _artist = MutableStateFlow<List<Artist>>(emptyList())
    val artist: StateFlow<List<Artist>> = _artist

    init {
        getArtists()
    }

    private fun getArtists() {
        viewModelScope.launch {
            val result: List<Artist> = withContext(Dispatchers.IO) {
                getAllArtists()
            }
            _artist.value = result
        }
    }

    private suspend fun getAllArtists(): List<Artist> {
        return try {
            db.collection(ARTISTS_COLLECTION)
                .get()
                .await()
                .documents
                .mapNotNull { snapshot ->
                    snapshot.toObject(Artist::class.java)
                }
        } catch (e: Exception) {
            Log.i(TAG, e.toString())
            emptyList()
        }
    }

    fun addArtists() {
        repeat(20) {
            val random = (1..10000).random()
            val artist = Artist(
                name = "Random $random",
                description = "Descripcion random número $random",
                image = "https://images.dog.ceo/breeds/retriever-golden/n02099601_3004.jpg"
            )
            db.collection(ARTISTS_COLLECTION)
                .add(artist)
                .addOnSuccessListener { Log.i(TAG, "success") }
                .addOnFailureListener { Log.i(TAG, "failure") }
                .addOnCompleteListener { Log.i(TAG, "complete") }
        }
    }

    companion object {
        private const val TAG = "HomeViewModel"
        private const val ARTISTS_COLLECTION = "artists"
    }
}
