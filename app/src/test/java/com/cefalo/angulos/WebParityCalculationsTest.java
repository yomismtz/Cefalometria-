package com.cefalo.angulos;

import org.junit.Test;
import java.util.Arrays;
import static org.junit.Assert.*;

public class WebParityCalculationsTest {
    @Test public void littleSumsFiveSegmentsWithoutInventingMm() {
        WebParityCalculations.LittleResult r = WebParityCalculations.little(new double[][]{
                {0,0},{3,4},{6,8},{9,12},{12,16},{15,20}
        });
        assertEquals(25.0, r.totalPx, 1e-9);
        for (double segment : r.segmentsPx) assertEquals(5.0, segment, 1e-9);
    }
    @Test public void moyersUsesSexAndArchSpecificTableAndInterpolation() {
        assertEquals(20.3, WebParityCalculations.moyers75(19.5,"Masculino","superior"),1e-9);
        assertEquals(19.6, WebParityCalculations.moyers75(19.5,"Femenino","inferior"),1e-9);
        assertEquals(20.4, WebParityCalculations.moyers75(19.5,"Femenino","superior"),1e-9);
    }
    @Test(expected=IllegalArgumentException.class)
    public void moyersDoesNotExtrapolate() {
        WebParityCalculations.moyers75(26,"Femenino","superior");
    }
    @Test public void nollaSumsSevenStagesAndInterpolatesAge() {
        assertEquals(28, WebParityCalculations.sumNollaStages(Arrays.asList(4,4,4,4,4,4,4)));
        WebParityCalculations.NollaEstimate estimate =
                WebParityCalculations.estimateNollaAge(19.7,"Femenino");
        assertNotNull(estimate);
        assertEquals(4.0, estimate.decimalAge, 1e-9);
        assertNull(WebParityCalculations.estimateNollaAge(14.9,"Masculino"));
    }
    @Test public void incisorHeightUsesCalibration() {
        double scale = WebParityCalculations.calibratePixelsPerMm(20,10);
        assertEquals(25.0, WebParityCalculations.incisorHeightMm(
                new double[]{0,0}, new double[]{30,40}, scale),1e-9);
    }
    @Test public void discrepancyIsAvailableMinusRequired() {
        assertEquals(-1.25, WebParityCalculations.moyersDiscrepancy(22.5,23.75),1e-9);
    }
}
