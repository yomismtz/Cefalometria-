package com.cefalo.angulos;

import java.util.Arrays;
import java.util.List;

/**
 * Portaciones puras de algoritmos de la versión web para uso y pruebas Android.
 * No contiene UI ni persistencia. Las unidades y límites se conservan explícitos.
 */
public final class WebParityCalculations {
    private WebParityCalculations() {}

    public static final class LittleResult {
        public final double[] segmentsPx;
        public final Double totalPx;
        private LittleResult(double[] segmentsPx, Double totalPx) {
            this.segmentsPx = segmentsPx;
            this.totalPx = totalPx;
        }
    }

    /** Suma los cinco segmentos entre seis contactos; no convierte px a mm. */
    public static LittleResult little(double[][] points) {
        if (points == null || points.length != 6) throw new IllegalArgumentException("Se requieren seis puntos P1–P6.");
        double[] segments = new double[5];
        double sum = 0;
        for (int i = 0; i < 6; i++) {
            if (points[i] == null || points[i].length != 2
                    || !Double.isFinite(points[i][0]) || !Double.isFinite(points[i][1])) {
                return new LittleResult(segments, null);
            }
            if (i > 0) {
                segments[i - 1] = Math.hypot(points[i][0] - points[i - 1][0],
                        points[i][1] - points[i - 1][1]);
                sum += segments[i - 1];
            }
        }
        return new LittleResult(segments, sum);
    }

    private static final double[] MOYERS_INcisor_SUMS =
            {19.5,20.0,20.5,21.0,21.5,22.0,22.5,23.0,23.5,24.0,24.5,25.0,25.5};
    private static final double[] MOYERS_MALE =
            {20.3,20.5,20.8,21.0,21.3,21.5,21.8,22.0,22.3,22.5,22.8,23.0,23.3};
    private static final double[] MOYERS_FEMALE_UPPER =
            {20.4,20.5,20.6,20.8,20.9,21.0,21.2,21.3,21.5,21.6,21.8,21.9,22.1};
    private static final double[] MOYERS_FEMALE_LOWER =
            {19.6,19.8,20.1,20.3,20.6,20.8,21.1,21.3,21.6,21.9,22.1,22.4,22.7};

    /** Predicción Moyers percentil 75; interpola dentro de 19.5–25.5 mm, sin extrapolar. */
    public static double moyers75(double incisorSumMm, String sex, String arch) {
        if (!Double.isFinite(incisorSumMm)) throw new IllegalArgumentException("Suma incisiva no válida.");
        if (!"Masculino".equals(sex) && !"Femenino".equals(sex))
            throw new IllegalArgumentException("Selecciona sexo válido.");
        if (!"superior".equals(arch) && !"inferior".equals(arch))
            throw new IllegalArgumentException("Selecciona arcada válida.");
        if (incisorSumMm < 19.5 || incisorSumMm > 25.5)
            throw new IllegalArgumentException("La suma incisiva está fuera del rango tabulado (19.5–25.5 mm).");
        double[] table = "Masculino".equals(sex) ? MOYERS_MALE
                : ("superior".equals(arch) ? MOYERS_FEMALE_UPPER : MOYERS_FEMALE_LOWER);
        for (int i = 0; i < MOYERS_INcisor_SUMS.length; i++) {
            if (Math.abs(incisorSumMm - MOYERS_INcisor_SUMS[i]) < 1e-8) return table[i];
            if (i < MOYERS_INcisor_SUMS.length - 1
                    && incisorSumMm > MOYERS_INcisor_SUMS[i]
                    && incisorSumMm < MOYERS_INcisor_SUMS[i + 1]) {
                double t = (incisorSumMm - MOYERS_INcisor_SUMS[i]) / 0.5;
                return Math.round((table[i] + t * (table[i + 1] - table[i])) * 100.0) / 100.0;
            }
        }
        throw new IllegalArgumentException("No se pudo interpolar la tabla Moyers.");
    }

    private static final double[] NOLLA_AGES =
            {3,4,5,6,7,8,9,10,11,12,13,14,15};
    private static final double[] NOLLA_FEMALE =
            {19.0,19.7,26.1,31.7,39.5,47.2,53.8,58.9,63.0,65.9,67.9,68.9,69.4};
    private static final double[] NOLLA_MALE =
            {15.0,15.5,19.4,24.4,30.2,37.2,45.7,51.2,57.1,61.0,64.3,66.6,68.1};

    public static final class NollaEstimate {
        public final double decimalAge;
        public final int years;
        public final int months;
        public NollaEstimate(double decimalAge, int years, int months) {
            this.decimalAge = decimalAge; this.years = years; this.months = months;
        }
    }

    /** Suma exactamente siete estadios de Nolla válidos (0–10). */
    public static int sumNollaStages(List<Integer> stages) {
        if (stages == null || stages.size() != 7)
            throw new IllegalArgumentException("El análisis requiere exactamente siete dientes.");
        int sum = 0;
        for (Integer stage : stages) {
            if (stage == null || stage < 0 || stage > 10)
                throw new IllegalArgumentException("Cada estadio debe estar entre 0 y 10.");
            sum += stage;
        }
        return sum;
    }

    /** Interpolación de edad dental Nolla; null fuera de la tabla, sin extrapolación. */
    public static NollaEstimate estimateNollaAge(double score, String sex) {
        if (!Double.isFinite(score)) throw new IllegalArgumentException("Puntaje no válido.");
        if (!"Femenino".equals(sex) && !"Masculino".equals(sex))
            throw new IllegalArgumentException("Selecciona sexo válido.");
        double[] table = "Femenino".equals(sex) ? NOLLA_FEMALE : NOLLA_MALE;
        if (score < table[0] || score > table[table.length - 1]) return null;
        for (int i = 0; i < table.length; i++) {
            if (Math.abs(score - table[i]) < 1e-9) return new NollaEstimate(NOLLA_AGES[i], (int) NOLLA_AGES[i], 0);
            if (i < table.length - 1 && score > table[i] && score < table[i + 1]) {
                double age = NOLLA_AGES[i] + (score - table[i]) / (table[i + 1] - table[i]);
                int years = (int) age;
                int months = (int) ((age - years) * 12.0 + 1e-9);
                return new NollaEstimate(age, years, months);
            }
        }
        return null;
    }

    public static double calibratePixelsPerMm(double pixelDistance, double knownMm) {
        if (!Double.isFinite(pixelDistance) || pixelDistance <= 0
                || !Double.isFinite(knownMm) || knownMm <= 0)
            throw new IllegalArgumentException("Las distancias de calibración deben ser positivas y finitas.");
        return pixelDistance / knownMm;
    }

    public static double incisorHeightMm(double[] gingival, double[] incisal, double pixelsPerMm) {
        if (gingival == null || incisal == null) return Double.NaN;
        if (gingival.length != 2 || incisal.length != 2
                || !Double.isFinite(pixelsPerMm) || pixelsPerMm <= 0)
            throw new IllegalArgumentException("Puntos y escala de calibración no válidos.");
        for (double v : Arrays.copyOf(gingival, 2)) if (!Double.isFinite(v)) throw new IllegalArgumentException("Coordenadas no válidas.");
        for (double v : Arrays.copyOf(incisal, 2)) if (!Double.isFinite(v)) throw new IllegalArgumentException("Coordenadas no válidas.");
        return Math.hypot(incisal[0] - gingival[0], incisal[1] - gingival[1]) / pixelsPerMm;
    }

    public static double moyersDiscrepancy(double availableMm, double requiredMm) {
        if (!Double.isFinite(availableMm) || !Double.isFinite(requiredMm))
            throw new IllegalArgumentException("Las medidas deben ser finitas.");
        return Math.round((availableMm - requiredMm) * 100.0) / 100.0;
    }
}
