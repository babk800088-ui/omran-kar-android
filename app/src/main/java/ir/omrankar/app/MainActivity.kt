package ir.omrankar.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.omrankar.app.calculation.ConcreteCalculator
import ir.omrankar.app.data.OmranDatabase
import ir.omrankar.app.data.ProjectEntity
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = OmranDatabase.get(this).projectDao()
        setContent {
            CompositionRoot {
                OmranHome(
                    projectsFlow = dao.observeAll(),
                    onAddProject = { name, client, location ->
                        lifecycleScope.launch(Dispatchers.IO) {
                            dao.insert(ProjectEntity(name = name, client = client, location = location))
                        }
                    },
                    onDeleteProject = { project ->
                        kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                            dao.delete(project)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun CompositionRoot(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = lightColorScheme(
        primary = androidx.compose.ui.graphics.Color(0xFF174A63),
        secondary = androidx.compose.ui.graphics.Color(0xFFB87935),
        background = androidx.compose.ui.graphics.Color(0xFFF4F6F8),
        surface = androidx.compose.ui.graphics.Color.White
    )) {
        androidx.compose.runtime.CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                content()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OmranHome(
    projectsFlow: kotlinx.coroutines.flow.Flow<List<ProjectEntity>>,
    onAddProject: (String, String, String) -> Unit,
    onDeleteProject: (ProjectEntity) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    val projects by projectsFlow.collectAsState(initial = emptyList())
    var showAdd by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("عمران‌کار حرفه‌ای", fontWeight = FontWeight.Bold)
                        Text("دستیار اجرایی و محاسباتی ساختمان", fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(onClick = { showAdd = true }) {
                    Icon(Icons.Default.Add, contentDescription = "افزودن پروژه")
                }
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Domain, contentDescription = null) },
                    label = { Text("پروژه‌ها") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Calculate, contentDescription = null) },
                    label = { Text("محاسبات") }
                )
            }
        }
    ) { padding ->
        if (selectedTab == 0) {
            ProjectsScreen(projects, onDeleteProject, Modifier.padding(padding))
        } else {
            ConcreteScreen(Modifier.padding(padding))
        }
    }

    if (showAdd) {
        AddProjectDialog(
            onDismiss = { showAdd = false },
            onSave = { name, client, location ->
                onAddProject(name, client, location)
                showAdd = false
            }
        )
    }
}

@Composable
private fun ProjectsScreen(
    projects: List<ProjectEntity>,
    onDelete: (ProjectEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize().padding(16.dp)) {
        Text("پروژه‌های من", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("اطلاعات پروژه‌ها روی همین دستگاه ذخیره می‌شود.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        if (projects.isEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Domain, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("هنوز پروژه‌ای ثبت نشده است.", fontWeight = FontWeight.SemiBold)
                    Text("با دکمه + اولین پروژه را ایجاد کنید.")
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(projects, key = { it.id }) { project ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(project.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            if (project.client.isNotBlank()) Text("کارفرما: ${project.client}")
                            if (project.location.isNotBlank()) Text("موقعیت: ${project.location}")
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                androidx.compose.material3.TextButton(onClick = { onDelete(project) }) {
                                    Text("حذف پروژه")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddProjectDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var client by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("پروژه جدید") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("نام پروژه *") }, singleLine = true)
                OutlinedTextField(client, { client = it }, label = { Text("کارفرما") }, singleLine = true)
                OutlinedTextField(location, { location = it }, label = { Text("محل پروژه") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = { if (name.isNotBlank()) onSave(name.trim(), client.trim(), location.trim()) },
                enabled = name.isNotBlank()) { Text("ذخیره") }
        },
        dismissButton = { androidx.compose.material3.TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

@Composable
private fun ConcreteScreen(modifier: Modifier = Modifier) {
    var length by remember { mutableStateOf("5") }
    var width by remember { mutableStateOf("2") }
    var height by remember { mutableStateOf("0.2") }
    var error by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<Double?>(null) }

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("محاسبه حجم بتن", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("حجم عضو مستطیلی؛ تمام ابعاد را بر حسب متر وارد کنید.")
        DimensionField("طول (متر)", length) { length = it; result = null; error = null }
        DimensionField("عرض (متر)", width) { width = it; result = null; error = null }
        DimensionField("ارتفاع / ضخامت (متر)", height) { height = it; result = null; error = null }
        Button(onClick = {
            try {
                val parsed = listOf(length, width, height).map { it.trim().replace(',', '.').toDouble() }
                result = ConcreteCalculator.rectangularVolume(parsed[0], parsed[1], parsed[2]).volumeCubicMeters
                error = null
            } catch (e: Exception) {
                result = null
                error = e.message ?: "مقادیر واردشده معتبر نیستند."
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("محاسبه حجم") }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        result?.let {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("حجم محاسبه‌شده", fontWeight = FontWeight.SemiBold)
                    Text(String.format(Locale.US, "%.4f مترمکعب", it),
                        style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("فرمول: طول × عرض × ارتفاع")
                }
            }
        }
        Text("توجه: این ابزار برای برآورد حجم هندسی عضو مستطیلی است؛ پرت، بازشوها و جزئیات اجرایی باید جداگانه لحاظ شوند.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DimensionField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    )
}
