package ir.omrankar.app

import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.text.StaticLayout
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ir.omrankar.app.data.ProjectEntity
import ir.omrankar.app.data.WorkItemEntity
import ir.omrankar.app.data.WorkMeasurementEntity
import java.util.Locale

@Composable
fun WorkItemsScreen(
    projects: List<ProjectEntity>,
    items: List<WorkItemEntity>,
    measurements: List<WorkMeasurementEntity>,
    onAdd: (WorkItemEntity) -> Unit,
    onDelete: (WorkItemEntity) -> Unit,
    onUpdate: (WorkItemEntity) -> Unit,
    onAddMeasurement: (WorkMeasurementEntity) -> Unit,
    onDeleteMeasurement: (WorkMeasurementEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var projectId by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(projects) {
        if (projects.none { it.id == projectId }) projectId = projects.firstOrNull()?.id
    }
    var projectMenu by remember { mutableStateOf(false) }
    var showAdd by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<WorkItemEntity?>(null) }
    var measuringItem by remember { mutableStateOf<WorkItemEntity?>(null) }
    var showReport by remember { mutableStateOf(false) }
    val projectItems = items.filter { it.projectId == projectId }
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("دفتر فنی و ریزمتره", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("مقادیر برآوردی و اجراشده و هزینه هر ردیف را برای هر پروژه مقایسه کنید.")
        Box {
            OutlinedButton(onClick = { projectMenu = true }, modifier = Modifier.fillMaxWidth()) {
                Text(projects.firstOrNull { it.id == projectId }?.name ?: "انتخاب پروژه")
            }
            DropdownMenu(expanded = projectMenu, onDismissRequest = { projectMenu = false }) {
                projects.forEach { project ->
                    DropdownMenuItem(text = { Text(project.name) }, onClick = { projectId = project.id; projectMenu = false })
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { showAdd = true }, enabled = projectId != null, modifier = Modifier.weight(1f)) {
            Icon(Icons.Default.Add, null)
            Spacer(Modifier.width(6.dp))
            Text("افزودن ردیف کاری")
            }
            OutlinedButton(onClick = { showReport = true }, enabled = projectId != null && projectItems.isNotEmpty(), modifier = Modifier.weight(1f)) { Text("پیش‌نویس صورت‌وضعیت") }
        }
        if (projectId != null && projectItems.isNotEmpty()) {
            val estimatedTotal = projectItems.sumOf { it.estimatedCost }
            val executedTotal = projectItems.sumOf { it.executedCost }
            val financialDifference = projectItems.sumOf { it.quantityDifference * it.unitPrice }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("خلاصه مالی پروژه", fontWeight = FontWeight.Bold)
                    Text("جمع برآورد: ${String.format(Locale.US, "%,.0f", estimatedTotal)} ریال")
                    Text("ارزش کارکرد ثبت‌شده: ${String.format(Locale.US, "%,.0f", executedTotal)} ریال")
                    Text("اختلاف مالی اجرا با برآورد: ${String.format(Locale.US, "%+,.0f", financialDifference)} ریال", fontWeight = FontWeight.SemiBold)
                    Text("این جمع بر اساس بهای واحد واردشده در هر ردیف است.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        if (projectId == null) {
            Text("ابتدا یک پروژه انتخاب کنید. ردیف‌های دفتر فنی به پروژه متصل می‌شوند.")
        } else if (projectItems.isEmpty()) {
            Text("برای این پروژه هنوز ردیف کاری ثبت نشده است.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(projectItems, key = { it.id }) { item ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(item.sectionName, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(item.title, fontWeight = FontWeight.Bold)
                            Text("برآورد: ${String.format(Locale.US, "%.2f", item.estimatedQuantity)} ${item.unit}")
                            Text("اجراشده: ${String.format(Locale.US, "%.2f", item.executedQuantity)} ${item.unit}")
                            Text("اختلاف اجرا و برآورد: ${String.format(Locale.US, "%+.2f", item.quantityDifference)} ${item.unit}")
                            Text("هزینه برآوردی: ${String.format(Locale.US, "%,.0f", item.estimatedCost)} ریال")
                            Text("هزینه بر اساس مقدار اجرا: ${String.format(Locale.US, "%,.0f", item.executedCost)} ریال")
                            val itemMeasurements = measurements.filter { it.workItemId == item.id }
                            if (itemMeasurements.isNotEmpty()) {
                                Divider()
                                Text("ریز‌متره ثبت‌شده (${itemMeasurements.size} بخش)", fontWeight = FontWeight.SemiBold)
                                itemMeasurements.forEach { measurement ->
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column(Modifier.weight(1f)) {
                                            Text(measurement.description, style = MaterialTheme.typography.bodySmall)
                                            Text("${measurement.method}: ${String.format(Locale.US, "%.3f", measurement.quantity)} ${item.unit}", style = MaterialTheme.typography.bodySmall)
                                        }
                                        TextButton(onClick = { onDeleteMeasurement(measurement) }) { Text("حذف") }
                                    }
                                }
                            }
                            if (item.notes.isNotBlank()) Text("یادداشت: ${item.notes}", style = MaterialTheme.typography.bodySmall)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(onClick = { measuringItem = item }) { Text("ثبت ریزمتره") }
                                TextButton(onClick = { editingItem = item }) { Text("ویرایش") }
                                TextButton(onClick = { onDelete(item) }) { Text("حذف") }
                            }
                        }
                    }
                }
            }
        }
    }

    editingItem?.let { item ->
        EditWorkItemDialog(
            item = item,
            onDismiss = { editingItem = null },
            onSave = { updated -> onUpdate(updated); editingItem = null }
        )
    }
    measuringItem?.let { item ->
        AddMeasurementDialog(
            item = item,
            onDismiss = { measuringItem = null },
            onSave = { measurement -> onAddMeasurement(measurement); measuringItem = null }
        )
    }
    if (showReport && projectId != null) {
        ReportDraftDialog(
            projectName = projects.firstOrNull { it.id == projectId }?.name ?: "پروژه",
            items = projectItems,
            onDismiss = { showReport = false }
        )
    }
    if (showAdd && projectId != null) AddWorkItemDialog(
        onDismiss = { showAdd = false },
        onSave = { title, unit, section, estimated, executed, price, notes ->
            onAdd(WorkItemEntity(projectId = projectId!!, title = title, unit = unit, sectionName = section,
                estimatedQuantity = estimated, executedQuantity = executed, unitPrice = price, notes = notes))
            showAdd = false
        }
    )
}


@Composable
private fun EditWorkItemDialog(
    item: WorkItemEntity,
    onDismiss: () -> Unit,
    onSave: (WorkItemEntity) -> Unit
) {
    var title by remember { mutableStateOf(item.title) }
    var unit by remember { mutableStateOf(item.unit) }
    var section by remember { mutableStateOf(item.sectionName) }
    var estimated by remember { mutableStateOf(item.estimatedQuantity.toString()) }
    var executed by remember { mutableStateOf(item.executedQuantity.toString()) }
    var price by remember { mutableStateOf(item.unitPrice.toString()) }
    var notes by remember { mutableStateOf(item.notes) }
    fun parsed(value: String): Double? = value.trim().replace(',', '.').toDoubleOrNull()
    val estimateValue = parsed(estimated)
    val executedValue = parsed(executed)
    val priceValue = parsed(price)
    val valid = title.isNotBlank() && unit.isNotBlank() &&
        estimateValue != null && estimateValue >= 0.0 && estimateValue.isFinite() &&
        executedValue != null && executedValue >= 0.0 && executedValue.isFinite() &&
        priceValue != null && priceValue >= 0.0 && priceValue.isFinite()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ویرایش ردیف دفتر فنی") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("شرح آیتم کاری") }, singleLine = true)
                OutlinedTextField(unit, { unit = it }, label = { Text("واحد") }, singleLine = true)
                OutlinedTextField(section, { section = it }, label = { Text("فصل کاری (مثلاً بتن، آرماتور، نازک‌کاری)") }, singleLine = true)
                OutlinedTextField(estimated, { estimated = it }, label = { Text("مقدار برآوردی") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(executed, { executed = it }, label = { Text("مقدار اجراشده") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(price, { price = it }, label = { Text("بهای واحد (ریال)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(notes, { notes = it }, label = { Text("یادداشت") })
            }
        },
        confirmButton = {
            Button(enabled = valid, onClick = {
                onSave(item.copy(title = title.trim(), unit = unit.trim(), sectionName = section.trim(), estimatedQuantity = estimateValue!!,
                    executedQuantity = executedValue!!, unitPrice = priceValue!!, notes = notes.trim()))
            }) { Text("ذخیره تغییرات") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}
@Composable
private fun AddWorkItemDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, Double, Double, Double, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("مترمربع") }
    var section by remember { mutableStateOf("نازک‌کاری") }
    var estimated by remember { mutableStateOf("") }
    var executed by remember { mutableStateOf("0") }
    var price by remember { mutableStateOf("0") }
    var notes by remember { mutableStateOf("") }
    fun parsed(value: String): Double? = value.trim().replace(',', '.').toDoubleOrNull()
    val estimateValue = parsed(estimated)
    val executedValue = parsed(executed)
    val priceValue = parsed(price)
    val valid = title.isNotBlank() && unit.isNotBlank() &&
        estimateValue != null && estimateValue >= 0.0 && estimateValue.isFinite() &&
        executedValue != null && executedValue >= 0.0 && executedValue.isFinite() &&
        priceValue != null && priceValue >= 0.0 && priceValue.isFinite()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ردیف جدید دفتر فنی") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("شرح آیتم کاری") }, singleLine = true)
                OutlinedTextField(unit, { unit = it }, label = { Text("واحد (مترمربع، مترمکعب، عدد...)") }, singleLine = true)
                OutlinedTextField(section, { section = it }, label = { Text("فصل کاری (بتن، آرماتور، قالب، نازک‌کاری...)") }, singleLine = true)
                OutlinedTextField(estimated, { estimated = it }, label = { Text("مقدار برآوردی") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(executed, { executed = it }, label = { Text("مقدار اجراشده") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(price, { price = it }, label = { Text("بهای واحد (ریال)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(notes, { notes = it }, label = { Text("یادداشت") })
            }
        },
        confirmButton = {
            Button(enabled = valid, onClick = {
                onSave(title.trim(), unit.trim(), section.trim(), estimateValue!!, executedValue!!, priceValue!!, notes.trim())
            }) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}
@Composable
private fun AddMeasurementDialog(
    item: WorkItemEntity,
    onDismiss: () -> Unit,
    onSave: (WorkMeasurementEntity) -> Unit
) {
    var description by remember { mutableStateOf("") }
    var method by remember { mutableStateOf("مساحت") }
    var length by remember { mutableStateOf("1") }
    var width by remember { mutableStateOf("1") }
    var height by remember { mutableStateOf("1") }
    var count by remember { mutableStateOf("1") }
    val methods = listOf("مساحت", "حجم", "طول", "تعداد")
    fun parse(value: String) = value.trim().replace(',', '.').toDoubleOrNull()
    val l = parse(length); val w = parse(width); val h = parse(height); val n = parse(count)
    val quantity = when (method) {
        "مساحت" -> if (l != null && w != null && n != null) l * w * n else null
        "حجم" -> if (l != null && w != null && h != null && n != null) l * w * h * n else null
        "طول" -> if (l != null && n != null) l * n else null
        else -> n
    }
    val valid = description.isNotBlank() && quantity != null && quantity > 0.0 && quantity.isFinite() &&
        listOfNotNull(l, w, h, n).all { it >= 0.0 && it.isFinite() }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ثبت ریزمتره: ${item.title}") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                OutlinedTextField(description, { description = it }, label = { Text("شرح محل / بخش اندازه‌گیری") }, singleLine = true)
                Text("روش محاسبه")
                methods.forEach { option ->
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        RadioButton(selected = method == option, onClick = { method = option })
                        Text(option)
                    }
                }
                OutlinedTextField(length, { length = it }, label = { Text("طول (متر)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                if (method == "مساحت" || method == "حجم") OutlinedTextField(width, { width = it }, label = { Text("عرض (متر)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                if (method == "حجم") OutlinedTextField(height, { height = it }, label = { Text("ارتفاع / ضخامت (متر)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(count, { count = it }, label = { Text("تعداد تکرار") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                if (quantity != null && quantity.isFinite()) Text("مقدار این بخش: ${String.format(Locale.US, "%.3f", quantity)} ${item.unit}", fontWeight = FontWeight.Bold)
            }
        },
        confirmButton = {
            Button(enabled = valid, onClick = {
                onSave(WorkMeasurementEntity(workItemId = item.id, description = description.trim(), method = method,
                    length = l ?: 0.0, width = w ?: 0.0, height = h ?: 0.0, count = n ?: 1.0, quantity = quantity!!))
            }) { Text("ثبت این بخش") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

@Composable
private fun ReportDraftDialog(projectName: String, items: List<WorkItemEntity>, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val total = items.sumOf { it.executedCost }
    val date = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            try {
                createStatementPdf(context, uri, projectName, items)
                Toast.makeText(context, "فایل PDF صورت‌وضعیت ذخیره شد.", Toast.LENGTH_LONG).show()
            } catch (error: Exception) {
                Toast.makeText(context, "ذخیره PDF ناموفق بود: ${error.localizedMessage ?: "خطای نامشخص"}", Toast.LENGTH_LONG).show()
            }
        }
    }
    val excelLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri ->
        if (uri != null) {
            try {
                createStatementXlsx(context, uri, projectName, items)
                Toast.makeText(context, "فایل Excel ذخیره شد.", Toast.LENGTH_LONG).show()
            } catch (error: Exception) {
                Toast.makeText(context, "ذخیره Excel ناموفق بود: ${error.localizedMessage ?: "خطای نامشخص"}", Toast.LENGTH_LONG).show()
            }
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("پیش‌نویس صورت‌وضعیت") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("پروژه: $projectName", fontWeight = FontWeight.Bold)
                Text("وضعیت: پیش‌نویس — نیازمند بازبینی و تأیید")
                Divider()
                items.groupBy { it.sectionName }.forEach { (section, sectionItems) ->
                    Text(section, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    sectionItems.forEach { item ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(item.title, fontWeight = FontWeight.SemiBold)
                            Text("${String.format(Locale.US, "%.3f", item.executedQuantity)} ${item.unit} × ${String.format(Locale.US, "%,.0f", item.unitPrice)} ریال")
                            Text("مبلغ: ${String.format(Locale.US, "%,.0f", item.executedCost)} ریال")
                        }
                    }
                }
                Divider()
                Text("جمع مبلغ کارکرد: ${String.format(Locale.US, "%,.0f", total)} ریال", fontWeight = FontWeight.Bold)
                Text("این پیش‌نویس بر اساس مقادیر اجراشده و بهای واحد ثبت‌شده است؛ کسورات، تعدیل، مالیات، ضرایب پیمان و تأیید دستگاه نظارت در آن اعمال نشده‌اند.", style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(onClick = { pdfLauncher.launch("SooratVaziyat-$date.pdf") }) { Text("ذخیره PDF") }
                    Button(onClick = { excelLauncher.launch("SooratVaziyat-$date.xlsx") }) { Text("خروجی Excel") }
                }
                TextButton(onClick = onDismiss) { Text("بستن") }
            }
        }
    )
}

private fun createStatementXlsx(
    context: android.content.Context,
    uri: Uri,
    projectName: String,
    items: List<WorkItemEntity>
) {
    fun xml(value: String): String = value
        .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        .replace("\"", "&quot;").replace("'", "&apos;")
    fun cell(reference: String, value: String): String =
        "<c r=\"$reference\" t=\"inlineStr\"><is><t xml:space=\"preserve\">${xml(value)}</t></is></c>"
    fun columnName(number: Int): String {
        var n = number
        var result = ""
        while (n > 0) {
            val rem = (n - 1) % 26
            result = ('A'.code + rem).toChar() + result
            n = (n - 1) / 26
        }
        return result
    }
    val rows = mutableListOf<List<String>>()
    rows += listOf("صورت‌وضعیت موقت کارکرد")
    rows += listOf("پروژه", projectName)
    rows += listOf("تاریخ تهیه", SimpleDateFormat("yyyy/MM/dd", Locale.US).format(Date()))
    rows += listOf("وضعیت", "پیش‌نویس — نیازمند بازبینی و تأیید")
    rows.add(emptyList())
    rows += listOf("ردیف", "فصل", "شرح کار", "واحد", "مقدار برآورد", "مقدار اجرا", "بهای واحد (ریال)", "مبلغ اجرا (ریال)", "یادداشت")
    items.groupBy { it.sectionName }.forEach { (section, sectionItems) ->
        sectionItems.forEach { item ->
            rows += listOf(
                (rows.size - 5).toString(), section, item.title, item.unit,
                String.format(Locale.US, "%.3f", item.estimatedQuantity),
                String.format(Locale.US, "%.3f", item.executedQuantity),
                String.format(Locale.US, "%.0f", item.unitPrice),
                String.format(Locale.US, "%.0f", item.executedCost),
                item.notes
            )
        }
    }
    rows.add(emptyList())
    rows += listOf("", "", "", "", "", "", "جمع کل کارکرد (ریال)", String.format(Locale.US, "%.0f", items.sumOf { it.executedCost }))
    rows.add(emptyList())
    rows += listOf("توضیحات", "کسورات، تعدیل، مالیات، ضرایب پیمان و تأیید دستگاه نظارت در این پیش‌نویس اعمال نشده‌اند.")
    val sheetRows = rows.mapIndexed { rowIndex, values ->
        val cells = values.mapIndexed { colIndex, value -> cell("${columnName(colIndex + 1)}${rowIndex + 1}", value) }.joinToString("")
        "<row r=\"${rowIndex + 1}\">$cells</row>"
    }.joinToString("")
    val sheet = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetViews><sheetView workbookViewId="0" rightToLeft="1"/></sheetViews><sheetFormatPr defaultRowHeight="18"/><sheetData>$sheetRows</sheetData></worksheet>"""
    val workbook = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"><sheets><sheet name="صورت‌وضعیت" sheetId="1" r:id="rId1"/></sheets></workbook>"""
    val contentTypes = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/><Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/></Types>"""
    val rootRels = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/></Relationships>"""
    val workbookRels = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/></Relationships>"""
    val output = context.contentResolver.openOutputStream(uri) ?: throw IllegalStateException("امکان نوشتن فایل وجود ندارد.")
    ZipOutputStream(output).use { zip ->
        fun entry(name: String, content: String) {
            zip.putNextEntry(ZipEntry(name))
            zip.write(content.toByteArray(Charsets.UTF_8))
            zip.closeEntry()
        }
        entry("[Content_Types].xml", contentTypes)
        entry("_rels/.rels", rootRels)
        entry("xl/workbook.xml", workbook)
        entry("xl/_rels/workbook.xml.rels", workbookRels)
        entry("xl/worksheets/sheet1.xml", sheet)
    }
}

private fun createStatementPdf(
    context: android.content.Context,
    uri: Uri,
    projectName: String,
    items: List<WorkItemEntity>
) {
    val pageWidth = 595
    val pageHeight = 842
    val margin = 42f
    val contentWidth = (pageWidth - margin * 2).toInt()
    val text = buildString {
        append("صورت‌وضعیت موقت کارکرد")
        append("\nپروژه: ").append(projectName)
        append("\nتاریخ تهیه: ").append(SimpleDateFormat("yyyy/MM/dd", Locale.US).format(Date()))
        append("\nوضعیت سند: پیش‌نویس — نیازمند بازبینی و تأیید")
        append("\n")
        items.groupBy { it.sectionName }.forEach { (section, sectionItems) ->
            append("\nفصل: ").append(section).append("\n")
            sectionItems.forEachIndexed { index, item ->
                append(index + 1).append(") ").append(item.title).append("\n")
                append("مقدار اجرا: ").append(String.format(Locale.US, "%.3f", item.executedQuantity))
                    .append(" ").append(item.unit).append("\n")
                append("بهای واحد: ").append(String.format(Locale.US, "%,.0f", item.unitPrice))
                    .append(" ریال").append("\n")
                append("مبلغ ردیف: ").append(String.format(Locale.US, "%,.0f", item.executedCost))
                    .append(" ریال\n")
                if (item.notes.isNotBlank()) append("یادداشت: ").append(item.notes).append("\n")
                append("\n")
            }
        }
        append("\nجمع کل کارکرد: ").append(String.format(Locale.US, "%,.0f", items.sumOf { it.executedCost })).append(" ریال")
        append("\n\nتوضیح: این سند پیش‌نویس است. کسورات، تعدیل، مالیات، ضرایب پیمان و تأیید دستگاه نظارت در محاسبات اعمال نشده‌اند.")
    }

    val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.BLACK
        textSize = 12f
    }
    val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, contentWidth)
        .setAlignment(Layout.Alignment.ALIGN_NORMAL)
        .setTextDirection(TextDirectionHeuristics.RTL)
        .setLineSpacing(4f, 1f)
        .setIncludePad(true)
        .build()

    val pdf = PdfDocument()
    try {
        val usableHeight = (pageHeight - margin * 2).toInt()
        val pageCount = maxOf(1, (layout.height + usableHeight - 1) / usableHeight)
        for (pageIndex in 0 until pageCount) {
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageIndex + 1).create()
            val page = pdf.startPage(pageInfo)
            page.canvas.save()
            page.canvas.translate(margin, margin - pageIndex * usableHeight.toFloat())
            page.canvas.clipRect(0f, pageIndex * usableHeight.toFloat(), contentWidth.toFloat(), (pageIndex + 1) * usableHeight.toFloat())
            layout.draw(page.canvas)
            page.canvas.restore()
            pdf.finishPage(page)
        }
        context.contentResolver.openOutputStream(uri)?.use { output -> pdf.writeTo(output) }
            ?: throw IllegalStateException("امکان نوشتن فایل انتخاب‌شده وجود ندارد.")
    } finally {
        pdf.close()
    }
}
