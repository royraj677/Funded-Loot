package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.ApiIntegrationEntity
import com.example.data.model.AutomationConfigEntity
import com.example.data.model.AutomationLogEntity
import com.example.data.model.ContentDraftEntity
import com.example.data.model.PropFirmEntity
import com.example.data.model.PropOfferEntity
import com.example.data.model.WorkflowEdgeEntity
import com.example.data.model.WorkflowNodeEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Database(
    entities = [
        PropFirmEntity::class,
        PropOfferEntity::class,
        WorkflowNodeEntity::class,
        WorkflowEdgeEntity::class,
        ContentDraftEntity::class,
        AutomationConfigEntity::class,
        AutomationLogEntity::class,
        ApiIntegrationEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class FundedLootDatabase : RoomDatabase() {
    abstract fun dao(): FundedLootDao

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        val dao = dao()
        if (dao.countFirms() == 0) {
            dao.insertFirms(SeedDataProvider.buildPropFirms())
            dao.insertOffers(SeedDataProvider.buildDemoOffers())
            dao.insertWorkflowNodes(SeedDataProvider.buildDefaultWorkflowNodes())
            dao.insertWorkflowEdges(SeedDataProvider.buildDefaultWorkflowEdges())
            dao.insertContentDrafts(SeedDataProvider.buildDemoContentDrafts())
            dao.upsertAutomationConfig(SeedDataProvider.buildDefaultAutomationConfig())
            dao.insertAutomationLogs(SeedDataProvider.buildInitialLogs())
            dao.insertApiIntegrations(SeedDataProvider.buildApiIntegrations())
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: FundedLootDatabase? = null

        fun getInstance(context: Context): FundedLootDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FundedLootDatabase::class.java,
                    "funded_loot_db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
