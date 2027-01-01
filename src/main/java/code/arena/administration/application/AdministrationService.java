package code.arena.administration.application;

import code.arena.administration.api.dto.ModerationActionRequest;
import code.arena.administration.api.dto.ModerationActionResponse;

import java.util.UUID;

public interface AdministrationService {

    ModerationActionResponse recordModerationAction(
            UUID administratorAccountId, ModerationActionRequest request);
}
