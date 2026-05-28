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

import android.content.Context
import android.template.data.local.database.AppDatabase
import android.template.data.local.database.entity.RepoxEntity
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RepoxDaoTest {
    private lateinit var repoxDao: RepoxDao
    private lateinit var appDatabase: AppDatabase

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        appDatabase =
            Room
                .inMemoryDatabaseBuilder(
                    context,
                    AppDatabase::class.java,
                ).build()
        repoxDao = appDatabase.repoxDao()
    }

    @After
    fun tearDown() {
        appDatabase.close()
    }

    @Test
    fun insertAndRetrieveEntity() =
        runTest {
            val entity = RepoxEntity(name = "Test Entity")
            repoxDao.insert(entity)

            val retrieved = repoxDao.getAll()
            assertEquals(1, retrieved.size)
            assertEquals("Test Entity", retrieved[0].name)
        }

    @Test
    fun deleteEntity() =
        runTest {
            val entity = RepoxEntity(name = "Test Entity")
            repoxDao.insert(entity)

            val insertedEntity = repoxDao.getAll().first()

            repoxDao.delete(insertedEntity)

            val retrieved = repoxDao.getAll()
            assertTrue(retrieved.isEmpty())
        }

    @Test
    fun getEntityById() =
        runTest {
            val entity = RepoxEntity(name = "Test Entity")
            repoxDao.insert(entity)

            val insertedEntity = repoxDao.getAll().first()

            val retrieved = repoxDao.getById(insertedEntity.uid)
            assertNotNull(retrieved)
            assertEquals("Test Entity", retrieved?.name)
        }
}
