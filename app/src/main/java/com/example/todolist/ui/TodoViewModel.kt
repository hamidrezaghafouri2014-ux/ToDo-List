package com.example.todolist.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TodoViewModel @Inject constructor(
    private val repository: TodoRepository
) : ViewModel() {

    val allBoards: StateFlow<List<Board>> = repository.allBoards
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedBoardId = MutableStateFlow<Long?>(null)
    val selectedBoardId: StateFlow<Long?> = _selectedBoardId.asStateFlow()

    val tasks: StateFlow<List<Task>> = _selectedBoardId
        .flatMapLatest { boardId ->
            if (boardId == null) flowOf(emptyList())
            else repository.getTasksForBoard(boardId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectBoard(boardId: Long) {
        _selectedBoardId.value = boardId
    }

    fun addBoard(name: String) {
        viewModelScope.launch {
            val id = repository.insertBoard(Board(name = name))
            if (_selectedBoardId.value == null) {
                _selectedBoardId.value = id
            }
        }
    }

    fun addTask(title: String, description: String, priority: TaskPriority) {
        val boardId = _selectedBoardId.value ?: return
        viewModelScope.launch {
            repository.insertTask(
                Task(
                    boardId = boardId,
                    title = title,
                    description = description,
                    priority = priority,
                    status = TaskStatus.TODO
                )
            )
        }
    }

    fun updateTaskStatus(taskId: Long, newStatus: TaskStatus) {
        viewModelScope.launch {
            repository.updateTaskStatus(taskId, newStatus)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }
}
