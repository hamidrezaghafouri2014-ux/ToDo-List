package com.example.todolist.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.todolist.data.*
import com.example.todolist.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoScreen(viewModel: TodoViewModel = hiltViewModel()) {
    val boards by viewModel.allBoards.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val selectedBoardId by viewModel.selectedBoardId.collectAsState()

    var showAddBoardDialog by remember { mutableStateOf(false) }
    var showAddTaskDialog by remember { mutableStateOf(false) }
    var expandedBoardMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val currentBoard = boards.find { it.id == selectedBoardId }
                    Text(currentBoard?.name ?: "Select Board", color = TextPrimary)
                },
                actions = {
                    IconButton(onClick = { expandedBoardMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Boards", tint = AccentCoffee)
                    }
                    DropdownMenu(
                        expanded = expandedBoardMenu,
                        onDismissRequest = { expandedBoardMenu = false }
                    ) {
                        boards.forEach { board ->
                            DropdownMenuItem(
                                text = { Text(board.name) },
                                onClick = {
                                    viewModel.selectBoard(board.id)
                                    expandedBoardMenu = false
                                }
                            )
                        }
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("Add Board", color = SecondaryCoffee) },
                            onClick = {
                                showAddBoardDialog = true
                                expandedBoardMenu = false
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        floatingActionButton = {
            if (selectedBoardId != null) {
                FloatingActionButton(
                    onClick = { showAddTaskDialog = true },
                    containerColor = PrimaryCoffee,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Task")
                }
            }
        },
        containerColor = DarkBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            if (selectedBoardId == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Select or create a board to start", color = TextSecondary)
                }
            } else {
                KanbanBoard(
                    tasks = tasks,
                    onStatusChange = { taskId, status -> viewModel.updateTaskStatus(taskId, status) }
                )
            }
        }
    }

    if (showAddBoardDialog) {
        AddBoardDialog(
            onDismiss = { showAddBoardDialog = false },
            onConfirm = { name ->
                viewModel.addBoard(name)
                showAddBoardDialog = false
            }
        )
    }

    if (showAddTaskDialog) {
        AddTaskDialog(
            onDismiss = { showAddTaskDialog = false },
            onConfirm = { title, desc, priority ->
                viewModel.addTask(title, desc, priority)
                showAddTaskDialog = false
            }
        )
    }
}

@Composable
fun KanbanBoard(
    tasks: List<Task>,
    onStatusChange: (Long, TaskStatus) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TaskColumn("TODO", tasks.filter { it.status == TaskStatus.TODO }, TaskStatus.TODO, Modifier.weight(1f), onStatusChange)
        TaskColumn("IN PROGRESS", tasks.filter { it.status == TaskStatus.IN_PROGRESS }, TaskStatus.IN_PROGRESS, Modifier.weight(1f), onStatusChange)
        TaskColumn("DONE", tasks.filter { it.status == TaskStatus.DONE }, TaskStatus.DONE, Modifier.weight(1f), onStatusChange)
    }
}

@Composable
fun TaskColumn(
    title: String,
    tasks: List<Task>,
    status: TaskStatus,
    modifier: Modifier,
    onStatusChange: (Long, TaskStatus) -> Unit
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = AccentCoffee,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(tasks) { task ->
                TaskCard(task, onStatusChange)
            }
        }
    }
}

@Composable
fun TaskCard(
    task: Task,
    onStatusChange: (Long, TaskStatus) -> Unit
) {
    val priorityColor = when (task.priority) {
        TaskPriority.LOW -> LowPriority
        TaskPriority.MEDIUM -> MediumPriority
        TaskPriority.HIGH -> HighPriority
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .size(width = 40.dp, height = 4.dp)
                    .background(priorityColor)
            )
            Spacer(Modifier.height(8.dp))
            Text(task.title, fontWeight = FontWeight.Bold, color = TextPrimary)
            if (task.description.isNotEmpty()) {
                Text(task.description, fontSize = 12.sp, color = TextSecondary, maxLines = 2)
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                if (task.status != TaskStatus.TODO) {
                    TextButton(onClick = { 
                        val prev = if (task.status == TaskStatus.DONE) TaskStatus.IN_PROGRESS else TaskStatus.TODO
                        onStatusChange(task.id, prev)
                    }) {
                        Text("←", color = SecondaryCoffee)
                    }
                }
                if (task.status != TaskStatus.DONE) {
                    TextButton(onClick = {
                        val next = if (task.status == TaskStatus.TODO) TaskStatus.IN_PROGRESS else TaskStatus.DONE
                        onStatusChange(task.id, next)
                    }) {
                        Text("→", color = SecondaryCoffee)
                    }
                }
            }
        }
    }
}

@Composable
fun AddBoardDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Board") },
        text = {
            TextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Board Name") }
            )
        },
        confirmButton = {
            Button(onClick = { if (name.isNotBlank()) onConfirm(name) }) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        containerColor = SurfaceDark
    )
}

@Composable
fun AddTaskDialog(onDismiss: () -> Unit, onConfirm: (String, String, TaskPriority) -> Unit) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(TaskPriority.MEDIUM) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Task") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
                TextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                Text("Priority", color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TaskPriority.entries.forEach { p ->
                        FilterChip(
                            selected = priority == p,
                            onClick = { priority = p },
                            label = { Text(p.name) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { if (title.isNotBlank()) onConfirm(title, desc, priority) }) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        containerColor = SurfaceDark
    )
}
