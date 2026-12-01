package com.example.myapplication;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** 바라보는 방향 계산: 북쪽(0도/360도)을 지날 때도 짧은 쪽으로 계산되는지 */
public class TourHeadingTest {

    private static final float EPS = 0.01f;

    @Test
    public void normalize_wrapsInto0to360() {
        assertEquals(350f, TourHeading.normalize(-10f), EPS);
        assertEquals(10f, TourHeading.normalize(370f), EPS);
        assertEquals(0f, TourHeading.normalize(360f), EPS);
    }

    @Test
    public void difference_crossesNorth() {
        assertEquals(2f, TourHeading.difference(359f, 1f), EPS);
        assertEquals(180f, TourHeading.difference(0f, 180f), EPS);
        assertEquals(30f, TourHeading.difference(100f, 70f), EPS);
    }

    @Test
    public void trueNorth_addsDeclination() {
        // 청주 편각 약 -8도: 나침반이 90도(동쪽)를 가리키면 지도 기준으로는 82도
        assertEquals(82f, TourHeading.trueNorth(90f, -8f), EPS);
        assertEquals(355f, TourHeading.trueNorth(3f, -8f), EPS);
    }

    @Test
    public void smooth_turnsTheShortWay() {
        // 350도에서 10도로: 20도 차이를 반만 → 0도 (거꾸로 170도 쪽으로 돌지 않음)
        assertEquals(0f, TourHeading.smooth(350f, 10f, 0.5f), EPS);
        assertEquals(12.5f, TourHeading.smooth(10f, 380f, 0.25f), EPS);  // 380도 = 20도
        assertEquals(90f, TourHeading.smooth(80f, 100f, 0.5f), EPS);
    }
}
