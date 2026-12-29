package code.arena.participation.api;

import code.arena.participation.api.dto.ContestRegistrationResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.UUID;

@RequestMapping("/api/v1/contests/{contestId}/registrations")
public interface ParticipationController {

    @PostMapping
    ContestRegistrationResponse register(@PathVariable UUID contestId);
}
