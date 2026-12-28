package org.dekimu.scholar.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface PhotoDao {

    @Query("SELECT * FROM photo_assets ORDER BY sortOrder ASC, updatedAt DESC")
    List<PhotoAssetEntity> getAll();

    @Query("SELECT * FROM photo_assets WHERE status = :status ORDER BY sortOrder ASC, updatedAt DESC")
    List<PhotoAssetEntity> getByStatus(String status);

    @Query("SELECT * FROM photo_assets WHERE status = 'PUBLISHED' ORDER BY sortOrder ASC, updatedAt DESC")
    List<PhotoAssetEntity> getPublished();

    @Query("SELECT * FROM photo_assets WHERE id = :id LIMIT 1")
    PhotoAssetEntity getById(String id);

    @Query("SELECT COUNT(*) FROM photo_assets")
    int count();

    @Query("SELECT COUNT(*) FROM photo_assets WHERE status = :status")
    int countByStatus(String status);

    @Query("SELECT COALESCE(MAX(sortOrder), 0) FROM photo_assets")
    int maxSortOrder();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(PhotoAssetEntity item);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<PhotoAssetEntity> items);

    @Update
    void update(PhotoAssetEntity item);

    @Delete
    void delete(PhotoAssetEntity item);

    @Query("UPDATE photo_assets SET status = :status, updatedAt = :updatedAt, lastActor = :actor WHERE id = :id")
    void setStatus(String id, String status, long updatedAt, String actor);

    @Query("UPDATE photo_assets SET sortOrder = :sortOrder WHERE id = :id")
    void setSortOrder(String id, int sortOrder);

    @Query("UPDATE photo_assets SET originalPath = :originalPath, displayPath = :displayPath, " +
            "status = :status, updatedAt = :updatedAt, lastActor = :actor WHERE id = :id")
    void setImage(String id, String originalPath, String displayPath, String status, long updatedAt, String actor);

    @Insert
    long insertAudit(PhotoAuditEntity audit);

    @Query("SELECT * FROM photo_audits ORDER BY timestamp DESC, id DESC LIMIT :limit")
    List<PhotoAuditEntity> getRecentAudits(int limit);

    @Query("SELECT * FROM photo_audits WHERE photoId = :photoId ORDER BY timestamp DESC, id DESC")
    List<PhotoAuditEntity> getAuditsForPhoto(String photoId);

    @Query("DELETE FROM photo_audits WHERE photoId = :photoId")
    void deleteAuditsForPhoto(String photoId);
}
