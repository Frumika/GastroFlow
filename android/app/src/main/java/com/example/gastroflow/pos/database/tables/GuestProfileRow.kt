package com.example.gastroflow.pos.database.tables

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "guest_profiles")
data class GuestProfileRow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val firstName: String,
    val lastName: String,
    val phone: String,
)

// Один профиль на место в заказе. Удаление места сохраняет профиль для будущих заказов.
@Entity(
    tableName = "guest_profile_links",
    foreignKeys = [
        ForeignKey(GuestRow::class, ["number"], ["guestNumber"], onDelete = ForeignKey.CASCADE),
        ForeignKey(GuestProfileRow::class, ["id"], ["profileId"]),
    ],
    indices = [Index("profileId")],
)
data class GuestProfileLink(@PrimaryKey val guestNumber: Long, val profileId: Long)
