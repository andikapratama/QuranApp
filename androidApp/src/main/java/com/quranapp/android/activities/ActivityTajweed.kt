package com.quranapp.android.activities

import android.os.Bundle
import android.view.View
import androidx.activity.compose.setContent
import com.quranapp.android.activities.base.BaseActivity
import com.quranapp.android.screens.tajweed.TajweedRouteExtras
import com.quranapp.android.screens.tajweed.TajweedScreen
import com.quranapp.android.theme.QuranAppTheme

class ActivityTajweed : BaseActivity() {
    override fun getLayoutResource() = 0

    override fun onActivityInflated(activityView: View, savedInstanceState: Bundle?) {
        val initialLessonId = intent?.getStringExtra(TajweedRouteExtras.LESSON_ID)
        val initialQuizCategoryId = intent?.getStringExtra(TajweedRouteExtras.QUIZ_CATEGORY_ID)
        val startQuiz = intent?.getBooleanExtra(TajweedRouteExtras.START_QUIZ, false) ?: false

        setContent {
            QuranAppTheme {
                TajweedScreen(
                    initialLessonId = initialLessonId,
                    initialQuizCategoryId = initialQuizCategoryId,
                    startQuiz = startQuiz,
                )
            }
        }
    }
}
