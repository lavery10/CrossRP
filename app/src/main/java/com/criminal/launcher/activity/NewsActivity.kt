package com.criminal.launcher.activity

import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.criminal.launcher.adapter.NewsAdapter
import com.criminal.launcher.other.Lists
import com.criminal.launcher.services.model.News
import com.criminal.moscow.R
import com.criminal.moscow.databinding.ActivityNewsBinding
import com.criminal.moscow.gui.util.EasyAnimation

class NewsActivity(val activity: MainActivity) {
    val bind: ActivityNewsBinding = ActivityNewsBinding.bind(activity.layoutInflater.inflate(R.layout.activity_news, null))

    lateinit var adapter: NewsAdapter

    private val allItems = Lists.nlist

    init {
        bind.root.setLayoutParams(ViewGroup.LayoutParams(-1, -1))
        //activity.bind.root.addView(bind.root)

        EasyAnimation.INSTANCE.ShowLayout(bind.root)

        bind.backBtn.setOnClickListener {
            EasyAnimation.INSTANCE.HideLayout(bind.root){
//                activity.bind.root.removeView(bind.root)
            }
        }
        bind.project.animate().alpha(1.0f).scaleY(1.3f).scaleX(1.3f).setDuration(0).translationY(-30.0f).start()
        bind.servers.setOnClickListener {
            bind.servers.animate().alpha(1.0f).scaleY(1.3f).scaleX(1.3f).setDuration(100).translationY(-30.0f).start()
            bind.media.animate().alpha(0.35f).scaleY(1f).scaleX(1f).setDuration(100).translationY(0.0f).start()
            bind.project.animate().alpha(0.35f).scaleY(1f).scaleX(1f).setDuration(100).translationY(0.0f).start()
            setActiveCategory(1)
        }

        bind.project.setOnClickListener {
            bind.project.animate().alpha(1.0f).scaleY(1.3f).scaleX(1.3f).setDuration(100).translationY(-30.0f).start()
            bind.media.animate().alpha(0.35f).scaleY(1f).scaleX(1f).setDuration(100).translationY(0.0f).start()
            bind.servers.animate().alpha(0.35f).scaleY(1f).scaleX(1f).setDuration(100).translationY(0.0f).start()
            setActiveCategory(2)
        }

        bind.media.setOnClickListener {
            bind.media.animate().alpha(1.0f).scaleY(1.3f).scaleX(1.3f).setDuration(100).translationY(-30.0f).start()
            bind.servers.animate().alpha(0.35f).scaleY(1f).scaleX(1f).setDuration(100).translationY(0.0f).start()
            bind.project.animate().alpha(0.35f).scaleY(1f).scaleX(1f).setDuration(100).translationY(0.0f).start()
            setActiveCategory(3)
        }


        bind.newsRv.layoutManager = LinearLayoutManager(activity, RecyclerView.HORIZONTAL, false)
        setActiveCategory(2)
    }

    private fun setActiveCategory(category: Int) {

        val tempList: MutableList<News> = mutableListOf()
        for (i in allItems.indices) {
            if (allItems[i].type == category || category == 0) tempList.add(allItems[i])
        }
        adapter = NewsAdapter(activity, tempList)
        bind.newsRv.adapter = adapter
    }
}