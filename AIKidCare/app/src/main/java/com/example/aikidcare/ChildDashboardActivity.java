package com.example.aikidcare;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.AssetFileDescriptor;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Size;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;

import org.tensorflow.lite.Interpreter;

import java.io.FileInputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.Arrays;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChildDashboardActivity extends AppCompatActivity {

    private static final int CAMERA_PERMISSION_REQUEST_CODE = 1001;
    private static final int NUM_CLASSES = 3;
    private static final int MODEL_IMAGE_WIDTH = 48;
    private static final int MODEL_IMAGE_HEIGHT = 48;
    private static final int MODEL_IMAGE_CHANNELS = 3;

    private PreviewView previewView;
    private TextView tvMoodResult;
    private Button btnDetectMood;
    private Interpreter tflite;
    private ExecutorService cameraExecutor;
    private boolean isCameraStarted = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_child_dashboard);

        previewView = findViewById(R.id.my_preview_view);
        tvMoodResult = findViewById(R.id.tv_mood_result);
        btnDetectMood = findViewById(R.id.btn_detect_mood);

        cameraExecutor = Executors.newSingleThreadExecutor();

        setupImageClassifier();

        btnDetectMood.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {
                if (!isCameraStarted) {
                    previewView.setVisibility(android.view.View.VISIBLE);
                    tvMoodResult.setVisibility(android.view.View.VISIBLE);
                    startCamera();
                    isCameraStarted = true;
                }
            } else {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.CAMERA},
                        CAMERA_PERMISSION_REQUEST_CODE);
            }
        });
    }

    private void setupImageClassifier() {
        try {
            tflite = new Interpreter(loadModelFile("emotion_model.tflite"));
        } catch (Exception e) {
            Toast.makeText(this, "Model load failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private MappedByteBuffer loadModelFile(String modelPath) throws Exception {
        AssetFileDescriptor fileDescriptor = getAssets().openFd(modelPath);
        FileInputStream inputStream = new FileInputStream(fileDescriptor.getFileDescriptor());
        FileChannel fileChannel = inputStream.getChannel();
        long startOffset = fileDescriptor.getStartOffset();
        long declaredLength = fileDescriptor.getDeclaredLength();
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                CameraSelector cameraSelector = new CameraSelector.Builder()
                        .requireLensFacing(CameraSelector.LENS_FACING_FRONT)
                        .build();

                ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                        .setTargetResolution(new Size(128, 128)) // Faster inference
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();

                imageAnalysis.setAnalyzer(cameraExecutor, this::analyzeImage);

                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalysis);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void analyzeImage(ImageProxy imageProxy) {
        Bitmap bitmap = com.example.aikidcare.ImageUtils.imageProxyToBitmap(imageProxy);
        if (bitmap != null) {
            bitmap = Bitmap.createScaledBitmap(bitmap, MODEL_IMAGE_WIDTH, MODEL_IMAGE_HEIGHT, true);
            ByteBuffer inputBuffer = convertBitmapToByteBuffer(bitmap);
            float[][] output = new float[1][NUM_CLASSES];

            // Run inference in background thread
            if (tflite != null) tflite.run(inputBuffer, output);

            // Post result to UI thread
            runOnUiThread(() -> showResult(output));
        }
        imageProxy.close();
    }

    private ByteBuffer convertBitmapToByteBuffer(Bitmap bitmap) {
        ByteBuffer buffer = ByteBuffer.allocateDirect(4 * MODEL_IMAGE_WIDTH * MODEL_IMAGE_HEIGHT * MODEL_IMAGE_CHANNELS);
        buffer.order(ByteOrder.nativeOrder());
        int[] pixels = new int[MODEL_IMAGE_WIDTH * MODEL_IMAGE_HEIGHT];
        bitmap.getPixels(pixels, 0, MODEL_IMAGE_WIDTH, 0, 0, MODEL_IMAGE_WIDTH, MODEL_IMAGE_HEIGHT);

        for (int pixel : pixels) {
            float r = ((pixel >> 16) & 0xFF) / 255f;
            float g = ((pixel >> 8) & 0xFF) / 255f;
            float b = (pixel & 0xFF) / 255f;
            buffer.putFloat(r);
            buffer.putFloat(g);
            buffer.putFloat(b);
        }
        buffer.rewind();
        return buffer;
    }

    private void showResult(float[][] output) {
        int maxIndex = 0;
        float maxProb = output[0][0];
        for (int i = 1; i < output[0].length; i++) {
            if (output[0][i] > maxProb) {
                maxProb = output[0][i];
                maxIndex = i;
            }
        }

        String label = getLabelFromIndex(maxIndex);
        tvMoodResult.setText("Detected Mood: " + label);

        switch (label.toLowerCase()) {
            case "happy":
                startActivity(new Intent(this, StoryActivity.class));
                break;
            case "sad":
                //Toast.makeText(this, "Feeling sad? Play outdoor game 🏃‍♂️", Toast.LENGTH_SHORT).show();
                //startActivity(new Intent(this, OutdoorActivity.class));
                break;
            case "angry":
                // Toast.makeText(this, "Angry? Try meditation! 😡", Toast.LENGTH_SHORT).show();
                // startActivity(new Intent(this, MeditationActivity.class));
                break;
            default:
                Toast.makeText(this, "Mood unclear. Try again!", Toast.LENGTH_SHORT).show();
                break;
        }
    }

    private String getLabelFromIndex(int index) {
        String[] labels = {"angry", "happy", "sad"};
        return (index >= 0 && index < labels.length) ? labels[index] : "unknown";
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cameraExecutor != null) cameraExecutor.shutdown();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE &&
                grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            btnDetectMood.performClick();
        }
    }
}
