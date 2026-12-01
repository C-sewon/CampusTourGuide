package com.example.myapplication;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.view.Surface;
import android.view.WindowManager;

/**
 * 폰이 바라보는 방향(북쪽에서 시계 방향 각도). 장소 안내 지도의 내 위치 점에 부채꼴로 보여 준다.
 * 방향 센서(Rotation Vector: 나침반 + 자이로 + 가속도)를 쓰고, 센서가 없는 폰이면 {@link #available()}가 false다.
 * 그때는 화면이 GPS의 걷는 방향을 대신 쓴다.
 * 화면이 보일 때만 켠다(start/stop). 너무 자주 다시 그리지 않게 3도 넘게 바뀌었을 때만 알린다.
 */
public final class TourHeading implements SensorEventListener {

    public interface Listener {
        void onHeading(float degrees);
    }

    /** 이만큼 바뀌어야 다시 알린다 (도) */
    static final float MIN_CHANGE = 3f;
    /** 흔들림을 줄이는 정도. 0에 가까울수록 부드럽고 느리다 */
    static final float SMOOTH = 0.25f;

    private final SensorManager sensors;
    private final Sensor rotation;
    private final WindowManager window;
    private final Listener listener;
    private final float[] matrix = new float[9];
    private final float[] remapped = new float[9];
    private final float[] angles = new float[3];
    private Float smoothed;
    /** 편각(진북 - 자북, 도). 위치를 받으면 SpotActivity가 넣는다. 모르면 0 */
    private volatile float declination;
    private Float lastSent;

    public TourHeading(Context context, Listener listener) {
        this.sensors = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        this.rotation = sensors == null ? null : sensors.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);
        this.window = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        this.listener = listener;
    }

    /** 방향 센서가 있는지 */
    public boolean available() {
        return rotation != null;
    }

    /** 이 위치의 편각. 나침반 값에 더해 진북 기준으로 맞춘다 */
    public void setDeclination(float degrees) {
        declination = degrees;
    }

    public void start() {
        if (rotation != null) sensors.registerListener(this, rotation, SensorManager.SENSOR_DELAY_UI);
    }

    public void stop() {
        if (rotation != null) sensors.unregisterListener(this);
        smoothed = null;
        lastSent = null;
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        SensorManager.getRotationMatrixFromVector(matrix, event.values);
        // 화면이 가로로 돌아가 있으면 축을 바꿔서, 화면 위쪽이 향한 방향을 잰다
        int x = SensorManager.AXIS_X, y = SensorManager.AXIS_Y;
        switch (window == null ? Surface.ROTATION_0 : window.getDefaultDisplay().getRotation()) {
            case Surface.ROTATION_90: x = SensorManager.AXIS_Y; y = SensorManager.AXIS_MINUS_X; break;
            case Surface.ROTATION_180: x = SensorManager.AXIS_MINUS_X; y = SensorManager.AXIS_MINUS_Y; break;
            case Surface.ROTATION_270: x = SensorManager.AXIS_MINUS_Y; y = SensorManager.AXIS_X; break;
            default: break;
        }
        SensorManager.remapCoordinateSystem(matrix, x, y, remapped);
        SensorManager.getOrientation(remapped, angles);
        float azimuth = trueNorth((float) Math.toDegrees(angles[0]), declination);

        smoothed = smoothed == null ? azimuth : smooth(smoothed, azimuth, SMOOTH);
        if (lastSent == null || difference(lastSent, smoothed) >= MIN_CHANGE) {
            lastSent = smoothed;
            listener.onHeading(smoothed);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // 정확도가 낮으면 폰을 8자로 흔들어 맞추도록 가이드에서 안내한다
    }

    // ---------- 각도 계산 (단위 테스트: TourHeadingTest) ----------

    /** 자북 기준 방향에 편각을 더해 진북 기준으로. 예: 자북 90도, 편각 -8도 → 82도 */
    static float trueNorth(float magnetic, float declination) {
        return normalize(magnetic + declination);
    }

    /** 0 이상 360 미만으로 */
    static float normalize(float degrees) {
        float d = degrees % 360f;
        return d < 0 ? d + 360f : d;
    }

    /** 두 방향의 차이 (0~180도). 359도와 1도는 2도 차이 */
    static float difference(float a, float b) {
        float d = Math.abs(normalize(a) - normalize(b));
        return d > 180f ? 360f - d : d;
    }

    /** prev에서 next 쪽으로 alpha만큼 다가간 방향. 359도 → 1도처럼 북쪽을 지날 때 짧은 쪽으로 돈다 */
    static float smooth(float prev, float next, float alpha) {
        float delta = normalize(next) - normalize(prev);
        if (delta > 180f) delta -= 360f;
        if (delta < -180f) delta += 360f;
        return normalize(prev + delta * alpha);
    }
}
