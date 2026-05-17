package com.codex.growthjournal;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;

public final class UiMotion {
  private UiMotion() {
  }

  public static void staggerEntrance(View... views) {
    for (View view : views) {
      if (view == null) {
        continue;
      }
      view.setAlpha(1f);
      view.setTranslationY(0f);
      view.setTranslationX(0f);
      view.setScaleX(1f);
      view.setScaleY(1f);
    }
  }

  public static void nudge(View view) {
    if (view == null) {
      return;
    }

    ObjectAnimator scaleXUp = ObjectAnimator.ofFloat(view, View.SCALE_X, 1f, 1.02f);
    ObjectAnimator scaleYUp = ObjectAnimator.ofFloat(view, View.SCALE_Y, 1f, 1.02f);
    ObjectAnimator scaleXDown = ObjectAnimator.ofFloat(view, View.SCALE_X, 1.02f, 1f);
    ObjectAnimator scaleYDown = ObjectAnimator.ofFloat(view, View.SCALE_Y, 1.02f, 1f);

    AnimatorSet up = new AnimatorSet();
    up.playTogether(scaleXUp, scaleYUp);
    up.setDuration(180L);

    AnimatorSet down = new AnimatorSet();
    down.playTogether(scaleXDown, scaleYDown);
    down.setDuration(220L);

    AnimatorSet full = new AnimatorSet();
    full.playSequentially(up, down);
    full.setInterpolator(new AccelerateDecelerateInterpolator());
    full.start();
  }

  public static void pageFlip(View view, boolean forward) {
    if (view == null) {
      return;
    }
    view.setAlpha(1f);
    view.setTranslationX(0f);
    view.setScaleX(1f);
  }

  private static float dp(View view, int value) {
    return value * view.getResources().getDisplayMetrics().density;
  }
}
