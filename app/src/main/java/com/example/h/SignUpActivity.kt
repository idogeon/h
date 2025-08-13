package com.example.h

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.h.data.SignUpRequest
import com.example.h.databinding.ActivitySignupBinding
import com.example.h.viewmodel.SignUpUiState
import com.example.h.viewmodel.SignUpViewModel
import kotlinx.coroutines.launch

class SignUpActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignupBinding
    private val viewModel: SignUpViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 툴바 설정
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        binding.toolbar.setNavigationOnClickListener {
            finish() // 뒤로가기
        }

        // 회원가입 버튼 클릭 시 ViewModel에 데이터 전달
        binding.btnSignUp.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val name = binding.etName.text.toString().trim()
            val birth = binding.etBirth.text.toString().trim()
            val nickname = binding.etNickname.text.toString().trim()

            if (email.isEmpty() || password.isEmpty() || name.isEmpty() || birth.isEmpty() || nickname.isEmpty()) {
                showAlert("입력 오류", "모든 항목을 입력해주세요.")
                return@setOnClickListener
            }

            val request = SignUpRequest(email, password, name, birth, nickname)
            viewModel.signUp(request)
        }

        // ViewModel의 UI 상태 관찰
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.signUpUiState.collect { state ->
                    when (state) {
                        is SignUpUiState.Success -> {
                            Toast.makeText(this@SignUpActivity, "회원가입 성공!", Toast.LENGTH_SHORT).show()
                            // 성공 시 로그인 화면으로 이동하며 이메일 전달
                            val intent = Intent(this@SignUpActivity, LoginActivity::class.java)
                            intent.putExtra("email", binding.etEmail.text.toString().trim())
                            startActivity(intent)
                            finish()
                        }

                        is SignUpUiState.Error -> {
                            showAlert("회원가입 실패", state.message)
                        }

                        is SignUpUiState.Loading -> {
                            // 로딩 처리 (예: 버튼 비활성화, 프로그레스바 표시)
                        }

                        else -> { // Empty
                        }
                    }
                }
            }
        }
    }

    private fun showAlert(title: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("확인", null)
            .show()
    }
}