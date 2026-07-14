package com.example.data.local

import androidx.room.*
import com.example.data.model.Member
import kotlinx.coroutines.flow.Flow

@Dao
interface MemberDao {
    @Query("SELECT * FROM members ORDER BY name ASC")
    fun getAllMembers(): Flow<List<Member>>

    @Query("SELECT * FROM members WHERE phone = :phone LIMIT 1")
    suspend fun getMemberByPhone(phone: String): Member?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: Member)

    @Update
    suspend fun updateMember(member: Member)

    @Query("UPDATE members SET points = points + :pointsAdded WHERE phone = :phone")
    suspend fun addPointsToMember(phone: String, pointsAdded: Int)

    @Delete
    suspend fun deleteMember(member: Member)
}
