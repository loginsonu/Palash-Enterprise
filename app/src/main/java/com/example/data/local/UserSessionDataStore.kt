package com.example.data.local


import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.User
import com.example.domain.model.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userSessionDataStore by preferencesDataStore(
    name = "user_session"
)

class UserSessionDataStore(
    private val context: Context
) {

    private object Keys {
        val USER_ID = intPreferencesKey("user_id")
        val USERNAME = stringPreferencesKey("username")
        val ROLE = stringPreferencesKey("role")
        val FULL_NAME = stringPreferencesKey("full_name")
        val EMAIL = stringPreferencesKey("email")
        val ADDRESS = stringPreferencesKey("address")
        val STATUS = stringPreferencesKey("status")

        val PHONE_NUMBER = stringPreferencesKey("phoneNumber")

        val GST = stringPreferencesKey("GST")

        val phoneNumber = stringPreferencesKey("phoneNumber")

        val bankName = stringPreferencesKey("bankName")

        val bankIfsc = stringPreferencesKey("bankIfsc")

        val  bankAccount = stringPreferencesKey("bankAccount")
    }

    val currentUser: Flow<User?> =
        context.userSessionDataStore.data.map { preferences ->

            val userId = preferences[Keys.USER_ID]

            // No user ID means there is no logged-in session
            if (userId == null) {
                null
            } else {
                User(
                    id = userId,
                    username = preferences[Keys.USERNAME].orEmpty(),
                    role = preferences[Keys.ROLE]
                        ?.let { UserRole.valueOf(it) }
                        ?: UserRole.SUPPLIER,
                    fullName = preferences[Keys.FULL_NAME].orEmpty(),
                    email = preferences[Keys.EMAIL].orEmpty(),
                    address = preferences[Keys.ADDRESS].orEmpty(),
                    status = preferences[Keys.STATUS].orEmpty(),
                    gstNumber = preferences[Keys.GST].orEmpty(),
                    phoneNumber = preferences[Keys.PHONE_NUMBER].orEmpty(),
                    bankName = preferences[Keys.bankName].orEmpty(),
                    bankIfsc = preferences[Keys.bankIfsc].orEmpty(),
                    bankAccount = preferences[Keys.bankAccount].orEmpty()
                )
            }
        }

    suspend fun saveUser(user: User) {
        context.userSessionDataStore.edit { preferences ->

            user.id?.let {
                preferences[Keys.USER_ID] = it
            }

            preferences[Keys.USERNAME] = user.username
            preferences[Keys.ROLE] = user.role.name
            preferences[Keys.FULL_NAME] = user.fullName
            preferences[Keys.EMAIL] = user.email
            preferences[Keys.ADDRESS] = user.address
            preferences[Keys.STATUS] = user.status
            preferences[Keys.GST] = user.gstNumber
            preferences[Keys.PHONE_NUMBER] = user.phoneNumber
            preferences[Keys.bankName] = user.bankName
            preferences[Keys.bankIfsc] = user.bankIfsc
            preferences[Keys.bankAccount] = user.bankAccount

        }
    }

    suspend fun updateProfile(
        email: String,
        address: String,
        phoneNumber: String,
        bankName: String,
        bankAccount: String,
        bankIfsc: String
    ) {
        context.userSessionDataStore.edit { preferences ->
            preferences[Keys.EMAIL] = email
            preferences[Keys.ADDRESS] = address
            preferences[Keys.PHONE_NUMBER] = phoneNumber
            preferences[Keys.bankName] = bankName
            preferences[Keys.bankAccount] = bankAccount
            preferences[Keys.bankIfsc] = bankIfsc
        }
    }
    suspend fun clearUser() {
        context.userSessionDataStore.edit {
            it.clear()
        }
    }
}