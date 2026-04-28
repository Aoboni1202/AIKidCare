package com.example.aikidcare;

import android.content.Context;
import android.graphics.Bitmap;

import org.tensorflow.lite.support.image.TensorImage;
import org.tensorflow.lite.task.vision.classifier.ImageClassifier;
import org.tensorflow.lite.task.vision.classifier.Classifications;

import java.io.IOException;
import java.util.List;

public class MoodClassifier {
    private final ImageClassifier imageClassifier;

    public MoodClassifier(Context context) {
        try {
            imageClassifier = ImageClassifier.createFromFile(context, "emotion_model.tflite");
        } catch (IOException e) {
            throw new RuntimeException("Failed to load model", e);
        }
    }

    public String detectMood(Bitmap bitmap) {
        TensorImage image = TensorImage.fromBitmap(bitmap);
        List<Classifications> results = imageClassifier.classify(image);
        if (!results.isEmpty() && !results.get(0).getCategories().isEmpty()) {
            return results.get(0).getCategories().get(0).getLabel();
        }
        return "Unknown";
    }
}
