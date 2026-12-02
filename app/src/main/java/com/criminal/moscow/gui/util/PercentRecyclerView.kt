package com.criminal.moscow.gui.util

import android.content.Context
import android.content.res.TypedArray
import android.graphics.Rect
import android.util.AttributeSet
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.criminal.moscow.R



class PercentRecyclerView : RecyclerView {
    private var itemHeightMultiplier: Float = 0.0f
    private var itemHeightPercent: Float = 0.0f
    private var itemWidthPercent: Float = 0.0f
    private var marginBottomPercent: Float = 0.0f
    private var marginLeftPercent: Float = 0.0f
    private var marginRightPercent: Float = 0.0f
    private var marginTopPercent: Float = 0.0f

    constructor(context: Context) : super(context) {
        init(null, 0)
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        init(attrs, 0)
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        init(attrs, 0)
    }

    /* JADX INFO: super call moved to the top of the method (can break code semantics) */
    fun init(attributeSet: AttributeSet?, defStyleAttr: Int) {

        val obtainStyledAttributes: TypedArray = context.obtainStyledAttributes(attributeSet, R.styleable.PercentRecyclerView)

        this.itemWidthPercent = obtainStyledAttributes.getFloat(R.styleable.PercentRecyclerView_itemWidthPercent, 0.0f)
        this.itemHeightPercent = obtainStyledAttributes.getFloat(R.styleable.PercentRecyclerView_itemHeightPercent, 0.0f)
        this.itemHeightMultiplier = obtainStyledAttributes.getFloat(R.styleable.PercentRecyclerView_itemHeightMultiplier, 0.0f)
        this.marginTopPercent = obtainStyledAttributes.getFloat(R.styleable.PercentRecyclerView_marginTopPercent, 0.0f)
        this.marginBottomPercent = obtainStyledAttributes.getFloat(R.styleable.PercentRecyclerView_marginBottomPercent, 0.0f)
        this.marginLeftPercent = obtainStyledAttributes.getFloat(R.styleable.PercentRecyclerView_marginLeftPercent, 0.0f)
        this.marginRightPercent = obtainStyledAttributes.getFloat(R.styleable.PercentRecyclerView_marginRightPercent, 0.0f)
        obtainStyledAttributes.recycle()
        addItemDecoration(
            PercentItemDecoration(
                this.itemWidthPercent,
                this.itemHeightPercent,
                this.itemHeightMultiplier,
                this.marginTopPercent,
                this.marginBottomPercent,
                this.marginLeftPercent,
                this.marginRightPercent
            )
        )
    }

    class PercentItemDecoration(
        private val itemWidthPercent: Float,
        private val itemHeightPercent: Float,
        private val itemHeightMultiplier: Float,
        private val marginTopPercent: Float,
        private val marginBottomPercent: Float,
        private val marginLeftPercent: Float,
        private val marginRightPercent: Float
    ) :
        ItemDecoration() {
        override fun getItemOffsets(
            rect: Rect,
            view: View,
            recyclerView: RecyclerView,
            state: RecyclerView.State
        ) {
            var i: Int
            val f: Float

            val width: Int = recyclerView.width
            val height: Int = recyclerView.height
            val f2 = this.itemWidthPercent
            val i2 =
                if (f2 == 0.0f) ((height.toFloat()) * this.itemHeightPercent).toInt() else ((width.toFloat()) * f2).toInt()
            var f3 = this.itemHeightMultiplier
            if (f3 == 0.0f) {
                f3 = this.itemHeightPercent
                if (f3 == 0.0f) {
                    i = i2
                    val f4 = height.toFloat()
                    val f5 = width.toFloat()
                    val i3 = (this.marginLeftPercent * f5).toInt()
                    val i4 = (f5 * this.marginRightPercent).toInt()
                    view.layoutParams.width = i2
                    view.layoutParams.height = i
                    rect[i3, (this.marginTopPercent * f4).toInt(), i4] =
                        (f4 * this.marginBottomPercent).toInt()
                }
                f = height.toFloat()
            } else {
                f = i2.toFloat()
            }
            i = (f * f3).toInt()
            val f42 = height.toFloat()
            val f52 = width.toFloat()
            val i32 = (this.marginLeftPercent * f52).toInt()
            val i42 = (f52 * this.marginRightPercent).toInt()
            view.layoutParams.width = i2
            view.layoutParams.height = i
            rect[i32, (this.marginTopPercent * f42).toInt(), i42] =
                (f42 * this.marginBottomPercent).toInt()
        }
    }


}
