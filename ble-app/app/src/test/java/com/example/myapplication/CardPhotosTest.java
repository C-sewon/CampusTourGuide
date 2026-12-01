package com.example.myapplication;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;

import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

/** 카드 장소 6곳 모두 사진이 있는지 (앱 기본 목록 기준). 장소 번호가 바뀌면 여기서 알 수 있다 */
public class CardPhotosTest {

    @Test
    public void everyCardSpotHasPhoto() throws IOException {
        String json = new String(Files.readAllBytes(Paths.get("src/main/assets/" + TourData.DEFAULT_ASSET)),
                StandardCharsets.UTF_8);
        List<HomeApi.Course> courses = TourData.parse(json);
        assertNotNull(courses);
        List<HomeApi.Spot> cards = TourCards.cardSpots(courses);
        assertEquals(6, cards.size());
        for (HomeApi.Spot s : cards) assertNotEquals(s.name + " 사진이 없음", 0, CardPhotos.forSpot(s.id));
    }

    @Test
    public void noPhotoForOtherSpots() {
        assertEquals(0, CardPhotos.forSpot(1));  // 정문
    }
}
