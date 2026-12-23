package ir.sakhtemanyar.app.data

import androidx.room.*

@Entity(tableName = "buildings")
data class Building(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val address: String = "",
    val unitCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "units", indices = [Index("buildingId")])
data class BuildingUnit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val buildingId: Long,
    val unitNumber: String,
    val ownerName: String = "",
    val residentPhone: String = "",
    val area: Double = 0.0,
    val monthlyCharge: Long = 0
)

enum class TransactionType { INCOME, EXPENSE }

@Entity(tableName = "transactions", indices = [Index("buildingId"), Index("unitId")])
data class FinancialTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val buildingId: Long,
    val unitId: Long? = null,
    val type: String,
    val category: String,
    val title: String,
    val amount: Long,
    val transactionDate: Long = System.currentTimeMillis(),
    val note: String = ""
)
