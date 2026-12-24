package com.gresk.modules.trends.domain.port.out;

import com.gresk.modules.trends.domain.model.Chronicle;
import com.gresk.modules.trends.domain.model.ChronicleId;
import com.gresk.modules.trends.domain.model.FeedSourceId;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Las crónicas publicadas y ocultas. */
public interface ChronicleRepository {

    void saveAll(List<Chronicle> chronicles);

    void save(Chronicle chronicle);

    Optional<Chronicle> findById(ChronicleId id);

    /** Las visibles, la más reciente primero según la fecha de su medio. */
    PageResult<Chronicle> findPublished(PageQuery page);

    /** De esos identificadores, los que ya se han guardado de ese medio, aunque estén ocultos. */
    Set<String> findKnownGuids(FeedSourceId feedSourceId, Collection<String> guids);

    /** De esos enlaces, los que ya se han guardado de cualquier medio, aunque estén ocultos. */
    Set<String> findKnownLinks(Collection<String> links);
}
