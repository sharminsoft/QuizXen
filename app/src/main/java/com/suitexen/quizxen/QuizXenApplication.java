package com.suitexen.quizxen;

import android.app.Application;
import com.suitexen.quizxen.utils.CloudinaryConfig;

public class QuizXenApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // Initialize Cloudinary
        CloudinaryConfig.initialize(this);
    }
}