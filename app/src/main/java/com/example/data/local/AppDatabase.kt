package com.example.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.data.model.Product
import com.example.data.model.Member
import com.example.data.model.SalesTransaction
import com.example.data.model.TransactionItem

@Database(
    entities = [
        Product::class,
        Member::class,
        SalesTransaction::class,
        TransactionItem::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun memberDao(): MemberDao
    abstract fun transactionDao(): TransactionDao
}
