package ir.sakhtemanyar.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import ir.sakhtemanyar.app.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(private val repo: BuildingRepository) : ViewModel() {
    val buildings = repo.allBuildings().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    private val selectedId = MutableStateFlow<Long?>(null)
    val selectedBuildingId = selectedId.asStateFlow()
    val balance = selectedId.filterNotNull().flatMapLatest { repo.balance(it) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)
    val income = selectedId.filterNotNull().flatMapLatest { repo.income(it) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)
    val expenses = selectedId.filterNotNull().flatMapLatest { repo.expenses(it) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)
    val transactions = selectedId.filterNotNull().flatMapLatest { repo.ledger(it) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val units = selectedId.filterNotNull().flatMapLatest { repo.units(it) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    fun selectBuilding(id: Long) { selectedId.value = id }
    fun addBuilding(name: String, address: String) = viewModelScope.launch { repo.addBuilding(name, address) }
    fun addUnit(number: String, owner: String, charge: Long) = selectedId.value?.let { id -> viewModelScope.launch { repo.addUnit(id, number, owner, charge) } }
    fun addTransaction(income: Boolean, category: String, title: String, amount: Long, note: String) =
        selectedId.value?.let { id -> viewModelScope.launch { repo.addTransaction(id, null, income, category, title, amount, note) } }
    companion object {
        fun factory(repo: BuildingRepository) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST") override fun <T : ViewModel> create(modelClass: Class<T>): T = MainViewModel(repo) as T
        }
    }
}
