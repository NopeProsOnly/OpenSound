package com.nopeprosonly.opensound;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Vibrator;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
public class SettingsActivity extends Activity {
    private int currentCols = 2;
    private LinearLayout opt2;
    private LinearLayout opt3;
    private LinearLayout opt4;
    private LinearLayout opt5;
    private LinearLayout previewContainer;
    private TextView tvPreviewTitle;
    private TextView txtLbl2;
    private TextView txtLbl3;
    private TextView txtLbl4;
    private TextView txtLbl5;
    private TextView txtNum2;
    private TextView txtNum3;
    private TextView txtNum4;
    private TextView txtNum5;

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_settings);
        final View viewFindViewById = findViewById(R.id.settings_top_bar);
        View viewFindViewById2 = findViewById(R.id.settings_root);
        int identifier = getResources().getIdentifier("status_bar_height", "dimen", "android");
        int dimensionPixelSize = identifier > 0 ? getResources().getDimensionPixelSize(identifier) : 0;
        if (dimensionPixelSize > 0 && viewFindViewById != null) {
            viewFindViewById.setMinimumHeight(((int) ((64.0f * getResources().getDisplayMetrics().density) + 0.5f)) + dimensionPixelSize);
            viewFindViewById.setPadding((int) ((getResources().getDisplayMetrics().density * 16.0f) + 0.5f), dimensionPixelSize, (int) ((getResources().getDisplayMetrics().density * 16.0f) + 0.5f), 0);
        }
        if (viewFindViewById2 != null) {
            viewFindViewById2.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() { // from class: com.nopeprosonly.opensound.SettingsActivity.1
                @Override // android.view.View.OnApplyWindowInsetsListener
                public WindowInsets onApplyWindowInsets(View view, WindowInsets windowInsets) {
                    int systemWindowInsetTop = windowInsets.getSystemWindowInsetTop();
                    int systemWindowInsetBottom = windowInsets.getSystemWindowInsetBottom();
                    int systemWindowInsetLeft = windowInsets.getSystemWindowInsetLeft();
                    int systemWindowInsetRight = windowInsets.getSystemWindowInsetRight();
                    if (viewFindViewById != null && systemWindowInsetTop > 0) {
                        viewFindViewById.setMinimumHeight(((int) ((64.0f * SettingsActivity.this.getResources().getDisplayMetrics().density) + 0.5f)) + systemWindowInsetTop);
                        viewFindViewById.setPadding(systemWindowInsetLeft + ((int) ((SettingsActivity.this.getResources().getDisplayMetrics().density * 16.0f) + 0.5f)), systemWindowInsetTop, systemWindowInsetRight + ((int) ((SettingsActivity.this.getResources().getDisplayMetrics().density * 16.0f) + 0.5f)), 0);
                    }
                    view.setPadding(0, 0, 0, systemWindowInsetBottom);
                    return windowInsets;
                }
            });
        }
        Button button = (Button) findViewById(R.id.btn_settings_back);
        if (button != null) {
            button.setOnClickListener(new View.OnClickListener() { // from class: com.nopeprosonly.opensound.SettingsActivity.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    SettingsActivity.this.finish();
                }
            });
            button.setOnTouchListener(new View.OnTouchListener() { // from class: com.nopeprosonly.opensound.SettingsActivity.3
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View view, MotionEvent motionEvent) {
                    int action = motionEvent.getAction();
                    if (action == 0) {
                        view.setAlpha(0.65f);
                        return false;
                    }
                    if (action == 1 || action == 3) {
                        view.setAlpha(1.0f);
                        return false;
                    }
                    return false;
                }
            });
        }
        this.opt2 = (LinearLayout) findViewById(R.id.settings_grid_opt_2);
        this.opt3 = (LinearLayout) findViewById(R.id.settings_grid_opt_3);
        this.opt4 = (LinearLayout) findViewById(R.id.settings_grid_opt_4);
        this.opt5 = (LinearLayout) findViewById(R.id.settings_grid_opt_5);
        this.txtNum2 = (TextView) findViewById(R.id.settings_grid_txt_num_2);
        this.txtNum3 = (TextView) findViewById(R.id.settings_grid_txt_num_3);
        this.txtNum4 = (TextView) findViewById(R.id.settings_grid_txt_num_4);
        this.txtNum5 = (TextView) findViewById(R.id.settings_grid_txt_num_5);
        this.txtLbl2 = (TextView) findViewById(R.id.settings_grid_txt_lbl_2);
        this.txtLbl3 = (TextView) findViewById(R.id.settings_grid_txt_lbl_3);
        this.txtLbl4 = (TextView) findViewById(R.id.settings_grid_txt_lbl_4);
        this.txtLbl5 = (TextView) findViewById(R.id.settings_grid_txt_lbl_5);
        this.tvPreviewTitle = (TextView) findViewById(R.id.settings_tv_preview_title);
        this.previewContainer = (LinearLayout) findViewById(R.id.settings_preview_container);
        this.currentCols = getSharedPreferences("soundboard_prefs", 0).getInt("grid_columns", 2);
        if (this.currentCols < 2) {
            this.currentCols = 2;
        }
        if (this.currentCols > 5) {
            this.currentCols = 5;
        }
        View.OnClickListener onClickListener = new View.OnClickListener() { // from class: com.nopeprosonly.opensound.SettingsActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                int i = 2;
                int id = view.getId();
                if (id != R.id.settings_grid_opt_2) {
                    if (id == R.id.settings_grid_opt_3) {
                        i = 3;
                    } else if (id == R.id.settings_grid_opt_4) {
                        i = 4;
                    } else if (id == R.id.settings_grid_opt_5) {
                        i = 5;
                    }
                }
                SettingsActivity.this.currentCols = i;
                SettingsActivity.this.getSharedPreferences("soundboard_prefs", 0).edit().putInt("grid_columns", i).apply();
                try {
                    Vibrator vibrator = (Vibrator) SettingsActivity.this.getSystemService("vibrator");
                    if (vibrator != null) {
                        vibrator.vibrate(25L);
                    }
                } catch (Throwable th) {
                }
                SettingsActivity.this.updateUi();
            }
        };
        if (this.opt2 != null) {
            this.opt2.setOnClickListener(onClickListener);
        }
        if (this.opt3 != null) {
            this.opt3.setOnClickListener(onClickListener);
        }
        if (this.opt4 != null) {
            this.opt4.setOnClickListener(onClickListener);
        }
        if (this.opt5 != null) {
            this.opt5.setOnClickListener(onClickListener);
        }
        updateUi();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateUi() {
        String str;
        int i;
        int i2;
        int i3 = this.currentCols;
        if (i3 == 2) {
            str = "Large";
        } else if (i3 == 3) {
            str = "Medium";
        } else {
            str = i3 == 4 ? "Compact" : "Tiny";
        }
        if (this.tvPreviewTitle != null) {
            this.tvPreviewTitle.setText("LIVE PREVIEW (" + i3 + " IN A ROW • " + str.toUpperCase() + ")");
        }
        if (this.opt2 != null) {
            this.opt2.setBackgroundResource(i3 == 2 ? R.drawable.grid_btn_active : R.drawable.grid_btn_inactive);
            this.txtNum2.setTextColor(i3 == 2 ? -1 : Color.parseColor("#FFCAC4D0"));
            this.txtLbl2.setTextColor(i3 == 2 ? -1 : Color.parseColor("#FF8E8A9A"));
        }
        if (this.opt3 != null) {
            this.opt3.setBackgroundResource(i3 == 3 ? R.drawable.grid_btn_active : R.drawable.grid_btn_inactive);
            this.txtNum3.setTextColor(i3 == 3 ? -1 : Color.parseColor("#FFCAC4D0"));
            this.txtLbl3.setTextColor(i3 == 3 ? -1 : Color.parseColor("#FF8E8A9A"));
        }
        if (this.opt4 != null) {
            this.opt4.setBackgroundResource(i3 == 4 ? R.drawable.grid_btn_active : R.drawable.grid_btn_inactive);
            this.txtNum4.setTextColor(i3 == 4 ? -1 : Color.parseColor("#FFCAC4D0"));
            this.txtLbl4.setTextColor(i3 == 4 ? -1 : Color.parseColor("#FF8E8A9A"));
        }
        if (this.opt5 != null) {
            this.opt5.setBackgroundResource(i3 == 5 ? R.drawable.grid_btn_active : R.drawable.grid_btn_inactive);
            this.txtNum5.setTextColor(i3 == 5 ? -1 : Color.parseColor("#FFCAC4D0"));
            this.txtLbl5.setTextColor(i3 == 5 ? -1 : Color.parseColor("#FF8E8A9A"));
        }
        if (this.previewContainer != null) {
            this.previewContainer.removeAllViews();
            int iApplyDimension = (int) TypedValue.applyDimension(1, i3 <= 3 ? 6 : 4, getResources().getDisplayMetrics());
            if (i3 == 2) {
                i = 8;
            } else {
                i = i3 == 3 ? 6 : 4;
            }
            int iApplyDimension2 = (int) TypedValue.applyDimension(1, i, getResources().getDisplayMetrics());
            if (i3 == 2) {
                i2 = 20;
            } else if (i3 == 3) {
                i2 = 16;
            } else {
                i2 = i3 == 4 ? 12 : 10;
            }
            int i4 = i3 <= 3 ? 10 : 8;
            for (int i5 = 0; i5 < 2; i5++) {
                LinearLayout linearLayout = new LinearLayout(this);
                linearLayout.setOrientation(0);
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
                if (i5 == 0) {
                    layoutParams.bottomMargin = iApplyDimension;
                }
                linearLayout.setLayoutParams(layoutParams);
                for (int i6 = 0; i6 < i3; i6++) {
                    LinearLayout linearLayout2 = new LinearLayout(this);
                    linearLayout2.setOrientation(1);
                    linearLayout2.setGravity(17);
                    linearLayout2.setBackgroundResource(R.drawable.preview_card_bg);
                    linearLayout2.setPadding(iApplyDimension2, iApplyDimension2, iApplyDimension2, iApplyDimension2);
                    LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
                    if (i6 > 0) {
                        layoutParams2.leftMargin = iApplyDimension;
                    }
                    linearLayout2.setLayoutParams(layoutParams2);
                    TextView textView = new TextView(this);
                    textView.setText("Sound " + ((i5 * i3) + i6 + 1));
                    textView.setTextSize(i4);
                    textView.setTextColor(Color.parseColor("#FFCAC4D0"));
                    textView.setSingleLine(false);
                    textView.setMaxLines(2);
                    textView.setGravity(17);
                    linearLayout2.addView(textView);
                    TextView textView2 = new TextView(this);
                    textView2.setText("🎵");
                    textView2.setTextSize(i2);
                    textView2.setGravity(17);
                    linearLayout2.addView(textView2);
                    linearLayout.addView(linearLayout2);
                }
                this.previewContainer.addView(linearLayout);
            }
        }
    }
}
