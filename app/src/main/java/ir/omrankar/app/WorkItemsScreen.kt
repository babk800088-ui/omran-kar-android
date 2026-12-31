package ir.omrankar.app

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
import java.util.Locale

@Composable
fun WorkItemsScreen(
    projects: List<ProjectEntity>,
    items: List<WorkItemEntity>,
    onAdd: (WorkItemEntity) -> Unit,
    onDelete: (WorkItemEntity) -> Unit,
    onUpdate: (WorkItemEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var projectId by remember { mutableStateOf<Long?>(null) }
    var projectMenu by remember { mutableStateOf(false) }
    var showAdd by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<WorkItemEntity?>(null) }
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
        Button(onClick = { showAdd = true }, enabled = projectId != null, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Add, null)
            Spacer(Modifier.width(6.dp))
            Text("افزودن ردیف کاری")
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
                            Text(item.title, fontWeight = FontWeight.Bold)
                            Text("برآورد: ${String.format(Locale.US, "%.2f", item.estimatedQuantity)} ${item.unit}")
                            Text("اجراشده: ${String.format(Locale.US, "%.2f", item.executedQuantity)} ${item.unit}")
                            Text("اختلاف اجرا و برآورد: ${String.format(Locale.US, "%+.2f", item.quantityDifference)} ${item.unit}")
                            Text("هزینه برآوردی: ${String.format(Locale.US, "%,.0f", item.estimatedCost)} ریال")
                            Text("هزینه بر اساس مقدار اجرا: ${String.format(Locale.US, "%,.0f", item.executedCost)} ریال")
                            if (item.notes.isNotBlank()) Text("یادداشت: ${item.notes}", style = MaterialTheme.typography.bodySmall)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(onClick = { editingItem = item }) { Text("ویرایش مقدار اجرا") }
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
    if (showAdd && projectId != null) AddWorkItemDialog(
        onDismiss = { showAdd = false },
        onSave = { title, unit, estimated, executed, price, notes ->
            onAdd(WorkItemEntity(projectId = projectId!!, title = title, unit = unit,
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
                OutlinedTextField(estimated, { estimated = it }, label = { Text("مقدار برآوردی") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(executed, { executed = it }, label = { Text("مقدار اجراشده") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(price, { price = it }, label = { Text("بهای واحد (ریال)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(notes, { notes = it }, label = { Text("یادداشت") })
            }
        },
        confirmButton = {
            Button(enabled = valid, onClick = {
                onSave(item.copy(title = title.trim(), unit = unit.trim(), estimatedQuantity = estimateValue!!,
                    executedQuantity = executedValue!!, unitPrice = priceValue!!, notes = notes.trim()))
            }) { Text("ذخیره تغییرات") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}
@Composable
private fun AddWorkItemDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Double, Double, Double, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("مترمربع") }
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
                OutlinedTextField(estimated, { estimated = it }, label = { Text("مقدار برآوردی") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(executed, { executed = it }, label = { Text("مقدار اجراشده") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(price, { price = it }, label = { Text("بهای واحد (ریال)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(notes, { notes = it }, label = { Text("یادداشت") })
            }
        },
        confirmButton = {
            Button(enabled = valid, onClick = {
                onSave(title.trim(), unit.trim(), estimateValue!!, executedValue!!, priceValue!!, notes.trim())
            }) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}
