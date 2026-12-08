package com.alsalah.school.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

data class Student(
    val id: String = "",
    val name: String = "",
    val classId: String = "",
    val parentUid: String = "",
    val photo: String = "",
    val active: Boolean = true
)

@Singleton
class SchoolRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore
) {
    suspend fun signIn(email: String, password: String) = auth.signInWithEmailAndPassword(email.trim(), password).await()

    suspend fun currentRole(): String {
        val uid = auth.currentUser?.uid ?: error("لم يتم تسجيل الدخول")
        val token = auth.currentUser!!.getIdToken(true).await()
        return token.claims["role"] as? String ?: error("لم تُعيّن صلاحية الحساب من الإدارة")
    }

    fun observeStudents(): Flow<List<Student>> = callbackFlow {
        val reg = db.collection("students").orderBy("name", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) { close(err); return@addSnapshotListener }
                trySend(snap?.documents?.map { d ->
                    Student(d.id, d.getString("name") ?: "", d.getString("classId") ?: "",
                        d.getString("parentUid") ?: "", d.getString("photo") ?: "", d.getBoolean("active") ?: true)
                }.orEmpty())
            }
        awaitClose { reg.remove() }
    }

    suspend fun addStudent(name: String, classId: String, parentUid: String) {
        require(name.isNotBlank()) { "أدخل اسم الطالب" }
        db.collection("students").add(mapOf(
            "name" to name.trim(), "classId" to classId.trim(), "parentUid" to parentUid.trim(),
            "photo" to "", "active" to true, "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
        )).await()
    }

    suspend fun deleteStudent(id: String) { db.collection("students").document(id).update("active", false).await() }
    suspend fun signOut() { auth.signOut() }
}

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {
    @Provides @Singleton fun auth(): FirebaseAuth = FirebaseAuth.getInstance()
    @Provides @Singleton fun firestore(): FirebaseFirestore = FirebaseFirestore.getInstance()
}
