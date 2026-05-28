/*
 * Copyright 2025 4DSOFT
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package android.template.data.local.database.dao

import android.template.data.local.database.entity.RepoxEntity
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

/**
 * Data Access Object for RepoxEntity.
 *
 * Define database operations such as Insert, Update, Delete, and Query.
 */
@Dao
interface RepoxDao {
    /**
     * Inserts a RepoxEntity into the database.
     *
     * @param entity The entity to be inserted.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: RepoxEntity)

    /**
     * Deletes a specific RepoxEntity from the database.
     *
     * @param entity The entity to be deleted.
     */
    @Delete
    suspend fun delete(entity: RepoxEntity)

    /**
     * Fetches all RepoxEntity records from the database.
     *
     * @return A list of RepoxEntity objects.
     */
    @Query("SELECT * FROM RepoxEntity")
    suspend fun getAll(): List<RepoxEntity>

    /**
     * Fetches a single RepoxEntity by its unique ID.
     *
     * @param uid The unique ID of the entity.
     * @return The corresponding RepoxEntity object.
     */
    @Query("SELECT * FROM RepoxEntity WHERE uid = :uid")
    suspend fun getById(uid: Int): RepoxEntity?
}
