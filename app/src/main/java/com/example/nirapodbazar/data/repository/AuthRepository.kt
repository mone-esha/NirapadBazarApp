package com.example.nirapodbazar.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.example.nirapodbazar.data.model.User
import kotlinx.coroutines.tasks.await

class AuthRepository
{
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    fun getCurrentUser(): FirebaseUser?
    {
        return auth.currentUser
    }

    suspend fun login(email: String, password: String): kotlin.Result<FirebaseUser>
    {
        return try
        {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            kotlin.Result.success(result.user!!)
        } catch (e: Exception) {
            kotlin.Result.failure(e)
        }
    }

    suspend fun register(
        email: String,
        password: String,
        name: String
    ): kotlin.Result<FirebaseUser>
    {
        return try
        {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user!!

            val user = User(
                uid = firebaseUser.uid,
                email = email,
                displayName = name
            )

            firestore.collection("users")
                .document(user.uid)
                .set(user)
                .await()

            kotlin.Result.success(firebaseUser)
        } catch (e: Exception) {
            kotlin.Result.failure(e)
        }
    }

    fun logout()
    {
        auth.signOut()
    }
}