package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountingDao {

    // Entries
    @Query("SELECT * FROM accounting_entries ORDER BY dateMillis DESC, id DESC")
    fun observeEntries(): Flow<List<AccountingEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: AccountingEntryEntity): Long

    @Update
    suspend fun updateEntry(entry: AccountingEntryEntity)

    @Query("DELETE FROM accounting_entries WHERE id = :id")
    suspend fun deleteEntry(id: Long)

    @Query("UPDATE accounting_entries SET status = :newStatus WHERE id = :id")
    suspend fun updateEntryStatus(id: Long, newStatus: String)

    // Cariler
    @Query("SELECT * FROM cariler ORDER BY name ASC")
    fun observeCariler(): Flow<List<CariEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCari(cari: CariEntity): Long

    @Query("DELETE FROM cariler WHERE id = :id")
    suspend fun deleteCari(id: Long)

    // Invoices / Quotes
    @Query("SELECT * FROM invoices ORDER BY createdAt DESC, id DESC")
    fun observeInvoices(): Flow<List<InvoiceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: InvoiceEntity): Long

    @Query("UPDATE invoices SET status = :status WHERE id = :id")
    suspend fun updateInvoiceStatus(id: Long, status: String)

    @Query("DELETE FROM invoices WHERE id = :id")
    suspend fun deleteInvoice(id: Long)

    // Demo reset helper
    @Query("DELETE FROM accounting_entries")
    suspend fun clearAllEntries()

    @Query("DELETE FROM cariler")
    suspend fun clearAllCariler()

    @Query("DELETE FROM invoices")
    suspend fun clearAllInvoices()
}
