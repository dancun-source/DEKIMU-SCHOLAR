package org.dekimu.scholar.repositories;

import org.dekimu.scholar.models.ScholarshipItem;

import java.util.List;

/**
 * Contract for the scholarship/opportunity backend.
 *
 * The current implementation is the local Room data source. A future REST or
 * Firestore source can implement this same contract without changing the UI.
 */
public interface OpportunityDataSource {

    List<ScholarshipItem> getAdminScholarships();

    void addScholarship(ScholarshipItem item);

    void saveDraft(ScholarshipItem item);

    void updateScholarship(ScholarshipItem item);

    void deleteScholarship(String id);

    void setFeatured(String id, boolean featured);

    void setArchived(String id, boolean archived);

    void publishScholarship(String id);

    void markScholarshipClosed(String id);
}
