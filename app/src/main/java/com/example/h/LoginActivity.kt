package com.example.h

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.h.databinding.ActivityLoginBinding
import com.example.h.viewmodel.LoginUiState
import com.example.h.viewmodel.LoginViewModel
import com.kakao.sdk.auth.model.OAuthToken
import com.kakao.sdk.common.KakaoSdk
import com.kakao.sdk.user.UserApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    // `by viewModels()`를 통해 ViewModel 인스턴스 생성
    private val loginViewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 자동 로그인 처리
        val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
        if (prefs.getBoolean("isLoggedIn", false)) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        KakaoSdk.init(this, "97e1d56577054c441d6a3d9cf42184b6")

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.checkboxAutoLogin.isChecked = prefs.getBoolean("isAutoLoginChecked", false)

        // 회원가입 후 이메일 자동 입력 처리
        val passedEmail = intent.getStringExtra("email")
        if (!passedEmail.isNullOrEmpty()) {
            binding.etEmail.setText(passedEmail)
            binding.etPassword.requestFocus()
        }

        // 로그인 버튼은 ViewModel에 단순히 명령만 내림
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                showAlert("입력 오류", "아이디와 비밀번호를 모두 입력해주세요.")
            } else {
                loginViewModel.login(email, password)
            }
        }

        // ViewModel의 상태 변화(StateFlow)를 감지하고 그에 따라 UI를 업데이트
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                loginViewModel.loginUiState.collect { state ->
                    when (state) {
                        is LoginUiState.Success -> {
                            val response = state.loginResponse
                            saveTokenAndMove(binding.etEmail.text.toString(), response.accessToken, response.nickname, response.userId)
                        }
                        is LoginUiState.Error -> {
                            showAlert("로그인 실패", state.message)
                        }
                        is LoginUiState.Loading -> {
                            // 로딩 상태일 때 UI 처리 (예: 로딩 스피너 보이기)
                        }
                        is LoginUiState.Empty -> {
                            // 초기 상태
                        }
                    }
                }
            }
        }

        // --- 기타 리스너 ---
        binding.tvFindId.setOnClickListener {
            Toast.makeText(this, "아이디 찾기 화면으로 이동", Toast.LENGTH_SHORT).show()
        }

        binding.tvFindPw.setOnClickListener {
            Toast.makeText(this, "비밀번호 찾기 화면으로 이동", Toast.LENGTH_SHORT).show()
        }

        binding.tvSignUp.setOnClickListener {
            val intent = Intent(this, SignUpActivity::class.java)
            startActivity(intent)
        }

        binding.btnKakaoLogin.setOnClickListener {
            val callback: (OAuthToken?, Throwable?) -> Unit = { token, error ->
                if (error != null) {
                    showAlert("카카오 로그인 실패", error.localizedMessage ?: "에러 발생")
                } else if (token != null) {
                    getKakaoUserInfoAndLogin()
                }
            }

            if (UserApiClient.instance.isKakaoTalkLoginAvailable(this)) {
                UserApiClient.instance.loginWithKakaoTalk(context = this@LoginActivity, callback = callback)
            } else {
                UserApiClient.instance.loginWithKakaoAccount(context = this@LoginActivity, callback = callback)
            }
        }
    }

    private fun getKakaoUserInfoAndLogin() {
        UserApiClient.instance.me { user, error ->
            if (error != null) {
                showAlert("사용자 정보 오류", error.localizedMessage ?: "에러 발생")
            } else {
                val kakaoId = user?.id?.toString() ?: return@me
                val nickname = user.kakaoAccount?.profile?.nickname ?: "kakao_user"

                val json = JSONObject().apply {
                    put("kakao_id", kakaoId)
                    put("nickname", nickname)
                }

                // 이 부분의 네트워크 로직도 향후에 ViewModel과 Repository로 분리하는 것이 좋습니다.
                lifecycleScope.launch {
                    try {
                        val (code, response) = withContext(Dispatchers.IO) {
                            val url = URL("http://43.201.115.92:5000/auth/kakao/login")
                            val conn = url.openConnection() as HttpURLConnection
                            conn.requestMethod = "POST"
                            conn.setRequestProperty("Content-Type", "application/json")
                            conn.doOutput = true
                            conn.outputStream.write(json.toString().toByteArray())

                            val code = conn.responseCode
                            val result = conn.inputStream.bufferedReader().use { it.readText() }
                            Pair(code, result)
                        }

                        if (code == 200) {
                            val jsonObject = JSONObject(response)
                            val token = jsonObject.getString("access_token")
                            val nicknameFromServer = jsonObject.optString("nickname", nickname)
                            val userId = jsonObject.optInt("user_id", -1)
                            saveTokenAndMove("kakao_$kakaoId", token, nicknameFromServer, userId)
                        } else {
                            val msg = JSONObject(response).optString("message", "카카오 로그인 실패")
                            showAlert("실패", msg)
                        }
                    } catch (e: Exception) {
                        showAlert("오류", e.message ?: "카카오 로그인 중 오류")
                    }
                }
            }
        }
    }

    private fun saveTokenAndMove(email: String, token: String, nickname: String, userId: Int) {
        val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
        prefs.edit().apply {
            putString("email", email)
            putString("access_token", token)
            putString("nickname", nickname)
            putInt("user_id", userId)
            putBoolean("isLoggedIn", true)
            putBoolean("isAutoLoginChecked", binding.checkboxAutoLogin.isChecked)
            apply()
        }
        Toast.makeText(this, "로그인 성공", Toast.LENGTH_SHORT).show()
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun showAlert(title: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("확인", null)
            .show()
    }
}