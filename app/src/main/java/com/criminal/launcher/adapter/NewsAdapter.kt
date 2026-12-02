package com.criminal.launcher.adapter

import android.content.Context

import android.view.LayoutInflater

import android.view.ViewGroup

import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

import com.criminal.launcher.adapter.NewsAdapter.NewsViewHolder

import com.criminal.launcher.services.model.News

import com.criminal.moscow.databinding.NewsItemBinding


class NewsAdapter(var context: Context, var nlist: List<News>) : RecyclerView.Adapter<NewsViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NewsViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = NewsItemBinding.inflate(inflater, parent, false)

        return NewsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NewsViewHolder, position: Int) {
        val news = nlist[position]
        with(holder.bind) {
            Glide.with(context).load(news.imageurl).into(image)
            title.text = news.title
            container.setOnClickListener {

            }
        }
    }



    override fun getItemCount(): Int {
        return nlist.size
    }

    class NewsViewHolder(val bind: NewsItemBinding) : RecyclerView.ViewHolder(bind.root)

}

