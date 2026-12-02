package com.criminal.moscow.core;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.View;
import androidx.appcompat.widget.AppCompatTextView;
import com.criminal.moscow.R;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: PercentTextView.kt */
@Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0002\b\f\n\u0002\u0010\r\n\u0002\b\u0004\u0018\u00002\u00020\u0001B'\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007¢\u0006\u0004\b\b\u0010\tJ\u0018\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u00072\u0006\u0010\u0015\u001a\u00020\u0007H\u0014J\b\u0010\u0016\u001a\u00020\u0013H\u0002J0\u0010\u0017\u001a\u00020\u00132\u0006\u0010\u0018\u001a\u00020\r2\u0006\u0010\u0019\u001a\u00020\u00072\u0006\u0010\u001a\u001a\u00020\u00072\u0006\u0010\u001b\u001a\u00020\u00072\u0006\u0010\u001c\u001a\u00020\u0007H\u0014J\b\u0010\u001d\u001a\u00020\u0013H\u0002J*\u0010\u001e\u001a\u00020\u00132\b\u0010\u001f\u001a\u0004\u0018\u00010 2\u0006\u0010!\u001a\u00020\u00072\u0006\u0010\"\u001a\u00020\u00072\u0006\u0010#\u001a\u00020\u0007H\u0014R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006$"}, d2 = {"Lcom/russia/game/core/PercentTextView;", "Landroidx/appcompat/widget/AppCompatTextView;", "Landroid/content/Context;", "attrs", "Landroid/util/AttributeSet;", "defStyle", "", "<init>", "(Landroid/content/Context;Landroid/util/AttributeSet;I)V", "textSizePercent", "", "percentBaseIsHeight", "", "paddingStartPercent", "paddingEndPercent", "paddingTopPercent", "paddingBottomPercent", "onMeasure", "", "widthMeasureSpec", "heightMeasureSpec", "applyPercentSize", "onLayout", "changed", "top", "bottom", "applyPercentPadding", "onTextChanged", "text", "", "start", "app_ver_releaseRelease"}, k = 1, mv = {2, 1, 0}, xi = 48)
/* loaded from: classes6.dex */
public final class PercentTextView extends AppCompatTextView {
    private float paddingBottomPercent;
    private float paddingEndPercent;
    private float paddingStartPercent;
    private float paddingTopPercent;
    private boolean percentBaseIsHeight;
    private float textSizePercent;

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public PercentTextView(Context context) {
        this(context, null, 0, 6, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public PercentTextView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0, 4, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    public /* synthetic */ PercentTextView(Context context, AttributeSet attributeSet, int i, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, (i2 & 2) != 0 ? null : attributeSet, (i2 & 4) != 0 ? 0 : i);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public PercentTextView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        Intrinsics.checkNotNullParameter(context, "context");
        this.textSizePercent = -1.0f;
        this.paddingStartPercent = -1.0f;
        this.paddingEndPercent = -1.0f;
        this.paddingTopPercent = -1.0f;
        this.paddingBottomPercent = -1.0f;
        if (attributeSet != null) {
            TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.PercentTextView);
            Intrinsics.checkNotNullExpressionValue(typedArrayObtainStyledAttributes, "obtainStyledAttributes(...)");
            this.textSizePercent = typedArrayObtainStyledAttributes.getFraction(R.styleable.PercentTextView_tvTextSizePercent, 1, 1, -1.0f);
            this.percentBaseIsHeight = typedArrayObtainStyledAttributes.getInt(R.styleable.PercentTextView_tvPercentBase, 0) == 1;
            this.paddingStartPercent = typedArrayObtainStyledAttributes.getFraction(R.styleable.PercentTextView_paddingStartPercent, 1, 1, -1.0f);
            this.paddingEndPercent = typedArrayObtainStyledAttributes.getFraction(R.styleable.PercentTextView_paddingEndPercent, 1, 1, -1.0f);
            this.paddingTopPercent = typedArrayObtainStyledAttributes.getFraction(R.styleable.PercentTextView_paddingTopPercent, 1, 1, -1.0f);
            this.paddingBottomPercent = typedArrayObtainStyledAttributes.getFraction(R.styleable.PercentTextView_paddingBottomPercent, 1, 1, -1.0f);
            typedArrayObtainStyledAttributes.recycle();
        }
    }

    @Override // androidx.appcompat.widget.AppCompatTextView, android.widget.TextView, android.view.View
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        applyPercentSize();
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    private final void applyPercentSize() {
        Object parent = getParent();
        View view = parent instanceof View ? (View) parent : null;
        if (view == null) {
            return;
        }
        Integer numValueOf = Integer.valueOf(view.getWidth());
        if (numValueOf.intValue() <= 0) {
            numValueOf = null;
        }
        int iIntValue = numValueOf != null ? numValueOf.intValue() : view.getMeasuredWidth();
        Integer numValueOf2 = Integer.valueOf(view.getHeight());
        Integer num = numValueOf2.intValue() > 0 ? numValueOf2 : null;
        int iIntValue2 = num != null ? num.intValue() : view.getMeasuredHeight();
        float f = this.textSizePercent;
        if (f >= 0.0f) {
            if (this.percentBaseIsHeight) {
                iIntValue = iIntValue2;
            }
            if (iIntValue > 0) {
                setTextSize(0, iIntValue * f);
            }
        }
    }

    @Override // androidx.appcompat.widget.AppCompatTextView, android.widget.TextView, android.view.View
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        applyPercentPadding();
    }

    private final void applyPercentPadding() {
        Object parent = getParent();
        View view = parent instanceof View ? (View) parent : null;
        if (view == null) {
            return;
        }
        Integer numValueOf = Integer.valueOf(view.getWidth());
        if (numValueOf.intValue() <= 0) {
            numValueOf = null;
        }
        int iIntValue = numValueOf != null ? numValueOf.intValue() : view.getMeasuredWidth();
        Integer numValueOf2 = Integer.valueOf(view.getHeight());
        Integer num = numValueOf2.intValue() > 0 ? numValueOf2 : null;
        int iIntValue2 = num != null ? num.intValue() : view.getMeasuredHeight();
        float f = this.paddingStartPercent;
        int paddingStart = f >= 0.0f ? (int) (iIntValue * f) : getPaddingStart();
        float f2 = this.paddingEndPercent;
        int paddingEnd = f2 >= 0.0f ? (int) (iIntValue * f2) : getPaddingEnd();
        float f3 = this.paddingTopPercent;
        int paddingTop = f3 >= 0.0f ? (int) (iIntValue2 * f3) : getPaddingTop();
        float f4 = this.paddingBottomPercent;
        setPaddingRelative(paddingStart, paddingTop, paddingEnd, f4 >= 0.0f ? (int) (iIntValue2 * f4) : getPaddingBottom());
    }

    @Override // androidx.appcompat.widget.AppCompatTextView, android.widget.TextView
    protected void onTextChanged(CharSequence text, int start, int before, int after) {
        super.onTextChanged(text, start, before, after);
        requestLayout();
    }
}