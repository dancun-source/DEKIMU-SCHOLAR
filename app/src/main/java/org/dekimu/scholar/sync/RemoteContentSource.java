package org.dekimu.scholar.sync;

import org.dekimu.scholar.models.ScholarshipItem;

import java.io.IOException;
import java.util.List;

/** Contract for remote content refresh. A REST, Firebase or CMS source can implement it. */
public interface RemoteContentSource {

    boolean isConfigured();

    List<ScholarshipItem> fetchScholarships() throws IOException;
}
