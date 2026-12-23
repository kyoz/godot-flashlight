package vn.kyoz.godot.flashlight;

import android.app.Activity;
import android.content.Context;
import android.hardware.Camera;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;

import org.godotengine.godot.Godot;
import org.godotengine.godot.plugin.GodotPlugin;
import org.godotengine.godot.plugin.SignalInfo;
import org.godotengine.godot.plugin.UsedByGodot;

import java.util.HashSet;
import java.util.Set;

public class Flashlight extends GodotPlugin {
    private static final String TAG = "GodotFlashlight";
    private Camera camera; // Only for Android 5 and older
    private boolean isTorchOn = false;


    public Flashlight(Godot godot) {
        super(godot);
    }

    @NonNull
    @Override
    public String getPluginName() {
        return "Flashlight";
    }


    @NonNull
    @Override
    public Set<SignalInfo> getPluginSignals() {
        Set<SignalInfo> signals = new HashSet<>();

        signals.add(new SignalInfo("flashlight_error", String.class));

        return signals;
    }

    @UsedByGodot
    public void toggle(boolean state) {
        Log.d(TAG, "called toggle()");

        try {
            setTorch(state);
        } catch (Exception e) {
            String message = e.getMessage() != null ? e.getMessage() : e.toString();
            Log.e(TAG, message);
            emitSignal("flashlight_error", message);
        }
    }

    // Don't leave the flashlight on after the game is closed
    @Override
    public void onMainDestroy() {
        if (isTorchOn) {
            try {
                setTorch(false);
            } catch (Exception e) {
                Log.e(TAG, "Can't turn off the flashlight", e);
            }
        }

        super.onMainDestroy();
    }

    private synchronized void setTorch(boolean state) throws Exception {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Activity activity = getActivity();
            if (activity == null) {
                throw new IllegalStateException("The app is not ready");
            }

            CameraManager cameraManager = (CameraManager) activity.getSystemService(Context.CAMERA_SERVICE);
            cameraManager.setTorchMode(findCameraWithFlash(cameraManager), state);
            isTorchOn = state;
        } else {
            setTorchLegacy(state);
        }
    }

    // The first camera doesn't always have a flash. Prefer the one on the back.
    private String findCameraWithFlash(CameraManager cameraManager) throws Exception {
        String result = null;

        for (String id : cameraManager.getCameraIdList()) {
            CameraCharacteristics info = cameraManager.getCameraCharacteristics(id);

            if (!Boolean.TRUE.equals(info.get(CameraCharacteristics.FLASH_INFO_AVAILABLE))) {
                continue;
            }

            Integer facing = info.get(CameraCharacteristics.LENS_FACING);
            if (facing != null && facing == CameraCharacteristics.LENS_FACING_BACK) {
                return id;
            }

            if (result == null) {
                result = id;
            }
        }

        if (result == null) {
            throw new IllegalStateException("This device doesn't have a flashlight");
        }

        return result;
    }

    private void setTorchLegacy(boolean state) {
        if (state == isTorchOn) {
            return;
        }

        if (!state) {
            releaseCamera();
            return;
        }

        try {
            camera = Camera.open();
            if (camera == null) {
                throw new IllegalStateException("This device doesn't have a flashlight");
            }

            Camera.Parameters params = camera.getParameters();
            params.setFlashMode(Camera.Parameters.FLASH_MODE_TORCH);
            camera.setParameters(params);
            camera.startPreview();
            isTorchOn = true;
        } catch (RuntimeException e) {
            // Or other apps can't use the camera
            releaseCamera();
            throw e;
        }
    }

    private void releaseCamera() {
        isTorchOn = false;

        if (camera != null) {
            // This also turns off the flashlight
            camera.release();
            camera = null;
        }
    }
}
