package com.nopeprosonly.opensound;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;

/* JADX INFO: loaded from: classes.dex */
public class WaveformTrimView extends View {
    private static final int DRAG_END = 2;
    private static final int DRAG_NONE = 0;
    private static final int DRAG_SELECTION = 3;
    private static final int DRAG_START = 1;
    private float[] amplitudes;
    private Paint barActivePaint;
    private Paint barInactivePaint;
    private Paint borderPaint;
    private Paint dimOverlayPaint;
    private int dragMode;
    private int durationMs;
    private int endMs;
    private Paint handleGripPaint;
    private Paint handlePaint;
    private float handleWidthPx;
    private OnTrimChangeListener listener;
    private int origEndMs;
    private int origStartMs;
    private Paint outerBorderPaint;
    private int playheadMs;
    private Paint playheadPaint;
    private int startMs;
    private float touchDownX;
    private float touchTargetPx;

    public interface OnTrimChangeListener {
        void onTrimChanged(int i, int i2, boolean z);
    }

    public WaveformTrimView(Context context) {
        super(context);
        this.amplitudes = null;
        this.durationMs = 1000;
        this.startMs = 0;
        this.endMs = 1000;
        this.playheadMs = -1;
        this.listener = null;
        this.dragMode = 0;
        this.touchDownX = 0.0f;
        this.origStartMs = 0;
        this.origEndMs = 0;
        init();
    }

    public WaveformTrimView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.amplitudes = null;
        this.durationMs = 1000;
        this.startMs = 0;
        this.endMs = 1000;
        this.playheadMs = -1;
        this.listener = null;
        this.dragMode = 0;
        this.touchDownX = 0.0f;
        this.origStartMs = 0;
        this.origEndMs = 0;
        init();
    }

    public WaveformTrimView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.amplitudes = null;
        this.durationMs = 1000;
        this.startMs = 0;
        this.endMs = 1000;
        this.playheadMs = -1;
        this.listener = null;
        this.dragMode = 0;
        this.touchDownX = 0.0f;
        this.origStartMs = 0;
        this.origEndMs = 0;
        init();
    }

    private void init() {
        this.handleWidthPx = TypedValue.applyDimension(DRAG_START, 18.0f, getResources().getDisplayMetrics());
        this.touchTargetPx = TypedValue.applyDimension(DRAG_START, 32.0f, getResources().getDisplayMetrics());
        this.barActivePaint = new Paint(DRAG_START);
        this.barActivePaint.setColor(Color.parseColor("#FFB388FF"));
        this.barInactivePaint = new Paint(DRAG_START);
        this.barInactivePaint.setColor(Color.parseColor("#FF4A4468"));
        this.dimOverlayPaint = new Paint(DRAG_START);
        this.dimOverlayPaint.setColor(Color.parseColor("#B3000000"));
        this.handlePaint = new Paint(DRAG_START);
        this.handlePaint.setColor(Color.parseColor("#FF7C52FF"));
        this.handleGripPaint = new Paint(DRAG_START);
        this.handleGripPaint.setColor(-1);
        this.handleGripPaint.setStrokeWidth(TypedValue.applyDimension(DRAG_START, 1.8f, getResources().getDisplayMetrics()));
        this.handleGripPaint.setStrokeCap(Paint.Cap.ROUND);
        this.borderPaint = new Paint(DRAG_START);
        this.borderPaint.setColor(Color.parseColor("#FFB388FF"));
        this.borderPaint.setStyle(Paint.Style.STROKE);
        this.borderPaint.setStrokeWidth(TypedValue.applyDimension(DRAG_START, 2.5f, getResources().getDisplayMetrics()));
        this.outerBorderPaint = new Paint(DRAG_START);
        this.outerBorderPaint.setColor(Color.parseColor("#33B388FF"));
        this.outerBorderPaint.setStyle(Paint.Style.STROKE);
        this.outerBorderPaint.setStrokeWidth(TypedValue.applyDimension(DRAG_START, 1.0f, getResources().getDisplayMetrics()));
        this.playheadPaint = new Paint(DRAG_START);
        this.playheadPaint.setColor(-1);
        this.playheadPaint.setStrokeWidth(TypedValue.applyDimension(DRAG_START, 2.0f, getResources().getDisplayMetrics()));
        setMockAmplitudes(80);
    }

    public void setOnTrimChangeListener(OnTrimChangeListener onTrimChangeListener) {
        this.listener = onTrimChangeListener;
    }

    public void setAmplitudes(float[] fArr) {
        if (fArr != null && fArr.length > 0) {
            this.amplitudes = fArr;
        } else {
            setMockAmplitudes(80);
        }
        invalidate();
    }

    public void setMockAmplitudes(int i) {
        this.amplitudes = new float[i];
        for (int i2 = 0; i2 < i; i2 += DRAG_START) {
            double d = (((double) i2) / ((double) i)) * 3.141592653589793d * 6.0d;
            float fAbs = (float) ((Math.abs(Math.cos(d * 2.3d)) * 0.3d) + (Math.abs(Math.sin(d)) * 0.7d));
            if (fAbs < 0.15f) {
                fAbs = 0.15f;
            }
            if (fAbs > 1.0f) {
                fAbs = 1.0f;
            }
            this.amplitudes[i2] = fAbs;
        }
        invalidate();
    }

    public void setDuration(int i) {
        this.durationMs = Math.max(100, i);
        if (this.startMs < 0) {
            this.startMs = 0;
        }
        if (this.endMs > this.durationMs) {
            this.endMs = this.durationMs;
        }
        if (this.startMs > this.endMs - 100) {
            this.startMs = Math.max(0, this.endMs - 100);
        }
        invalidate();
    }

    public void setTrimRange(int i, int i2) {
        this.startMs = Math.max(0, Math.min(i, this.durationMs - 100));
        this.endMs = Math.max(this.startMs + 100, Math.min(i2, this.durationMs));
        invalidate();
    }

    public void setPlayheadMs(int i) {
        this.playheadMs = i;
        invalidate();
    }

    public int getStartMs() {
        return this.startMs;
    }

    public int getEndMs() {
        return this.endMs;
    }

    public int getDurationMs() {
        return this.durationMs;
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();
        if (width > 0 && height > 0) {
            RectF rectF = new RectF(0.0f, 0.0f, width, height);
            float fApplyDimension = TypedValue.applyDimension(DRAG_START, 16.0f, getResources().getDisplayMetrics());
            Paint paint = new Paint(DRAG_START);
            paint.setColor(Color.parseColor("#FF151222"));
            canvas.drawRoundRect(rectF, fApplyDimension, fApplyDimension, paint);
            canvas.save();
            Path path = new Path();
            path.addRoundRect(rectF, fApplyDimension, fApplyDimension, Path.Direction.CW);
            canvas.clipPath(path);
            float f = width * (this.startMs / this.durationMs);
            float f2 = (this.endMs / this.durationMs) * width;
            if (f < 0.0f) {
                f = 0.0f;
            }
            if (f2 > width) {
                f2 = width;
            }
            if (this.amplitudes != null && this.amplitudes.length > 0) {
                int length = this.amplitudes.length;
                float f3 = (width - (2.0f * 6.0f)) / length;
                float fMax = Math.max(2.0f, 0.65f * f3);
                float f4 = height / 2.0f;
                float f5 = height * 0.72f;
                for (int i = 0; i < length; i += DRAG_START) {
                    float f6 = ((f3 - fMax) / 2.0f) + (i * f3) + 6.0f;
                    float fMax2 = Math.max(4.0f, this.amplitudes[i] * f5);
                    canvas.drawRoundRect(new RectF(f6, f4 - (fMax2 / 2.0f), f6 + fMax, f4 + (fMax2 / 2.0f)), fMax / 2.0f, fMax / 2.0f, ((f6 + fMax) > f ? 1 : ((f6 + fMax) == f ? 0 : -1)) >= 0 && (f6 > f2 ? 1 : (f6 == f2 ? 0 : -1)) <= 0 ? this.barActivePaint : this.barInactivePaint);
                }
            }
            if (f > 0.0f) {
                canvas.drawRect(new RectF(0.0f, 0.0f, f, height), this.dimOverlayPaint);
            }
            if (f2 < width) {
                canvas.drawRect(new RectF(f2, 0.0f, width, height), this.dimOverlayPaint);
            }
            canvas.drawLine(f, 1.0f, f2, 1.0f, this.borderPaint);
            canvas.drawLine(f, height - 1, f2, height - 1, this.borderPaint);
            canvas.drawRoundRect(new RectF(f, 0.0f, this.handleWidthPx + f, height), 8.0f, 8.0f, this.handlePaint);
            float f7 = height / 2.0f;
            float f8 = (this.handleWidthPx / 2.0f) + f;
            canvas.drawLine(f8 - 2.5f, f7 - 14.0f, f8 - 2.5f, f7 + 14.0f, this.handleGripPaint);
            canvas.drawLine(f8 + 2.5f, f7 - 14.0f, f8 + 2.5f, f7 + 14.0f, this.handleGripPaint);
            canvas.drawRoundRect(new RectF(f2 - this.handleWidthPx, 0.0f, f2, height), 8.0f, 8.0f, this.handlePaint);
            float f9 = f2 - (this.handleWidthPx / 2.0f);
            canvas.drawLine(f9 - 2.5f, f7 - 14.0f, f9 - 2.5f, f7 + 14.0f, this.handleGripPaint);
            canvas.drawLine(f9 + 2.5f, f7 - 14.0f, f9 + 2.5f, f7 + 14.0f, this.handleGripPaint);
            if (this.playheadMs >= 0 && this.playheadMs <= this.durationMs) {
                float f10 = (this.playheadMs / this.durationMs) * width;
                if (f10 >= f && f10 <= f2) {
                    canvas.drawLine(f10, 0.0f, f10, height, this.playheadPaint);
                    Paint paint2 = new Paint(DRAG_START);
                    paint2.setColor(-1);
                    canvas.drawCircle(f10, 8.0f, 4.5f, paint2);
                    canvas.drawCircle(f10, height - 8, 4.5f, paint2);
                }
            }
            canvas.restore();
            canvas.drawRoundRect(rectF, fApplyDimension, fApplyDimension, this.outerBorderPaint);
        }
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        int i = 0;
        int width = getWidth();
        if (width <= 0 || this.durationMs <= 0) {
            return super.onTouchEvent(motionEvent);
        }
        float x = motionEvent.getX();
        float f = (this.startMs / this.durationMs) * width;
        float f2 = (this.endMs / this.durationMs) * width;
        float f3 = (this.handleWidthPx / 2.0f) + f;
        float f4 = f2 - (this.handleWidthPx / 2.0f);
        int iMax = Math.max(100, (int) Math.ceil(((this.handleWidthPx * 2.0f) / width) * this.durationMs));
        int action = motionEvent.getAction();
        if (action == 0) {
            this.touchDownX = x;
            this.origStartMs = this.startMs;
            this.origEndMs = this.endMs;
            float fAbs = Math.abs(x - f3);
            float fAbs2 = Math.abs(x - f4);
            if (fAbs <= this.touchTargetPx && fAbs <= fAbs2) {
                this.dragMode = DRAG_START;
            } else if (fAbs2 <= this.touchTargetPx) {
                this.dragMode = DRAG_END;
            } else if (x >= f && x <= f2) {
                this.dragMode = 3;
            } else if (x < f3) {
                this.dragMode = DRAG_START;
            } else {
                this.dragMode = DRAG_END;
            }
            getParent().requestDisallowInterceptTouchEvent(true);
            return true;
        }
        if (action == DRAG_END) {
            int iRound = Math.round(((x - this.touchDownX) / width) * this.durationMs);
            if (this.dragMode == DRAG_START) {
                int i2 = iRound + this.origStartMs;
                i = i2 >= 0 ? i2 : 0;
                if (i > this.endMs - iMax) {
                    i = this.endMs - iMax;
                }
                this.startMs = i;
                invalidate();
                if (this.listener != null) {
                    this.listener.onTrimChanged(this.startMs, this.endMs, true);
                }
            } else if (this.dragMode == DRAG_END) {
                int i3 = this.origEndMs + iRound;
                if (i3 > this.durationMs) {
                    i3 = this.durationMs;
                }
                if (i3 < this.startMs + iMax) {
                    i3 = this.startMs + iMax;
                }
                this.endMs = i3;
                invalidate();
                if (this.listener != null) {
                    this.listener.onTrimChanged(this.startMs, this.endMs, true);
                }
            } else if (this.dragMode == 3) {
                int i4 = this.origEndMs - this.origStartMs;
                int i5 = this.origStartMs + iRound;
                int i6 = i5 + i4;
                if (i5 < 0) {
                    i6 = i4;
                } else {
                    i = i5;
                }
                if (i6 > this.durationMs) {
                    i6 = this.durationMs;
                    i = this.durationMs - i4;
                }
                this.startMs = i;
                this.endMs = i6;
                invalidate();
                if (this.listener != null) {
                    this.listener.onTrimChanged(this.startMs, this.endMs, true);
                }
            }
            return true;
        }
        if (action == DRAG_START || action == 3) {
            this.dragMode = 0;
            getParent().requestDisallowInterceptTouchEvent(false);
            if (this.listener != null) {
                this.listener.onTrimChanged(this.startMs, this.endMs, true);
            }
            return true;
        }
        return super.onTouchEvent(motionEvent);
    }
}
