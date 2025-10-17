package com.klazic.waterapp.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.Serializer
import androidx.datastore.dataStore
import com.klazic.waterapp.model.UserFactors
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream

object UserFactorsSerializer : Serializer<UserFactors> {
    override val defaultValue = UserFactors()

    override suspend fun readFrom(input: InputStream): UserFactors {
        return runCatching {
            Json.decodeFromString<UserFactors>(input.readBytes().decodeToString())
        }.getOrElse { defaultValue }
    }
    override suspend fun writeTo(t: UserFactors, output: OutputStream) =
        output.write(Json.encodeToString(t).encodeToByteArray())
}

val Context.userFactorsDataStore: DataStore<UserFactors> by dataStore(
    fileName = "user_factors.json",
    serializer = UserFactorsSerializer
)