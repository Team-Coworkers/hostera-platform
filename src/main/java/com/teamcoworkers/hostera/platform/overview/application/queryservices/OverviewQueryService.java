package com.teamcoworkers.hostera.platform.overview.application.queryservices;

import com.teamcoworkers.hostera.platform.overview.application.errors.OverviewError;
import com.teamcoworkers.hostera.platform.overview.application.queries.GetPropertyOverviewQuery;
import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.PropertyOverview;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;

public interface OverviewQueryService {
    Result<PropertyOverview, OverviewError> handle(GetPropertyOverviewQuery query);
}
