package hei.school;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Grades export for the registrar's office (opened in Excel, semicolon separator).
 */
@RestController
public class CsvExport {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/exports/grades.csv")
    public ResponseEntity<String> export() {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT st.reference, st.full_name, st.email, st.cohort,"
                        + "       e.title, e.deadline, e.duration_minutes,"
                        + "       es.started_at, s.submitted_at, s.raw_points, e.max_points, "
                        + "(s.submitted_at::date > e.deadline) AS late "
                        + "FROM submission s "
                        + " JOIN student st ON st.id = s.student_id "
                        + " JOIN exercise e ON e.id = s.exercise_id "
                        + " LEFT JOIN exercise_start es "
                        + " ON es.exercise_id = s.exercise_id "
                        + " AND es.student_id = s.student_id "
                        + " ORDER BY st.full_name, e.deadline");

        StringBuilder csv = new StringBuilder();
        csv.append("reference;etudiant;email;promotion;exercice;echeance;soumis_le;en_retard;temps_utilise;note_sur_20\n");
        for (Map<String, Object> row : rows) {
            String tempsUtilise = "";

            if (row.get("duration_minutes") != null && row.get("started_at") != null) {
                java.time.LocalDateTime startedAt =
                        ((java.sql.Timestamp) row.get("started_at")).toLocalDateTime();

                java.time.LocalDateTime submittedAt =
                        ((java.sql.Timestamp) row.get("submitted_at")).toLocalDateTime();

                long minutes = java.time.Duration.between(startedAt, submittedAt).toMinutes();
                tempsUtilise = minutes + " min";
            }
            String note = "";
            if (row.get("raw_points") != null) {
                java.time.LocalDate deadline = row.get("deadline") == null ? null
                        : ((java.sql.Date) row.get("deadline")).toLocalDate();
                java.time.LocalDateTime submittedAt = ((java.sql.Timestamp) row.get("submitted_at")).toLocalDateTime();
                BigDecimal grade = GradeCalculator.penalizedGrade(
                        (BigDecimal) row.get("raw_points"), (BigDecimal) row.get("max_points"), deadline, submittedAt);
                note = grade.toPlainString().replace('.', ',');
            }
            csv.append(row.get("reference")).append(';')
                    .append(row.get("full_name")).append(';')
                    .append(row.get("email")).append(';')
                    .append(row.get("cohort")).append(';')
                    .append(row.get("title")).append(';')
                    .append(row.get("deadline") == null ? "" : row.get("deadline")).append(';')
                    .append(row.get("submitted_at")).append(';')
                    .append(Boolean.TRUE.equals(row.get("late")) ? "oui" : "non").append(';')
                    .append(tempsUtilise).append(';')
                    .append(note).append('\n');
        }

        return ResponseEntity.ok()
                .header("Content-Type", "text/csv; charset=UTF-8")
                .header("Content-Disposition", "attachment; filename=\"notes-kilasy.csv\"")
                .body(csv.toString());
    }
}
