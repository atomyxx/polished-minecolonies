package dev.afana.minecoloniesbeauty.students;
public final class StudentProgress {
    public static double trainingScore(int primary, int secondary, boolean twoSkills) {
        return twoSkills ? (primary + secondary / 2.0) / 2.0 : primary;
    }
    public static double fraction(double xp, double required) {
        return !Double.isFinite(xp) || !Double.isFinite(required) || required <= 0 ? 0 : Math.max(0,Math.min(1,xp / required));
    }
    public static String number(double value) {
        return java.math.BigDecimal.valueOf(Double.isFinite(value) ? Math.max(0,value) : 0)
            .setScale(2, java.math.RoundingMode.DOWN).stripTrailingZeros().toPlainString();
    }
    private StudentProgress() { }
}
