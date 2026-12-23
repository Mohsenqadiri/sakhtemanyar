package ir.sakhtemanyar.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.sakhtemanyar.app.data.*

private fun Long.money(): String = "%,d تومان".format(this)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SakhtemanYarApp(vm: MainViewModel) {
    val buildings by vm.buildings.collectAsState()
    val selectedId by vm.selectedBuildingId.collectAsState()
    var showAddBuilding by remember { mutableStateOf(false) }
    var showAddTransaction by remember { mutableStateOf(false) }
    var showAddUnit by remember { mutableStateOf(false) }
    var tab by remember { mutableIntStateOf(0) }

    CompositionLocalProvider(LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Column { Text("ساختمان‌یار", fontWeight = FontWeight.Bold); Text("مدیریت مالی ساختمان‌ها", fontSize = 11.sp) } },
                    actions = { IconButton(onClick = { showAddBuilding = true }) { Icon(Icons.Default.AddBusiness, "ساختمان جدید") } }
                )
            },
            floatingActionButton = {
                if (selectedId != null) FloatingActionButton(onClick = { showAddTransaction = true }) { Icon(Icons.Default.Add, "ثبت تراکنش") }
            },
            bottomBar = {
                NavigationBar {
                    listOf("داشبورد", "واحدها", "گردش مالی").forEachIndexed { index, label ->
                        NavigationBarItem(selected = tab == index, onClick = { tab = index },
                            icon = { Icon(listOf(Icons.Default.Dashboard, Icons.Default.Apartment, Icons.Default.ReceiptLong)[index], null) },
                            label = { Text(label) })
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
                if (buildings.isEmpty()) {
                    EmptyState { showAddBuilding = true }
                } else {
                    var expanded by remember { mutableStateOf(false) }
                    val selected = buildings.firstOrNull { it.id == selectedId } ?: buildings.first()
                    LaunchedEffect(buildings) { if (selectedId == null && buildings.isNotEmpty()) vm.selectBuilding(buildings.first().id) }
                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                        OutlinedTextField(value = selected.name, onValueChange = {}, readOnly = true, label = { Text("ساختمان فعال") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) }, modifier = Modifier.fillMaxWidth().menuAnchor())
                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            buildings.forEach { b -> DropdownMenuItem(text = { Text(b.name) }, onClick = { vm.selectBuilding(b.id); expanded = false }) }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    when (tab) {
                        0 -> Dashboard(vm)
                        1 -> UnitsScreen(vm, onAdd = { showAddUnit = true })
                        else -> LedgerScreen(vm)
                    }
                }
            }
        }
    }
    if (showAddBuilding) AddBuildingDialog(onDismiss = { showAddBuilding = false }, onSave = { n, a -> vm.addBuilding(n, a); showAddBuilding = false })
    if (showAddTransaction) AddTransactionDialog(onDismiss = { showAddTransaction = false }, onSave = { inc, cat, title, amount, note -> vm.addTransaction(inc, cat, title, amount, note); showAddTransaction = false })
    if (showAddUnit) AddUnitDialog(onDismiss = { showAddUnit = false }, onSave = { n, o, c -> vm.addUnit(n, o, c); showAddUnit = false })
}

@Composable
private fun Dashboard(vm: MainViewModel) {
    val balance by vm.balance.collectAsState()
    val income by vm.income.collectAsState()
    val expenses by vm.expenses.collectAsState()
    Text("خلاصه وضعیت مالی", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(12.dp))
    SummaryCard("موجودی فعلی", balance.money(), "account_balance_wallet")
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        SmallSummary("دریافتی‌ها", income.money(), Modifier.weight(1f))
        SmallSummary("هزینه‌ها", expenses.money(), Modifier.weight(1f))
    }
    Spacer(Modifier.height(16.dp))
    Text("دسترسی سریع", fontWeight = FontWeight.Bold)
    Text("برای ثبت دریافت شارژ، هزینه‌ها و سایر گردش‌های مالی از دکمه + استفاده کنید.", color = MaterialTheme.colorScheme.onSurfaceVariant)
}
@Composable private fun SummaryCard(title: String, value: String, icon: String) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
        Column(Modifier.padding(18.dp)) { Text(title); Text(value, fontSize = 25.sp, fontWeight = FontWeight.Bold) }
    }
}
@Composable private fun SmallSummary(title: String, value: String, modifier: Modifier) {
    Card(modifier, shape = RoundedCornerShape(18.dp)) { Column(Modifier.padding(14.dp)) { Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant); Text(value, fontWeight = FontWeight.Bold) } }
}
@Composable private fun UnitsScreen(vm: MainViewModel, onAdd: () -> Unit) {
    val units by vm.units.collectAsState()
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text("واحدهای ساختمان", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        TextButton(onClick = onAdd) { Text("افزودن واحد") }
    }
    LazyColumn { items(units) { unit ->
        Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            Row(Modifier.padding(14.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column { Text("واحد ${unit.unitNumber}", fontWeight = FontWeight.Bold); Text(unit.ownerName.ifBlank { "مالک ثبت نشده" }, fontSize = 12.sp) }
                Text(unit.monthlyCharge.money())
            }
        }
    } }
}
@Composable private fun LedgerScreen(vm: MainViewModel) {
    val tx by vm.transactions.collectAsState()
    Text("گردش مالی", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    LazyColumn { items(tx) { item ->
        ListItem(
            headlineContent = { Text(item.title) },
            supportingContent = { Text("${item.category} • ${java.text.SimpleDateFormat("yyyy/MM/dd", java.util.Locale("fa")).format(java.util.Date(item.transactionDate))}") },
            trailingContent = { Text((if (item.type == "INCOME") "+" else "−") + item.amount.money(), color = if (item.type == "INCOME") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error) }
        )
        HorizontalDivider()
    } }
}
@Composable private fun EmptyState(onAdd: () -> Unit) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.Apartment, null, Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(12.dp)); Text("هنوز ساختمانی ثبت نشده", fontWeight = FontWeight.Bold)
        Text("برای شروع، اولین ساختمان را اضافه کنید.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(onClick = onAdd, Modifier.padding(top = 16.dp)) { Text("افزودن ساختمان") }
    }
}
@Composable private fun AddBuildingDialog(onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var name by remember { mutableStateOf("") }; var address by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("ساختمان جدید") },
        text = { Column { OutlinedTextField(name, { name = it }, label = { Text("نام ساختمان") }); OutlinedTextField(address, { address = it }, label = { Text("نشانی") }) } },
        confirmButton = { TextButton(enabled = name.isNotBlank(), onClick = { onSave(name, address) }) { Text("ذخیره") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } })
}
@Composable private fun AddUnitDialog(onDismiss: () -> Unit, onSave: (String, String, Long) -> Unit) {
    var number by remember { mutableStateOf("") }; var owner by remember { mutableStateOf("") }; var charge by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("افزودن واحد") },
        text = { Column { OutlinedTextField(number, { number = it }, label = { Text("شماره واحد") }); OutlinedTextField(owner, { owner = it }, label = { Text("نام مالک") }); OutlinedTextField(charge, { charge = it.filter(Char::isDigit) }, label = { Text("شارژ ماهانه (تومان)") }) } },
        confirmButton = { TextButton(enabled = number.isNotBlank(), onClick = { onSave(number, owner, charge.toLongOrNull() ?: 0L) }) { Text("ذخیره") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } })
}
@Composable private fun AddTransactionDialog(onDismiss: () -> Unit, onSave: (Boolean, String, String, Long, String) -> Unit) {
    var income by remember { mutableStateOf(true) }; var category by remember { mutableStateOf("شارژ ماهانه") }; var title by remember { mutableStateOf("") }; var amount by remember { mutableStateOf("") }; var note by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("ثبت گردش مالی") },
        text = { Column {
            Row { FilterChip(income, { income = true }, label = { Text("دریافت") }); Spacer(Modifier.width(8.dp)); FilterChip(!income, { income = false }, label = { Text("هزینه") }) }
            OutlinedTextField(category, { category = it }, label = { Text("دسته‌بندی") })
            OutlinedTextField(title, { title = it }, label = { Text("شرح تراکنش") })
            OutlinedTextField(amount, { amount = it.filter(Char::isDigit) }, label = { Text("مبلغ (تومان)") })
            OutlinedTextField(note, { note = it }, label = { Text("توضیحات") })
        } },
        confirmButton = { TextButton(enabled = title.isNotBlank() && (amount.toLongOrNull() ?: 0L) > 0, onClick = { onSave(income, category, title, amount.toLong(), note) }) { Text("ثبت") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } })
}
