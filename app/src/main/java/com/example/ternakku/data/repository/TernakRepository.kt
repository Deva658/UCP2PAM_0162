package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.*
import com.example.ternakku.data.remote.ApiService
import org.json.JSONObject
import retrofit2.Response

class TernakRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {
    private fun <T> parseError(response: Response<T>): String {
        return try {
            val errorJson = response.errorBody()?.string()
            if (!errorJson.isNullOrEmpty()) {
                JSONObject(errorJson).optString("message", "Terjadi kesalahan (${response.code()})")
            } else {
                "Terjadi kesalahan (${response.code()})"
            }
        } catch (e: Exception) {
            "Gagal memproses respons server (${response.code()})"
        }
    }

    suspend fun register(username: String, email: String, password: String): Result<String> {
        return try {
            val res = api.register(RegisterRequest(username, email, password))
            if (res.isSuccessful && res.body() != null) {
                Result.success(res.body()!!.message)
            } else {
                Result.failure(Exception(parseError(res)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
        }
    }

    suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val res = api.login(LoginRequest(email, password))
            val body = res.body()
            if (res.isSuccessful && body != null && !body.token.isNullOrEmpty()) {
                tokenManager.saveSession(body.token, body.user?.username ?: "Pengguna")
                Result.success(body)
            } else {
                Result.failure(Exception(parseError(res)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage}"))
        }
    }

    suspend fun logout() {
        tokenManager.clearSession()
    }

    suspend fun getAllHewan(): Result<List<Hewan>> {
        return try {
            val res = api.getAllHewan()
            if (res.isSuccessful && res.body()?.success == true) {
                Result.success(res.body()?.data ?: emptyList())
            } else {
                if (res.code() == 401 || res.code() == 403) tokenManager.clearSession()
                Result.failure(Exception(parseError(res)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat data: ${e.localizedMessage}"))
        }
    }

    suspend fun getHewanById(id: Int): Result<Hewan> {
        return try {
            val res = api.getHewanById(id)
            val hewan = res.body()?.data
            if (res.isSuccessful && hewan != null) {
                Result.success(hewan)
            } else {
                Result.failure(Exception(parseError(res)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat detail: ${e.localizedMessage}"))
        }
    }

    suspend fun createHewan(request: HewanRequest): Result<String> {
        return try {
            val res = api.createHewan(request)
            if (res.isSuccessful && res.body()?.success == true) {
                Result.success(res.body()?.message ?: "Data berhasil ditambahkan")
            } else {
                Result.failure(Exception(parseError(res)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menambah data: ${e.localizedMessage}"))
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): Result<String> {
        return try {
            val res = api.updateHewan(id, request)
            if (res.isSuccessful && res.body()?.success == true) {
                Result.success(res.body()?.message ?: "Update berhasil")
            } else {
                Result.failure(Exception(parseError(res)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memperbarui data: ${e.localizedMessage}"))
        }
    }

    suspend fun deleteHewan(id: Int): Result<String> {
        return try {
            val res = api.deleteHewan(id)
            if (res.isSuccessful && res.body()?.success == true) {
                Result.success(res.body()?.message ?: "Data berhasil dihapus")
            } else {
                Result.failure(Exception(parseError(res)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menghapus data: ${e.localizedMessage}"))
        }
    }
}