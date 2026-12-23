package ir.sakhtemanyar.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BuildingDao {
    @Query("SELECT * FROM buildings ORDER BY name") fun observeAll(): Flow<List<Building>>
    @Insert suspend fun insert(item: Building): Long
    @Update suspend fun update(item: Building)
    @Delete suspend fun delete(item: Building)
}
@Dao
interface UnitDao {
    @Query("SELECT * FROM units WHERE buildingId = :buildingId ORDER BY unitNumber") fun observeForBuilding(buildingId: Long): Flow<List<BuildingUnit>>
    @Insert suspend fun insert(item: BuildingUnit): Long
    @Update suspend fun update(item: BuildingUnit)
    @Delete suspend fun delete(item: BuildingUnit)
}
@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions WHERE buildingId = :buildingId ORDER BY transactionDate DESC") fun observeForBuilding(buildingId: Long): Flow<List<FinancialTransaction>>
    @Insert suspend fun insert(item: FinancialTransaction): Long
    @Query("SELECT COALESCE(SUM(CASE WHEN type='INCOME' THEN amount ELSE -amount END), 0) FROM transactions WHERE buildingId = :buildingId")
    fun observeBalance(buildingId: Long): Flow<Long>
    @Query("SELECT COALESCE(SUM(amount),0) FROM transactions WHERE buildingId=:buildingId AND type='INCOME'")
    fun observeIncome(buildingId: Long): Flow<Long>
    @Query("SELECT COALESCE(SUM(amount),0) FROM transactions WHERE buildingId=:buildingId AND type='EXPENSE'")
    fun observeExpenses(buildingId: Long): Flow<Long>
}
