package org.dekimu.scholar.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities = {ScholarshipEntity.class, PhotoAssetEntity.class, PhotoAuditEntity.class}, version = 3, exportSchema = false)
public abstract class DekimuDatabase extends RoomDatabase {

    private static volatile DekimuDatabase instance;

    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE scholarships ADD COLUMN closed_override INTEGER NOT NULL DEFAULT 0");
        }
    };

    static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE IF NOT EXISTS photo_assets (" +
                    "id TEXT NOT NULL PRIMARY KEY, " +
                    "title TEXT, caption TEXT, altText TEXT, category TEXT, placement TEXT, status TEXT, " +
                    "bundled INTEGER NOT NULL DEFAULT 0, resName TEXT, originalPath TEXT, displayPath TEXT, " +
                    "consentConfirmed INTEGER NOT NULL DEFAULT 0, " +
                    "identityConfirmed INTEGER NOT NULL DEFAULT 0, " +
                    "sortOrder INTEGER NOT NULL DEFAULT 0, " +
                    "createdAt INTEGER NOT NULL DEFAULT 0, " +
                    "updatedAt INTEGER NOT NULL DEFAULT 0, " +
                    "lastActor TEXT)");
            database.execSQL("CREATE TABLE IF NOT EXISTS photo_audits (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "photoId TEXT, photoTitle TEXT, action TEXT, actor TEXT, note TEXT, " +
                    "timestamp INTEGER NOT NULL DEFAULT 0)");
            database.execSQL("CREATE INDEX IF NOT EXISTS index_photo_assets_status ON photo_assets(status)");
            database.execSQL("CREATE INDEX IF NOT EXISTS index_photo_assets_sortOrder ON photo_assets(sortOrder)");
            database.execSQL("CREATE INDEX IF NOT EXISTS index_photo_audits_photoId ON photo_audits(photoId)");
            database.execSQL("CREATE INDEX IF NOT EXISTS index_photo_audits_timestamp ON photo_audits(timestamp)");
        }
    };

    public abstract ScholarshipDao scholarshipDao();

    public abstract PhotoDao photoDao();

    public static synchronized DekimuDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            DekimuDatabase.class, "dekimu_offline.db")
                    // Small, local-first snapshot; synchronous access keeps the Java UI simple.
                    .allowMainThreadQueries()
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build();
        }
        return instance;
    }
}
