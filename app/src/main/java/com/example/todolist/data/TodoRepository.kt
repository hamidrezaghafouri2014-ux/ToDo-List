package com.example.todolist.data

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TodoRepository @Inject constructor(
    private val todoDao: TodoDao
) {
    val allBoards: Flow<List<Board>> = todoDao.getAllBoards()

    fun getTasksForBoard(boardId: Long): Flow<List<Task>> = todoDao.getTasksForBoard(boardId)

    suspend fun insertBoard(board: Board) = todoDao.insertBoard(board)

    suspend fun deleteBoard(board: Board) = todoDao.deleteBoard(board)

    suspend fun insertTask(task: Task) = todoDao.insertTask(task)

    suspend fun updateTaskStatus(taskId: Long, newStatus: TaskStatus) = 
        todoDao.updateTaskStatus(taskId, newStatus)

    suspend fun deleteTask(task: Task) = todoDao.deleteTask(task)
}
