package com.example.h

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.h.adapter.DateAdapter
import com.example.h.adapter.RoutineAdapter
import com.example.h.databinding.FragmentHomeBinding
import com.example.h.viewmodel.HomeViewModel
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels()

    private lateinit var dateAdapter: DateAdapter
    private lateinit var routineAdapter: RoutineAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerViews()
        observeViewModel()
    }

    private fun setupRecyclerViews() {
        // 날짜 어댑터 설정
        dateAdapter = DateAdapter { dateItem ->
            viewModel.selectDate(dateItem.fullDate)
        }
        binding.rvDateList.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvDateList.adapter = dateAdapter

        // 루틴 어댑터 설정
        routineAdapter = RoutineAdapter(
            onRoutineClick = { routineItem ->
                // 루틴 클릭 시 타이머 화면으로 이동
                val intent = Intent(requireContext(), ExerciseTimerActivity::class.java).apply {
                    putExtra("name", routineItem.name)
                    putExtra("gifUrl", routineItem.gifUrl)
                    putExtra("sets", routineItem.sets)
                    putExtra("reps", routineItem.reps)
                    putExtra("weight", routineItem.weight)
                    putExtra("description", "") // 필요 시 추가
                }
                startActivity(intent)
            },
            onRoutineLongClick = { routineItem ->
                // 루틴 롱클릭 시 삭제 확인 다이얼로그 표시
                showDeleteRoutineDialog(routineItem)
            }
        )
        binding.rvTodayRoutine.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvTodayRoutine.adapter = routineAdapter
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { uiState ->
                    binding.tvHomeGreeting.text = uiState.greetingMessage
                    binding.tvSelectedDate.text = uiState.selectedDateText

                    // ListAdapter는 submitList로 리스트를 전달
                    dateAdapter.submitList(uiState.dateList)
                    routineAdapter.submitList(uiState.routineList)
                }
            }
        }
    }

    private fun showDeleteRoutineDialog(item: com.example.h.data.RoutineItem) {
        AlertDialog.Builder(requireContext())
            .setTitle("삭제 확인")
            .setMessage("'${item.name}' 루틴을 삭제하시겠습니까?")
            .setPositiveButton("삭제") { _, _ ->
                viewModel.deleteRoutine(item)
            }
            .setNegativeButton("취소", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}