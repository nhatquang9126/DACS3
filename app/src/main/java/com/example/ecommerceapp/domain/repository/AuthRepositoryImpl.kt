// File: data/repository/AuthRepositoryImpl.kt
package com.example.ecommerceapp.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestore
import com.example.ecommerceapp.domain.model.User
import com.example.ecommerceapp.domain.repository.AuthRepository
import com.example.ecommerceapp.domain.util.Resource
import kotlinx.coroutines.tasks.await

/**
 * Lớp này chịu trách nhiệm thực thi các chức năng gọi mạng thực tế.
 * Nó nhận vào FirebaseAuth và FirebaseFirestore để làm việc.
 */
class AuthRepositoryImpl(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRepository {

    override suspend fun register(email: String, password: String, username: String): Resource<User> {
        return try {
            // Bước 1: Yêu cầu Firebase Auth tạo tài khoản
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val userId = authResult.user?.uid ?: throw Exception("Không thể tạo mã người dùng.")

            // Bước 2: Khởi tạo đối tượng User của chúng ta
            val newUser = User(
                id = userId,
                email = email,
                fullName = username
            )

            // Bước 3: Lưu thông tin chi tiết vào Firestore (Collection "Users")
            firestore.collection("users")
                .document(userId)
                .set(newUser)
                .await() // Đợi lưu lên database xong mới đi tiếp

            // Bước 4: Trả về trạng thái thành công kèm theo dữ liệu user
            Resource.Success(newUser)

        } catch (e: Exception) {
            e.printStackTrace()
            val errorMessage = when (e) {
                is FirebaseAuthUserCollisionException -> "Email này đã được sử dụng bởi một tài khoản khác."
                is FirebaseAuthWeakPasswordException -> "Mật khẩu quá yếu."
                else -> e.localizedMessage ?: "Đã có lỗi không xác định khi đăng ký."
            }
            Resource.Error(errorMessage)
        }
    }

    override suspend fun login(email: String, password: String): Resource<User> {
        return try {
            // Bước 1: Yêu cầu Firebase Auth kiểm tra thông tin đăng nhập
            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            val userId = authResult.user?.uid ?: throw Exception("Tài khoản không tồn tại.")

            // Bước 2: Lên Firestore kéo thông tin chi tiết của user này về
            val document = firestore.collection("users")
                .document(userId)
                .get()
                .await()

            // Bước 3: Chuyển đổi dữ liệu từ Firestore thành đối tượng User của Kotlin
            val user = document.toObject(User::class.java)
                ?: throw Exception("Không tìm thấy thông tin hồ sơ người dùng.")

            // Bước 4: Trả về thành công
            Resource.Success(user)

        } catch (e: Exception) {
            e.printStackTrace()
            Resource.Error(e.message ?: "Email hoặc mật khẩu không chính xác.")
        }
    }

    override suspend fun getCurrentUser(): Resource<User> {
        return try {
            // Bước 1: Kiểm tra xem thiết bị có đang lưu phiên đăng nhập nào không
            val firebaseUser = auth.currentUser

            if (firebaseUser == null) {
                // Nếu không có ai đăng nhập, trả về lỗi để UI biết đường chuyển sang màn hình Login
                return Resource.Error("Người dùng chưa đăng nhập.")
            }

            // Bước 2: Nếu có người đăng nhập, dùng UID đó lên Firestore lấy thông tin chi tiết
            val document = firestore.collection("users")
                .document(firebaseUser.uid)
                .get()
                .await()

            // Bước 3: Chuyển đổi dữ liệu và trả về
            val user = document.toObject(User::class.java)
            if (user != null) {
                Resource.Success(user)
            } else {
                Resource.Error("Không tìm thấy hồ sơ người dùng trên hệ thống.")
            }

        } catch (e: Exception) {
            e.printStackTrace()
            Resource.Error(e.message ?: "Đã có lỗi xảy ra khi lấy thông tin.")
        }
    }

    override suspend fun logout(): Resource<Unit> {
        return try {
            // Yêu cầu Firebase xóa phiên đăng nhập trên thiết bị
            auth.signOut()

            // Trả về Success. Unit mang ý nghĩa là "thành công nhưng không cần trả về dữ liệu gì cả"
            Resource.Success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Resource.Error(e.message ?: "Không thể đăng xuất.")
        }
    }
}
