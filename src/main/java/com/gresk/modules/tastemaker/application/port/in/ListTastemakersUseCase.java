package com.gresk.modules.tastemaker.application.port.in;

import com.gresk.modules.tastemaker.domain.model.TastemakerProfile;
import com.gresk.modules.tastemaker.domain.model.TastemakerStatus;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;

/** Un administrador consulta los creadores por estado. */
public interface ListTastemakersUseCase {

    PageResult<TastemakerProfile> execute(TastemakerStatus status, PageQuery page);
}
