package code.arena.submissions.api;

import code.arena.submissions.api.dto.CreateSubmissionRequest;
import code.arena.submissions.api.dto.SubmissionResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.UUID;

@RequestMapping("/api/v1/submissions")
public interface SubmissionController {

    @PostMapping
    SubmissionResponse submit(@RequestBody CreateSubmissionRequest request);

    @GetMapping
    List<SubmissionResponse> getOwnHistory();

    @GetMapping("/{submissionId}")
    SubmissionResponse getOwnSubmission(@PathVariable UUID submissionId);
}
