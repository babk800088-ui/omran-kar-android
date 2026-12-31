package ir.omrankar.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.lifecycleScope
import androidx.room.withTransaction
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.omrankar.app.calculation.ConcreteCalculator
import ir.omrankar.app.data.CalculationDao
import ir.omrankar.app.data.CalculationEntity
import ir.omrankar.app.data.OmranDatabase
import ir.omrankar.app.data.ProjectEntity
import ir.omrankar.app.data.WorkItemEntity
import ir.omrankar.app.data.WorkMeasurementEntity
import ir.omrankar.app.data.DailyReportEntity
import ir.omrankar.app.data.QualityCheckEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = OmranDatabase.get(this)
        val projectDao = db.projectDao()
        val calculationDao = db.calculationDao()
        val workItemDao = db.workItemDao()
        val workMeasurementDao = db.workMeasurementDao()
        val dailyReportDao = db.dailyReportDao()
        val qualityCheckDao = db.qualityCheckDao()
        setContent {
            CompositionRoot {
                OmranHome(
                    projectsFlow = projectDao.observeAll(),
                    calculationsFlow = calculationDao.observeAll(),
                    workItemsFlow = workItemDao.observeAll(),
                    measurementsFlow = workMeasurementDao.observeAll(),
                    dailyReportsFlow = dailyReportDao.observeAll(),
                    qualityChecksFlow = qualityCheckDao.observeAll(),
                    onAddProject = { name, client, location ->
                        lifecycleScope.launch(Dispatchers.IO) {
                            projectDao.insert(ProjectEntity(name = name, client = client, location = location))
                        }
                    },
                    onDeleteProject = { project ->
                        lifecycleScope.launch(Dispatchers.IO) {
                            db.withTransaction {
                                workMeasurementDao.deleteForProject(project.id)
                                workItemDao.deleteForProject(project.id)
                                calculationDao.deleteForProject(project.id)
                                dailyReportDao.deleteForProject(project.id)
                                qualityCheckDao.deleteForProject(project.id)
                                projectDao.delete(project)
                            }
                        }
                    },
                    onSaveCalculation = { item ->
                        lifecycleScope.launch(Dispatchers.IO) { calculationDao.insert(item) }
                    },
                    onDeleteCalculation = { item ->
                        lifecycleScope.launch(Dispatchers.IO) { calculationDao.delete(item) }
                    },
                    onAddWorkItem = { item -> lifecycleScope.launch(Dispatchers.IO) { workItemDao.insert(item) } },
                    onDeleteWorkItem = { item -> lifecycleScope.launch(Dispatchers.IO) { workItemDao.delete(item) } },
                    onUpdateWorkItem = { item -> lifecycleScope.launch(Dispatchers.IO) { workItemDao.update(item) } },
                    onAddMeasurement = { measurement -> lifecycleScope.launch(Dispatchers.IO) {
                        workMeasurementDao.insert(measurement)
                        workItemDao.getById(measurement.workItemId)?.let { item ->
                            workItemDao.update(item.copy(executedQuantity = workMeasurementDao.totalQuantity(item.id)))
                        }
                    } },
                    onAddDailyReport = { report -> lifecycleScope.launch(Dispatchers.IO) { dailyReportDao.insert(report) } },
                    onDeleteDailyReport = { report -> lifecycleScope.launch(Dispatchers.IO) { dailyReportDao.delete(report) } },
                    onSaveQualityCheck = { check -> lifecycleScope.launch(Dispatchers.IO) { qualityCheckDao.save(check) } },
                    onClearQualityCheck = { projectId, category, itemKey -> lifecycleScope.launch(Dispatchers.IO) { qualityCheckDao.clear(projectId, category, itemKey) } },
                    onDeleteMeasurement = { measurement -> lifecycleScope.launch(Dispatchers.IO) {
                        workMeasurementDao.delete(measurement)
                        workItemDao.getById(measurement.workItemId)?.let { item ->
                            workItemDao.update(item.copy(executedQuantity = workMeasurementDao.totalQuantity(item.id)))
                        }
                    } }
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
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { content() }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OmranHome(
    projectsFlow: Flow<List<ProjectEntity>>,
    calculationsFlow: Flow<List<CalculationEntity>>,
    workItemsFlow: Flow<List<WorkItemEntity>>,
    measurementsFlow: Flow<List<WorkMeasurementEntity>>,
    dailyReportsFlow: Flow<List<DailyReportEntity>>,
    qualityChecksFlow: Flow<List<QualityCheckEntity>>,
    onAddProject: (String, String, String) -> Unit,
    onDeleteProject: (ProjectEntity) -> Unit,
    onSaveCalculation: (CalculationEntity) -> Unit,
    onDeleteCalculation: (CalculationEntity) -> Unit,
    onAddWorkItem: (WorkItemEntity) -> Unit,
    onDeleteWorkItem: (WorkItemEntity) -> Unit,
    onUpdateWorkItem: (WorkItemEntity) -> Unit,
    onAddMeasurement: (WorkMeasurementEntity) -> Unit,
    onDeleteMeasurement: (WorkMeasurementEntity) -> Unit,
    onAddDailyReport: (DailyReportEntity) -> Unit,
    onDeleteDailyReport: (DailyReportEntity) -> Unit,
    onSaveQualityCheck: (QualityCheckEntity) -> Unit,
    onClearQualityCheck: (Long, String, String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val projects by projectsFlow.collectAsState(initial = emptyList())
    val calculations by calculationsFlow.collectAsState(initial = emptyList())
    val workItems by workItemsFlow.collectAsState(initial = emptyList())
    val measurements by measurementsFlow.collectAsState(initial = emptyList())
    val dailyReports by dailyReportsFlow.collectAsState(initial = emptyList())
    val qualityChecks by qualityChecksFlow.collectAsState(initial = emptyList())
    var showAdd by remember { mutableStateOf(false) }
    Scaffold(
        topBar = {
            TopAppBar(title = {
                Column {
                    Text("عمران‌کار حرفه‌ای", fontWeight = FontWeight.Bold)
                    Text("دستیار اجرایی و محاسباتی ساختمان", fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            })
        },
        floatingActionButton = {
            if (selectedTab == 0) FloatingActionButton(onClick = { showAdd = true }) {
                Icon(Icons.Default.Add, contentDescription = "افزودن پروژه")
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(selectedTab == 0, { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Domain, null) }, label = { Text("پروژه‌ها") })
                NavigationBarItem(selectedTab == 1, { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Calculate, null) }, label = { Text("متره و محاسبات") })
                NavigationBarItem(selectedTab == 2, { selectedTab = 2 }, icon = { Icon(Icons.Default.Assignment, null) }, label = { Text("دفتر فنی") })
                NavigationBarItem(selectedTab == 3, { selectedTab = 3 }, icon = { Icon(Icons.Default.EventNote, null) }, label = { Text("کارگاه") })
            }
        }
    ) { padding ->
        if (selectedTab == 0) ProjectsScreen(projects, onDeleteProject, Modifier.padding(padding))
        else if (selectedTab == 1) QuantityScreen(projects, calculations, onSaveCalculation, onDeleteCalculation, Modifier.padding(padding))
        else if (selectedTab == 2) WorkItemsScreen(projects, workItems, measurements, onAddWorkItem, onDeleteWorkItem, onUpdateWorkItem, onAddMeasurement, onDeleteMeasurement, Modifier.padding(padding))
        else SiteRecordsScreen(projects, dailyReports, qualityChecks, onAddDailyReport, onDeleteDailyReport, onSaveQualityCheck, onClearQualityCheck, Modifier.padding(padding))
    }
    if (showAdd) AddProjectDialog(
        onDismiss = { showAdd = false },
        onSave = { name, client, location -> onAddProject(name, client, location); showAdd = false }
    )
}

@Composable
private fun ProjectsScreen(
    projects: List<ProjectEntity>,
    onDelete: (ProjectEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingDelete by remember { mutableStateOf<ProjectEntity?>(null) }
    Column(modifier.fillMaxSize().padding(16.dp)) {
        Text("پروژه‌های من", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("اطلاعات پروژه‌ها به‌صورت آفلاین روی دستگاه ذخیره می‌شود.",
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        if (projects.isEmpty()) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Domain, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("هنوز پروژه‌ای ثبت نشده است.", fontWeight = FontWeight.SemiBold)
                    Text("با دکمه + اولین پروژه را ایجاد کنید.")
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(projects, key = { it.id }) { project ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(project.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            if (project.client.isNotBlank()) Text("کارفرما: ${project.client}")
                            if (project.location.isNotBlank()) Text("موقعیت: ${project.location}")
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(onClick = { pendingDelete = project }) { Text("حذف پروژه") }
                            }
                        }
                    }
                }
            }
        }
    }
    pendingDelete?.let { project ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("حذف پروژه") },
            text = { Text("با حذف «${project.name}»، سوابق متره، محاسبات، گزارش‌های کارگاه و کنترل کیفیت همین پروژه نیز حذف می‌شوند. این کار قابل بازگشت نیست.") },
            confirmButton = {
                Button(onClick = { onDelete(project); pendingDelete = null }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                    Text("حذف همه سوابق")
                }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("انصراف") } }
        )
    }
}

@Composable
private fun AddProjectDialog(onDismiss: () -> Unit, onSave: (String, String, String) -> Unit) {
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
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

private val calculatorNames = listOf("بتن", "خاک‌برداری", "دیوارچینی", "کاشی و سرامیک", "رنگ", "وزن میلگرد", "قالب‌بندی تیر", "قالب‌بندی ستون", "قالب‌بندی دیوار", "قالب‌بندی دال", "بلوک‌چینی", "گچ‌وخاک")

@Composable
private fun QuantityScreen(
    projects: List<ProjectEntity>,
    history: List<CalculationEntity>,
    onSave: (CalculationEntity) -> Unit,
    onDelete: (CalculationEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedProjectId by remember { mutableStateOf<Long?>(null) }
    var projectMenuOpen by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf(calculatorNames[0]) }
    var menuOpen by remember { mutableStateOf(false) }
    var a by remember { mutableStateOf("5") }
    var b by remember { mutableStateOf("2") }
    var c by remember { mutableStateOf("0.2") }
    var d by remember { mutableStateOf("0.4") }
    var error by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<CalculationEntity?>(null) }
    var includeSoffit by remember { mutableStateOf(true) }
    var includeSlabEdges by remember { mutableStateOf(false) }

    val fields = when (selected) {
        "بتن" -> listOf("طول (متر)", "عرض (متر)", "ارتفاع / ضخامت (متر)")
        "خاک‌برداری" -> listOf("طول گود (متر)", "عرض گود (متر)", "عمق (متر)")
        "دیوارچینی" -> listOf("طول دیوار (متر)", "ارتفاع دیوار (متر)", "مجموع مساحت بازشوها (مترمربع)")
        "کاشی و سرامیک" -> listOf("مساحت خالص (مترمربع)", "درصد پرت")
        "رنگ" -> listOf("مساحت (مترمربع)", "تعداد دست رنگ", "پوشش هر لیتر (مترمربع)")
        "وزن میلگرد" -> listOf("قطر میلگرد (میلی‌متر)", "طول هر شاخه (متر)", "تعداد شاخه")
        "قالب‌بندی تیر" -> listOf("طول تیر (متر)", "عرض تیر (متر)", "ارتفاع جان تیر (متر)")
        "قالب‌بندی ستون" -> listOf("عرض ستون (متر)", "عمق ستون (متر)", "ارتفاع ستون (متر)")
        "قالب‌بندی دیوار" -> listOf("طول دیوار (متر)", "ارتفاع دیوار (متر)", "تعداد وجوه قالب‌بندی (۱ یا ۲)")
        "قالب‌بندی دال" -> listOf("طول دال (متر)", "عرض دال (متر)", "ضخامت دال (متر؛ فقط با لبه‌ها)")
        "بلوک‌چینی" -> listOf("طول دیوار (متر)", "ارتفاع دیوار (متر)", "مجموع بازشوها (مترمربع)", "مساحت نمای بلوک (مترمربع)")
        "گچ‌وخاک" -> listOf("مساحت سطح (مترمربع)", "ضخامت متوسط (میلی‌متر)", "درصد پرت")
        else -> emptyList()
    }
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("متره و محاسبات", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("نوع محاسبه را انتخاب کنید. همه ابعاد بر حسب واحد درج‌شده وارد شوند.")
        Box {
            OutlinedButton(onClick = { projectMenuOpen = true }, modifier = Modifier.fillMaxWidth()) {
                val projectLabel = projects.firstOrNull { it.id == selectedProjectId }?.name ?: "بدون اتصال به پروژه"
                Text("پروژه: $projectLabel")
            }
            DropdownMenu(expanded = projectMenuOpen, onDismissRequest = { projectMenuOpen = false }) {
                DropdownMenuItem(text = { Text("بدون اتصال به پروژه") }, onClick = {
                    selectedProjectId = null
                    projectMenuOpen = false
                })
                projects.forEach { project ->
                    DropdownMenuItem(text = { Text(project.name) }, onClick = {
                        selectedProjectId = project.id
                        projectMenuOpen = false
                    })
                }
            }
        }
        Box {
            OutlinedButton(onClick = { menuOpen = true }, modifier = Modifier.fillMaxWidth()) {
                Text("نوع محاسبه: $selected")
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                calculatorNames.forEach { name ->
                    DropdownMenuItem(text = { Text(name) }, onClick = {
                        selected = name; menuOpen = false; result = null; error = null
                        a = if (name == "کاشی و سرامیک") "20" else "5"
                        b = if (name == "کاشی و سرامیک") "10" else "2"
                        d = if (name == "بلوک‌چینی") "0.08" else "0.4"
                        c = when (name) { "بتن" -> "0.2"; "بلوک‌چینی" -> "0"; "گچ‌وخاک" -> "15"; "رنگ" -> "2"; "وزن میلگرد" -> "10"; "قالب‌بندی تیر" -> "0.6"; "قالب‌بندی ستون" -> "3"; "قالب‌بندی دیوار" -> "2"; "قالب‌بندی دال" -> "0.15"; "خاک‌برداری" -> "2"; else -> "0" }
                    })
                }
            }
        }
        DimensionField(fields[0], a) { a = it; result = null; error = null }
        DimensionField(fields[1], b) { b = it; result = null; error = null }
        if (fields.size > 2) DimensionField(fields[2], c) { c = it; result = null; error = null }
        if (fields.size > 3) DimensionField(fields[3], d) { d = it; result = null; error = null }
        if (selected == "قالب‌بندی تیر") {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Checkbox(checked = includeSoffit, onCheckedChange = { includeSoffit = it; result = null })
                Text("محاسبه قالب کف تیر")
            }
        }
        if (selected == "قالب‌بندی دال") {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Checkbox(checked = includeSlabEdges, onCheckedChange = { includeSlabEdges = it; result = null })
                Text("افزودن قالب لبه‌های دال")
            }
        }
        Button(onClick = {
            try {
                fun number(value: String) = value.trim().replace(',', '.').toDouble()
                val x = number(a); val y = number(b); val z = if (fields.size > 2) number(c) else 0.0; val w = if (fields.size > 3) number(d) else 0.0
                val calc = when (selected) {
                    "بتن" -> {
                        val r = ConcreteCalculator.rectangularVolume(x, y, z)
                        CalculationEntity(title = "حجم بتن", formula = r.formula, resultValue = r.volumeCubicMeters, unit = "مترمکعب")
                    }
                    "خاک‌برداری" -> {
                        val r = ConcreteCalculator.excavationVolume(x, y, z)
                        CalculationEntity(title = "حجم خاک‌برداری", formula = r.formula, resultValue = r.volumeCubicMeters, unit = "مترمکعب")
                    }
                    "دیوارچینی" -> {
                        val r = ConcreteCalculator.netWallArea(x, y, z)
                        CalculationEntity(title = "مساحت خالص دیوار", formula = r.formula, resultValue = r.areaSquareMeters, unit = "مترمربع")
                    }
                    "کاشی و سرامیک" -> {
                        val r = ConcreteCalculator.tileOrderArea(x, y)
                        CalculationEntity(title = "مقدار سفارش کاشی با پرت", formula = r.formula, resultValue = r.quantity, unit = r.unit)
                    }
                    "رنگ" -> {
                        val r = ConcreteCalculator.paintLiters(x, y, z)
                        CalculationEntity(title = "مقدار رنگ موردنیاز", formula = r.formula, resultValue = r.quantity, unit = r.unit)
                    }
                    "وزن میلگرد" -> {
                        val r = ConcreteCalculator.rebarWeight(x, y, z)
                        CalculationEntity(title = "وزن تقریبی میلگرد", formula = r.formula, resultValue = r.quantity, unit = r.unit)
                    }
                    "قالب‌بندی تیر" -> {
                        val r = ConcreteCalculator.beamFormworkArea(x, y, z, includeSoffit)
                        CalculationEntity(title = "قالب‌بندی تیر", formula = r.formula, resultValue = r.areaSquareMeters, unit = "مترمربع")
                    }
                    "قالب‌بندی ستون" -> {
                        val r = ConcreteCalculator.columnFormworkArea(x, y, z)
                        CalculationEntity(title = "قالب‌بندی ستون", formula = r.formula, resultValue = r.areaSquareMeters, unit = "مترمربع")
                    }
                    "قالب‌بندی دیوار" -> {
                        val r = ConcreteCalculator.wallFormworkArea(x, y, z)
                        CalculationEntity(title = "قالب‌بندی دیوار", formula = r.formula, resultValue = r.areaSquareMeters, unit = "مترمربع")
                    }
                    "قالب‌بندی دال" -> {
                        val r = ConcreteCalculator.slabFormworkArea(x, y, z, includeSlabEdges)
                        CalculationEntity(title = "قالب‌بندی دال", formula = r.formula, resultValue = r.areaSquareMeters, unit = "مترمربع")
                    }
                    "بلوک‌چینی" -> {
                        val r = ConcreteCalculator.blockCount(x, y, z, w)
                        CalculationEntity(title = "تعداد بلوک موردنیاز", formula = r.formula, resultValue = r.quantity, unit = r.unit)
                    }
                    "گچ‌وخاک" -> {
                        val r = ConcreteCalculator.plasterVolume(x, y, z)
                        CalculationEntity(title = "حجم گچ‌وخاک", formula = r.formula, resultValue = r.quantity, unit = r.unit)
                    }
                    else -> error("نوع محاسبه ناشناخته است.")
                }
                result = calc
                error = null
            } catch (e: Exception) {
                result = null
                error = e.message ?: "مقادیر واردشده معتبر نیستند."
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("محاسبه") }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        result?.let { item ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(item.title, fontWeight = FontWeight.SemiBold)
                    Text(String.format(Locale.US, "%.3f %s", item.resultValue, item.unit),
                        style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("فرمول: ${item.formula}")
                    Button(onClick = { onSave(item.copy(projectId = selectedProjectId)); result = null }, modifier = Modifier.fillMaxWidth()) {
                        Text("ذخیره در سوابق محاسبات")
                    }
                }
            }
        }
        Text("سوابق ذخیره‌شده", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        if (history.isEmpty()) Text("هنوز محاسبه‌ای ذخیره نشده است.")
        history.take(30).forEach { item ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(item.title, fontWeight = FontWeight.SemiBold)
                        item.projectId?.let { projectId ->
                            projects.firstOrNull { it.id == projectId }?.let { Text("پروژه: ${it.name}", style = MaterialTheme.typography.bodySmall) }
                        }
                        Text(String.format(Locale.US, "%.3f %s", item.resultValue, item.unit))
                        Text(item.formula, style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = { onDelete(item) }) { Text("حذف") }
                }
            }
        }
        Text("نتایج، برآورد هندسی/مقداری هستند و باید با نقشه‌ها، مشخصات مصالح و شرایط واقعی پروژه کنترل شوند.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DimensionField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(value, onValueChange, label = { Text(label) }, modifier = Modifier.fillMaxWidth(),
        singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
}
