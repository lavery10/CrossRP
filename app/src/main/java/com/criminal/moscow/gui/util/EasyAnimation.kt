package com.criminal.moscow.gui.util

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.view.View
import android.view.animation.Animation
import android.view.animation.DecelerateInterpolator
import android.view.animation.ScaleAnimation
import com.google.common.collect.Sets

class EasyAnimation private constructor() {

    fun setOnClickListenerWithAnim(view: View, function0: Function0<Unit>?) {
        view.setOnClickListener {
            view.animate().scaleX(0.9f).scaleY(0.9f).setDuration(100).withEndAction {
                view.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).withEndAction {
                    function0?.invoke()
                }
            }
        }
    }

    fun HideLayout(view: View) {
        view.animate().alpha(0.0f).setDuration(150).withEndAction {

        }
    }

    fun HideLayout(view: View, function0: Function0<Unit>?) {
        view.animate().alpha(0.0f).setDuration(150).withEndAction {
            function0?.invoke()
        }
    }

    fun ShowLayout(view: View) {
        view.visibility = View.VISIBLE
        view.animate().alpha(0.0f).setDuration(0).start()
        view.animate().alphaBy(1.0f).setDuration(150).start()
    }

    fun ShowLayout(view: View, function0: Function0<Unit>?) {
        view.visibility = View.VISIBLE
        view.animate().alphaBy(1.0f).setDuration(150).withEndAction {
            function0?.invoke()
        }
    }

    fun animateVisible(
        view: View,
        IsShow: Boolean,
        Start: Function0<Unit>?,
        End: Function0<Unit>?,
        duration: Long
    ) {
        view.clearAnimation()
        var f = 0.0f
        view.alpha = if (IsShow) 0.0f else 1.0f
        val withStartAction =
            view.animate().withStartAction {
                Start?.invoke()
            }
        if (IsShow) {
            f = 1.0f
        }
        withStartAction.alpha(f).setDuration(duration)
            .withEndAction {
                End?.invoke()
            }.start()
    }

    // ===== НОВАЯ АНИМАЦИЯ КЛИКА =====
    /**
     * Анимация клика с масштабом 1 -> 0.95 -> 1 и альфой.
     *
     * @param view     – на какую вью вешаем
     * @param duration – длительность половины цикла (вторая половина — reverse)
     * @param onStart  – вызывается в начале анимации
     * @param onEnd    – вызывается в конце анимации
     */
    fun animateClick(
        view: View,
        duration: Long = 30L,
        onStart: (() -> Unit)? = null,
        onEnd: (() -> Unit)? = null
    ) {
        view.setOnClickListener { v ->
            v.clearAnimation()
            val scaleAnimation = ScaleAnimation(
                1.0f, 0.95f,
                1.0f, 0.95f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f
            )
            scaleAnimation.duration = duration
            scaleAnimation.repeatCount = 1
            scaleAnimation.repeatMode = Animation.REVERSE
            scaleAnimation.setAnimationListener(object : Animation.AnimationListener {
                override fun onAnimationStart(animation: Animation?) {
                    onStart?.invoke()
                }

                override fun onAnimationEnd(animation: Animation?) {
                    onEnd?.invoke()
                }

                override fun onAnimationRepeat(animation: Animation?) {
                    // not used
                }
            })
            v.startAnimation(scaleAnimation)
        }
    }
    // ===== КОНЕЦ НОВОГО КУСКА =====

    fun scaleAndFadeAnimation(
        view: View,
        visible: Boolean,
        duraction: Long,
        end: Function0<Unit>?,
        start: Function0<Unit>?
    ) {
        view.pivotX = view.width.toFloat() / 2.0f
        view.pivotY = view.height.toFloat() / 2.0f
        var f = 2.2f
        var f2 = 1.0f
        val f3 = if (visible) 2.2f else 1.0f
        if (visible) {
            f = 1.0f
        }
        val f4 = if (visible) 0.0f else 1.0f
        if (!visible) {
            f2 = 0.0f
        }
        val ofFloat = ObjectAnimator.ofFloat(view, "scaleX", *floatArrayOf(f3, f))
        val ofFloat2 = ObjectAnimator.ofFloat(view, "scaleY", *floatArrayOf(f3, f))
        val ofFloat3 = ObjectAnimator.ofFloat(view, "alpha", *floatArrayOf(f4, f2))
        val animatorSet = AnimatorSet()
        animatorSet.interpolator = DecelerateInterpolator()
        animatorSet.duration = duraction
        animatorSet.playTogether(ofFloat, ofFloat2, ofFloat3)
        animatorSet.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                super.onAnimationEnd(animation)
                end?.invoke()
            }

            override fun onAnimationStart(animation: Animator) {
                super.onAnimationStart(animation)
                start?.invoke()
            }
        })
        animatorSet.start()
    }

    fun slideWithFade(
        view: View,
        slideDirection: SlideDirection,
        js: Long,
        animStart: Function0<Unit>?,
        animEnd: Function0<Unit>?
    ) {
        val objectAnimator =
            when (slideDirection) {
                SlideDirection.TOP_TO_BOTTOM -> ObjectAnimator.ofFloat(
                    view,
                    "translationY",
                    -(view.height.toFloat()),
                    0.0f
                )

                SlideDirection.BOTTOM_TO_TOP -> ObjectAnimator.ofFloat(
                    view,
                    "translationY",
                    view.height.toFloat(),
                    0.0f
                )

                SlideDirection.LEFT_TO_RIGHT -> ObjectAnimator.ofFloat(
                    view,
                    "translationX",
                    -(view.width.toFloat()),
                    0.0f
                )

                SlideDirection.RIGHT_TO_LEFT -> ObjectAnimator.ofFloat(
                    view,
                    "translationX",
                    view.width.toFloat(),
                    0.0f
                )

                SlideDirection.OUT_SCREEN_DOWN -> ObjectAnimator.ofFloat(
                    view, "translationY",
                    0.0f,
                    2f * view.height.toFloat()
                )

                SlideDirection.OUT_SCREEN_LEFT -> ObjectAnimator.ofFloat(
                    view,
                    "translationX",
                    0.0f,
                    -(view.width.toFloat())
                )

                SlideDirection.OUT_SCREEN_RIGHT -> ObjectAnimator.ofFloat(
                    view,
                    "translationX",
                    0.0f,
                    view.width.toFloat()
                )

                SlideDirection.OUT_SCREEN_UP -> ObjectAnimator.ofFloat(
                    view,
                    "translationY",
                    0.0f,
                    -(view.height.toFloat())
                )

                SlideDirection.SCREEN_TO_DEFAULT -> ObjectAnimator.ofFloat(
                    view,
                    "translationY",
                    view.height.toFloat(),
                    0.0f
                )
            }

        val fadeAnimator = if (
            Sets.newHashSet(
                SlideDirection.OUT_SCREEN_DOWN,
                SlideDirection.OUT_SCREEN_LEFT,
                SlideDirection.OUT_SCREEN_RIGHT,
                SlideDirection.OUT_SCREEN_UP
            ).contains(slideDirection)
        ) {
            ObjectAnimator.ofFloat(view, "alpha", 1.0f, 0.0f)
        } else {
            ObjectAnimator.ofFloat(view, "alpha", 0.0f, 1.0f)
        }

        val animatorSet = AnimatorSet()
        animatorSet.playTogether(objectAnimator, fadeAnimator)
        animatorSet.duration = js
        animatorSet.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                super.onAnimationEnd(animation)
                animEnd?.invoke()
            }

            override fun onAnimationStart(animation: Animator) {
                super.onAnimationStart(animation)
                animStart?.invoke()
            }
        })
        animatorSet.start()
    }

    enum class SlideDirection {
        TOP_TO_BOTTOM,
        BOTTOM_TO_TOP,
        LEFT_TO_RIGHT,
        RIGHT_TO_LEFT,
        OUT_SCREEN_DOWN,
        OUT_SCREEN_LEFT,
        OUT_SCREEN_RIGHT,
        OUT_SCREEN_UP,
        SCREEN_TO_DEFAULT
    }

    companion object {
        @JvmStatic
        var INSTANCE: EasyAnimation = EasyAnimation()
    }
}
