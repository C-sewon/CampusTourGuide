package com.example.myapplication;

import java.util.HashMap;
import java.util.Map;

/**
 * 카드 장소 사진 (장소 번호 → 사진). 사진은 팀이 캠퍼스에서 직접 찍었다 (12/1, res/drawable-nodpi/card_photo_*.jpg).
 * 장소 번호는 서버 시드 데이터(app/tour_data.py)와 같다. 사진이 없는 장소는 0.
 */
public final class CardPhotos {

    private static final Map<Integer, Integer> PHOTOS = new HashMap<>();

    static {
        PHOTOS.put(4, R.drawable.card_photo_social);   // 사회과학대 입구
        PHOTOS.put(6, R.drawable.card_photo_library);  // 도서관 뒤편
        PHOTOS.put(7, R.drawable.card_photo_solmot);   // 솔못
        PHOTOS.put(8, R.drawable.card_photo_gaesin);   // 개신문화관
        PHOTOS.put(10, R.drawable.card_photo_museum);  // 박물관
        PHOTOS.put(11, R.drawable.card_photo_stage);   // 야외공연장
    }

    private CardPhotos() {}

    /** 이 장소의 사진 리소스. 없으면 0 */
    public static int forSpot(int spotId) {
        Integer res = PHOTOS.get(spotId);
        return res == null ? 0 : res;
    }
}
