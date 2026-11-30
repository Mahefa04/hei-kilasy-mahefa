package hei.school;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class GradeCalculator {

    private GradeCalculator() {
    }

    public static BigDecimal penalizedGrade(BigDecimal rawPoints, BigDecimal maxPoints,
                                            LocalDate deadline, LocalDateTime submittedAt) {
        long minutesLate = deadline == null ? 0
                : Duration.between(deadline.plusDays(1).atStartOfDay(), submittedAt).toMinutes();
        long daysLate = minutesLate <= 0 ? 0 : (minutesLate + 1439) / 1440;
        /**
         * if (minutesLate <= 0) {
         *     daysLate = 0;                         // pas de retard
         * } else {
         *     daysLate = (minutesLate + 1439) / 1440;   // retard : on calcule les jours
         * }
         */
        BigDecimal penalty = BigDecimal.valueOf(Math.min(daysLate, 5)).multiply(new BigDecimal("0.1"));
        BigDecimal grade = rawPoints.multiply(new BigDecimal("20"))
                .multiply(BigDecimal.ONE.subtract(penalty))
                .divide(maxPoints, 1, RoundingMode.HALF_UP);
        return grade.max(BigDecimal.ZERO);
    }
}