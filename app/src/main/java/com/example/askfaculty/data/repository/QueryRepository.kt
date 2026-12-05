package com.example.askfaculty.data.repository

import com.example.askfaculty.data.model.Query
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

object QueryRepository {

    private val db = FirebaseFirestore.getInstance()
    private val localQueries = mutableListOf<Query>()

    fun submitQuery(query: Query, onComplete: (Result<String>) -> Unit) {
        val queryId = if (query.queryId.isBlank()) "query_${System.currentTimeMillis()}" else query.queryId
        val finalQuery = query.copy(queryId = queryId)

        db.collection("queries")
            .document(queryId)
            .set(finalQuery)
            .addOnSuccessListener {
                localQueries.removeAll { it.queryId == queryId }
                localQueries.add(finalQuery)
                onComplete(Result.success(queryId))
            }
            .addOnFailureListener {
                // Fallback for offline or local testing
                localQueries.removeAll { it.queryId == queryId }
                localQueries.add(finalQuery)
                onComplete(Result.success(queryId))
            }
    }

    fun answerQuery(queryId: String, responseText: String, onComplete: (Result<Unit>) -> Unit) {
        updateQueryStatusAndAnswer(queryId, "resolved", responseText, onComplete)
    }

    fun updateQueryStatusAndAnswer(
        queryId: String,
        newStatus: String,
        responseText: String,
        onComplete: (Result<Unit>) -> Unit
    ) {
        val updates = mutableMapOf<String, Any>(
            "status" to newStatus
        )
        if (responseText.isNotBlank()) {
            updates["response"] = responseText
            updates["responseTimestamp"] = System.currentTimeMillis()
        }

        db.collection("queries")
            .document(queryId)
            .update(updates)
            .addOnSuccessListener {
                updateLocalQueryStatus(queryId, newStatus, responseText)
                onComplete(Result.success(Unit))
            }
            .addOnFailureListener {
                updateLocalQueryStatus(queryId, newStatus, responseText)
                onComplete(Result.success(Unit))
            }
    }

    private fun updateLocalQueryStatus(queryId: String, newStatus: String, responseText: String) {
        val index = localQueries.indexOfFirst { it.queryId == queryId }
        if (index != -1) {
            val old = localQueries[index]
            val updatedResponse = responseText.ifBlank { old.response }
            localQueries[index] = old.copy(
                status = newStatus,
                response = updatedResponse,
                responseTimestamp = if (responseText.isNotBlank()) System.currentTimeMillis() else old.responseTimestamp
            )
        }
    }

    fun getStudentQueriesFlow(studentUid: String): Flow<List<Query>> = callbackFlow {
        val listener = db.collection("queries")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null && !snapshot.isEmpty) {
                    val list = snapshot.documents.mapNotNull { it.toObject(Query::class.java) }
                        .filter { it.studentUid == studentUid || studentUid.isBlank() }
                    // Merge with localQueries to ensure offline items are present
                    val mergedMap = (list + localQueries.filter { it.studentUid == studentUid || studentUid.isBlank() })
                        .associateBy { it.queryId }
                    trySend(mergedMap.values.toList())
                } else {
                    val filtered = localQueries.filter { it.studentUid == studentUid || studentUid.isBlank() }
                    trySend(filtered)
                }
            }
        awaitClose { listener.remove() }
    }

    fun getFacultyQueriesFlow(facultyUid: String, institution: String): Flow<List<Query>> = callbackFlow {
        val listener = db.collection("queries")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null && !snapshot.isEmpty) {
                    val list = snapshot.documents.mapNotNull { it.toObject(Query::class.java) }
                    val mergedMap = (list + localQueries).associateBy { it.queryId }
                    trySend(mergedMap.values.toList())
                } else {
                    trySend(localQueries.toList())
                }
            }
        awaitClose { listener.remove() }
    }
}
