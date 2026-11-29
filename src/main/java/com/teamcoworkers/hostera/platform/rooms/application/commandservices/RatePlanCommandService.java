package com.teamcoworkers.hostera.platform.rooms.application.commandservices;

import com.teamcoworkers.hostera.platform.rooms.application.commands.CreateRatePlanCommand;
import com.teamcoworkers.hostera.platform.rooms.application.commands.SetDailyRatesCommand;
import com.teamcoworkers.hostera.platform.rooms.application.commands.UpdateRatePlanCommand;
import com.teamcoworkers.hostera.platform.rooms.application.errors.RateError;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.DailyRate;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.RatePlan;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;

import java.util.List;

public interface RatePlanCommandService {
    Result<RatePlan, RateError> handle(CreateRatePlanCommand command);
    Result<RatePlan, RateError> handle(UpdateRatePlanCommand command);
    /** @return the daily rates of the range after the change; empty when they were removed */
    Result<List<DailyRate>, RateError> handle(SetDailyRatesCommand command);
}
