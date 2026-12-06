package com.pwawrapper.template.ui;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.os.Build;
import android.util.TypedValue;
import android.view.View;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.webkit.WebView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;

import com.pwawrapper.template.Constants;
import com.pwawrapper.template.R;

public class UIManager {
    // Instance variables
    private Activity activity;
    private WebView webView;
    private ProgressBar progressSpinner;
    private ProgressBar progressBar;
    private LinearLayout offlineContainer;
    private boolean pageLoaded = false;

    public UIManager(Activity activity) {
        this.activity = activity;
        this.progressBar = (ProgressBar) activity.findViewById(R.id.progressBar);
        this.progressSpinner = (ProgressBar) activity.findViewById(R.id.progressSpinner);
        this.offlineContainer = (LinearLayout) activity.findViewById(R.id.offlineContainer);
        this.webView = (WebView) activity.findViewById(R.id.webView);

        // set click listener for offline-screen
        offlineContainer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                webView.loadUrl(Constants.getWebAppUrl());
                setOffline(false);
            }
        });
    }

    // Set Loading Progress for ProgressBar
    public void setLoadingProgress(int progress) {
        // set progress in UI
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            progressBar.setProgress(progress, true);
        } else {
            progressBar.setProgress(progress);
        }
        // hide ProgressBar if not applicable
        if (progress >= 0 && progress < 100) {
            progressBar.setVisibility(View.VISIBLE);
        } else {
            progressBar.setVisibility(View.INVISIBLE);
        }
        // get app screen back if loading is almost complete
        if (progress >= Constants.PROGRESS_THRESHOLD && !pageLoaded) {
            setLoading(false);
        }
    }

    // Show loading animation screen while app is loading/caching the first time
    public void setLoading(boolean isLoading) {
        if (isLoading) {
            progressSpinner.setVisibility(View.VISIBLE);
            webView.animate().translationX(Constants.SLIDE_EFFECT).alpha(0.5F).setInterpolator(new AccelerateInterpolator()).start();
        } else {
            webView.setTranslationX(Constants.SLIDE_EFFECT * -1);
            webView.animate().translationX(0).alpha(1F).setInterpolator(new DecelerateInterpolator()).start();
            progressSpinner.setVisibility(View.INVISIBLE);
        }
        pageLoaded = !isLoading;
    }

    // handle visibility of offline screen
    public void setOffline(boolean offline) {
        if (offline) {
            setLoadingProgress(100);
            webView.setVisibility(View.INVISIBLE);
            offlineContainer.setVisibility(View.VISIBLE);
        } else {
            webView.setVisibility(View.VISIBLE);
            offlineContainer.setVisibility(View.INVISIBLE);
        }
    }

    // set icon in recent activity view to a white one to be visible in the app bar
    public void changeRecentAppsIcon() {
      // Resolve the theme attribute (?attr/colorPrimary), not R.color.colorPrimary
      TypedValue typedValue = new TypedValue();
      activity.getTheme().resolveAttribute(androidx.appcompat.R.attr.colorPrimary, typedValue, true);
      // Alternatively, if you want a direct color resource:
      // int color = ContextCompat.getColor(activity, R.color.colorPrimary);
      int color = typedValue.data;
      String appName = activity.getString(R.string.app_name);
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          ActivityManager.TaskDescription description = new ActivityManager.TaskDescription.Builder().build();
          description.setLabel(appName);
          description.setIcon(R.drawable.ic_appbar);
          description.setPrimaryColor(color);
          activity.setTaskDescription(description);
      } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
          // API 28+ accepts the drawable resource ID directly (supports VectorDrawables)
          ActivityManager.TaskDescription description = new ActivityManager.TaskDescription(appName, R.drawable.ic_appbar, color);
          activity.setTaskDescription(description);
      } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
          // Safely convert any Drawable (including VectorDrawable) to a Bitmap
          Drawable drawable = ContextCompat.getDrawable(activity, R.drawable.ic_appbar);
          Bitmap iconWhite = null;
          if (drawable != null) {
              iconWhite = Bitmap.createBitmap(drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight(),Bitmap.Config.ARGB_8888);
              Canvas canvas = new Canvas(iconWhite);
              drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
              drawable.draw(canvas);
          }
          ActivityManager.TaskDescription description = new ActivityManager.TaskDescription(appName, iconWhite, color);
          activity.setTaskDescription(description);
          // Do NOT call iconWhite.recycle() here; let the GC reclaim it after IPC finishes.
      }
  }
}
