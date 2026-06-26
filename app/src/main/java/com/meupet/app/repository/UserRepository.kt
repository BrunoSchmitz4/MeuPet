package com.meupet.app.repository
import android.net.Uri
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage
import com.meupet.app.model.User
import kotlinx.coroutines.tasks.await
class UserRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val usersCollection = firestore.collection("users")
    val currentFirebaseUser: FirebaseUser?
        get() = auth.currentUser
    suspend fun loginWithEmail(email: String, password: String): Result<FirebaseUser> = runCatching {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        result.user ?: error("Login failed")
    }
    suspend fun registerWithEmail(
        email: String,
        password: String,
        name: String
    ): Result<FirebaseUser> = runCatching {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val user = result.user ?: error("Registration failed")
        val newUser = User(id = user.uid, name = name, email = email)
        usersCollection.document(user.uid).set(newUser).await()
        user
    }
    suspend fun signInWithGoogle(account: GoogleSignInAccount): Result<FirebaseUser> = runCatching {
        val credential = GoogleAuthProvider.getCredential(account.idToken, null)
        val result = auth.signInWithCredential(credential).await()
        val user = result.user ?: error("Google sign-in failed")
        val googlePhotoUrl = user.photoUrl?.toString() ?: ""
        val existingDoc = usersCollection.document(user.uid).get().await()
        if (!existingDoc.exists()) {
            val newUser = User(
                id = user.uid,
                name = user.displayName ?: "",
                email = user.email ?: "",
                photoUrl = googlePhotoUrl
            )
            usersCollection.document(user.uid).set(newUser).await()
        } else if (googlePhotoUrl.isNotEmpty()) {
            usersCollection.document(user.uid)
                .set(mapOf("photoUrl" to googlePhotoUrl), SetOptions.merge()).await()
        }
        user
    }
    suspend fun fetchCurrentUser(): Result<User> = runCatching {
        val uid = auth.currentUser?.uid ?: error("Not authenticated")
        val doc = usersCollection.document(uid).get().await()
        val user = doc.toObject(User::class.java) ?: error("User not found")
        if (user.photoUrl.isEmpty()) {
            user.copy(photoUrl = auth.currentUser?.photoUrl?.toString() ?: "")
        } else {
            user
        }
    }
    suspend fun fetchUserById(userId: String): Result<User> = runCatching {
        val doc = usersCollection.document(userId).get().await()
        doc.toObject(User::class.java) ?: error("User not found")
    }
    suspend fun fetchUserPets(userId: String): Result<List<com.meupet.app.model.Pet>> = runCatching {
        val snapshot = firestore.collection("pets")
            .whereEqualTo("ownerId", userId)
            .get()
            .await()
        snapshot.toObjects(com.meupet.app.model.Pet::class.java)
    }
    suspend fun updateProfile(name: String, photoUri: Uri?): Result<Unit> = runCatching {
        val uid = auth.currentUser?.uid ?: error("Not authenticated")
        val updates = mutableMapOf<String, Any>("name" to name)
        if (photoUri != null) {
            val ref = FirebaseStorage.getInstance().reference.child("users/$uid.jpg")
            ref.putFile(photoUri).await()
            updates["photoUrl"] = ref.downloadUrl.await().toString()
        }
        usersCollection.document(uid).set(updates, SetOptions.merge()).await()
    }
    fun signOut() {
        auth.signOut()
    }
}
