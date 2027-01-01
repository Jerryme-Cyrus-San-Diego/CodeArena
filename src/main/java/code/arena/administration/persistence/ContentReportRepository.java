package code.arena.administration.persistence;

import code.arena.administration.domain.ContentReport;

import java.util.List;
import java.util.UUID;

public interface ContentReportRepository {

    List<ContentReport> findOpenReports();

    ContentReport save(ContentReport report);
}
