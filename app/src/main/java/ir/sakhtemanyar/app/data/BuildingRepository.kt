package ir.sakhtemanyar.app.data

class BuildingRepository(
    val buildings: BuildingDao,
    val units: UnitDao,
    val transactions: TransactionDao
) {
    fun allBuildings() = buildings.observeAll()
    suspend fun addBuilding(name: String, address: String) = buildings.insert(Building(name = name.trim(), address = address.trim()))
    fun units(buildingId: Long) = units.observeForBuilding(buildingId)
    suspend fun addUnit(buildingId: Long, number: String, owner: String, charge: Long) =
        units.insert(BuildingUnit(buildingId = buildingId, unitNumber = number.trim(), ownerName = owner.trim(), monthlyCharge = charge))
    fun ledger(buildingId: Long) = transactions.observeForBuilding(buildingId)
    fun balance(buildingId: Long) = transactions.observeBalance(buildingId)
    fun income(buildingId: Long) = transactions.observeIncome(buildingId)
    fun expenses(buildingId: Long) = transactions.observeExpenses(buildingId)
    suspend fun addTransaction(buildingId: Long, unitId: Long?, isIncome: Boolean, category: String, title: String, amount: Long, note: String) =
        transactions.insert(FinancialTransaction(buildingId = buildingId, unitId = unitId, type = if (isIncome) "INCOME" else "EXPENSE", category = category, title = title, amount = amount, note = note))
}
