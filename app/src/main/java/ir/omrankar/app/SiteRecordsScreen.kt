package ir.omrankar.app

import android.content.Intent
import android.icu.util.Calendar
import android.icu.util.ULocale
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.omrankar.app.data.DailyReportEntity
import ir.omrankar.app.data.ProjectEntity
import ir.omrankar.app.data.QualityCheckEntity
import java.io.File
import java.util.UUID
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class CheckGroup(val title: String, val checks: List<Pair<String, String>>)

private val qualityGroups = listOf(
    CheckGroup("آرماتوربندی", listOf(
        "rebar_cover" to "کنترل پوشش بتن و اسپیسرها",
        "rebar_spacing" to "کنترل فاصله و آرایش میلگردها طبق نقشه",
        "rebar_lap" to "کنترل طول وصله و محل وصله‌ها طبق نقشه",
        "rebar_clean" to "پاکیزگی میلگردها و نبود گل‌ولای و آلودگی"
    )),
    CheckGroup("قالب‌بندی", listOf(
        "form_dimensions" to "کنترل ابعاد و تراز قالب",
        "form_support" to "کنترل مهاربندی و شمع‌بندی",
        "form_tightness" to "کنترل درزبندی و جلوگیری از نشت شیره بتن",
        "form_release" to "کنترل روغن قالب و پاکیزگی داخل قالب"
    )),
    CheckGroup("بتن‌ریزی", listOf(
        "concrete_docs" to "کنترل مشخصات و مدارک بتن تحویلی",
        "concrete_slump" to "ثبت نتیجه اسلامپ طبق طرح و دستورالعمل پروژه",
        "concrete_sampling" to "نمونه‌گیری و کدگذاری نمونه‌ها طبق برنامه کنترل",
        "concrete_vibration" to "کنترل تراکم و ویبره مناسب بتن",
        "concrete_curing" to "برنامه عمل‌آوری و محافظت از بتن"
    )),
    CheckGroup("نازک‌کاری", listOf(
        "finish_surface" to "کنترل آماده‌سازی و کیفیت سطح زیرکار",
        "finish_level" to "کنترل تراز، شاقول و ابعاد اجرا",
        "finish_material" to "کنترل نوع و مشخصات مصالح مصرفی",
        "finish_joints" to "کنترل بندها، درزها و جزئیات اتصال"
    ))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SiteRecordsScreen(
    projects: List<ProjectEntity>,
    reports: List<DailyReportEntity>,
    checks: List<QualityCheckEntity>,
    onAddReport: (DailyReportEntity) -> Unit,
    onDeleteReport: (DailyReportEntity) -> Unit,
    onSaveCheck: (QualityCheckEntity) -> Unit,
    onClearCheck: (Long, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var projectId by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(projects) {
        if (projects.none { it.id == projectId }) projectId = projects.firstOrNull()?.id
    }
    var projectMenu by remember { mutableStateOf(false) }
    var section by remember { mutableStateOf("گزارش روزانه") }
    var showAddReport by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<Pair<String, String>?>(null) }
    var noteText by remember { mutableStateOf("") }
    val projectReports = reports.filter { it.projectId == projectId }
    val projectChecks = checks.filter { it.projectId == projectId }
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("گزارش کارگاه و کنترل کیفیت", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("ثبت سوابق اجرایی و کنترل‌های کارگاهی به‌صورت آفلاین.")
        Box {
            OutlinedButton(onClick = { projectMenu = true }, modifier = Modifier.fillMaxWidth()) {
                Text(projects.firstOrNull { it.id == projectId }?.name ?: "انتخاب پروژه")
            }
            DropdownMenu(expanded = projectMenu, onDismissRequest = { projectMenu = false }) {
                projects.forEach { project ->
                    DropdownMenuItem(text = { Text(project.name) }, onClick = {
                        projectId = project.id
                        projectMenu = false
                    })
                }
            }
        }
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            listOf("گزارش روزانه", "کنترل کیفیت").forEachIndexed { index, label ->
                SegmentedButton(
                    selected = section == label,
                    onClick = { section = label },
                    shape = SegmentedButtonDefaults.itemShape(index, 2)
                ) { Text(label) }
            }
        }
        if (projectId == null) {
            Text("برای مشاهده و ثبت اطلاعات، ابتدا پروژه را انتخاب کنید.")
        } else if (section == "گزارش روزانه") {
            Button(onClick = { showAddReport = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("ثبت گزارش روزانه جدید")
            }
            if (projectReports.isEmpty()) {
                Text("برای این پروژه گزارشی ثبت نشده است.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(projectReports, key = { it.id }) { report ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text("گزارش ${report.reportDate}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { onDeleteReport(report) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "حذف گزارش")
                                    }
                                }
                                ReportLine("نیروی انسانی", report.workforce)
                                ReportLine("ماشین‌آلات", report.equipment)
                                ReportLine("آب‌وهوا", report.weather)
                                ReportLine("فعالیت‌ها", report.activities)
                                ReportLine("موانع و مشکلات", report.obstacles)
                                val photoCount = report.photoUris.lineSequence().count { it.isNotBlank() }
                                if (photoCount > 0) Text("پیوست عکس: $photoCount تصویر")
                            }
                        }
                    }
                }
            }
        } else {
            val approvedCount = projectChecks.count { it.isApproved }
            val totalCount = qualityGroups.sumOf { it.checks.size }
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("وضعیت چک‌لیست پروژه", fontWeight = FontWeight.Bold)
                    Text("$approvedCount از $totalCount مورد تأیید شده")
                    LinearProgressIndicator(
                        progress = { if (totalCount == 0) 0f else approvedCount.toFloat() / totalCount },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("تأیید هر مورد فقط پس از بازدید و کنترل واقعی انجام شود.", style = MaterialTheme.typography.bodySmall)
                }
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(qualityGroups, key = { it.title }) { group ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(group.title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            group.checks.forEach { (key, label) ->
                                val saved = projectChecks.firstOrNull { it.category == group.title && it.itemKey == key }
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = saved?.isApproved == true,
                                        onCheckedChange = { checked ->
                                            if (checked) onSaveCheck(QualityCheckEntity(
                                                projectId = projectId!!,
                                                category = group.title,
                                                itemKey = key,
                                                isApproved = true,
                                                note = saved?.note.orEmpty()
                                            )) else if (saved?.note.isNullOrBlank()) {
                                                onClearCheck(projectId!!, group.title, key)
                                            } else {
                                                onSaveCheck(saved!!.copy(isApproved = false))
                                            }
                                        }
                                    )
                                    Column(Modifier.weight(1f)) {
                                        Text(label, style = MaterialTheme.typography.bodyMedium)
                                        if (!saved?.note.isNullOrBlank()) {
                                            Text("یادداشت: ${saved?.note}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    TextButton(onClick = {
                                        noteText = saved?.note.orEmpty()
                                        editingNote = group.title to key
                                    }) { Text("یادداشت") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    editingNote?.let { (category, itemKey) ->
        AlertDialog(
            onDismissRequest = { editingNote = null },
            title = { Text("یادداشت کنترل کیفیت") },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("شرح ایراد، اقدام اصلاحی یا توضیح") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            },
            confirmButton = {
                Button(onClick = {
                    val previous = projectChecks.firstOrNull { it.category == category && it.itemKey == itemKey }
                    onSaveCheck(QualityCheckEntity(
                        projectId = projectId!!,
                        category = category,
                        itemKey = itemKey,
                        isApproved = previous?.isApproved ?: false,
                        note = noteText.trim()
                    ))
                    editingNote = null
                }) { Text("ذخیره یادداشت") }
            },
            dismissButton = { TextButton(onClick = { editingNote = null }) { Text("انصراف") } }
        )
    }
    if (showAddReport && projectId != null) {
        AddDailyReportDialog(
            onDismiss = { showAddReport = false },
            onSave = { report -> onAddReport(report.copy(projectId = projectId!!)); showAddReport = false }
        )
    }
}

@Composable
private fun ReportLine(label: String, value: String) {
    if (value.isNotBlank()) Text("$label: $value", style = MaterialTheme.typography.bodyMedium)
}

@Composable
private fun AddDailyReportDialog(
    onDismiss: () -> Unit,
    onSave: (DailyReportEntity) -> Unit
) {
    val context = LocalContext.current
    val today = remember { Calendar.getInstance(ULocale("fa_IR@calendar=persian")) }
    var reportDate by remember { mutableStateOf(String.format(Locale.US, "%04d/%02d/%02d", today.get(Calendar.YEAR), today.get(Calendar.MONTH) + 1, today.get(Calendar.DAY_OF_MONTH))) }
    var workforce by remember { mutableStateOf("") }
    var equipment by remember { mutableStateOf("") }
    var weather by remember { mutableStateOf("") }
    var activities by remember { mutableStateOf("") }
    var obstacles by remember { mutableStateOf("") }
    var photos by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var copyingPhotos by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(10)
    ) { uris ->
        if (uris.isNotEmpty()) {
            copyingPhotos = true
            scope.launch {
                val savedFiles = withContext(Dispatchers.IO) {
                    val folder = File(context.filesDir, "site_photos").apply { mkdirs() }
                    uris.take(10).mapNotNull { uri ->
                        try {
                            val destination = File(folder, "${UUID.randomUUID()}.jpg")
                            context.contentResolver.openInputStream(uri)?.use { input ->
                                destination.outputStream().use { output -> input.copyTo(output) }
                            } ?: return@mapNotNull null
                            Uri.fromFile(destination)
                        } catch (_: Exception) {
                            null
                        }
                    }
                }
                photos = savedFiles
                copyingPhotos = false
            }
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("گزارش روزانه کارگاه") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                OutlinedTextField(reportDate, { reportDate = it }, label = { Text("تاریخ گزارش (شمسی)") }, singleLine = true)
                OutlinedTextField(workforce, { workforce = it }, label = { Text("نیروی انسانی (تعداد و تخصص)") }, minLines = 2)
                OutlinedTextField(equipment, { equipment = it }, label = { Text("ماشین‌آلات و تجهیزات") }, minLines = 2)
                OutlinedTextField(weather, { weather = it }, label = { Text("وضعیت آب‌وهوا") }, singleLine = true)
                OutlinedTextField(activities, { activities = it }, label = { Text("فعالیت‌های انجام‌شده") }, minLines = 3)
                OutlinedTextField(obstacles, { obstacles = it }, label = { Text("موانع، توقف‌ها و توضیحات") }, minLines = 2)
                OutlinedButton(
                    onClick = { photoPicker.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    enabled = !copyingPhotos,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (copyingPhotos) "در حال ذخیره عکس‌ها..." else "افزودن عکس از کارگاه (${photos.size}/10)") }
                if (photos.isNotEmpty()) Text("تصاویر انتخاب‌شده به این گزارش پیوست می‌شوند.")
            }
        },
        confirmButton = {
            Button(
                enabled = !copyingPhotos && reportDate.isNotBlank() && (workforce.isNotBlank() || equipment.isNotBlank() || weather.isNotBlank() || activities.isNotBlank() || obstacles.isNotBlank() || photos.isNotEmpty()),
                onClick = {
                    onSave(DailyReportEntity(
                        projectId = 0,
                        reportDate = reportDate.trim(),
                        workforce = workforce.trim(),
                        equipment = equipment.trim(),
                        weather = weather.trim(),
                        activities = activities.trim(),
                        obstacles = obstacles.trim(),
                        photoUris = photos.joinToString("\n") { it.toString() }
                    ))
                }
            ) { Text("ذخیره گزارش") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}
