package org.dekimu.scholar.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ScholarshipDao {

    @Query("SELECT * FROM scholarships WHERE archived = 0")
    List<ScholarshipEntity> getAll();

    @Query("SELECT * FROM scholarships")
    List<ScholarshipEntity> getAllForAdmin();

    @Query("SELECT * FROM scholarships WHERE id = :id LIMIT 1")
    ScholarshipEntity getById(String id);

    @Query("SELECT * FROM scholarships WHERE bookmarked = 1 AND archived = 0")
    List<ScholarshipEntity> getBookmarked();

    @Query("SELECT COUNT(*) FROM scholarships")
    int count();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<ScholarshipEntity> items);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(ScholarshipEntity item);

    @Query("UPDATE scholarships SET bookmarked = :bookmarked WHERE id = :id")
    void setBookmarked(String id, boolean bookmarked);

    @Update
    void update(ScholarshipEntity item);

    @Delete
    void delete(ScholarshipEntity item);

    @Query("UPDATE scholarships SET featured = :featured WHERE id = :id")
    void setFeatured(String id, boolean featured);

    @Query("UPDATE scholarships SET archived = :archived WHERE id = :id")
    void setArchived(String id, boolean archived);

    @Query("UPDATE scholarships SET published = :published, archived = 0 WHERE id = :id")
    void setPublished(String id, boolean published);

    @Query("UPDATE scholarships SET closed_override = :closed WHERE id = :id")
    void setClosedOverride(String id, boolean closed);
}
