package com.criminal.launcher.fragment;
/**********************
 *******************
 WEIKTON x ERROR
 *******************
 **********************/
import android.os.Bundle;

import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;

import androidx.fragment.app.Fragment;

import android.view.View;
import android.view.animation.AnimationUtils;
import android.view.animation.Animation;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import java.util.List;

import com.criminal.moscow.R;

import com.criminal.launcher.services.model.News;
import com.criminal.launcher.other.Lists;

import com.criminal.launcher.adapter.ServersAdapter;
import com.criminal.launcher.services.model.Servers;


public class MonitoringFragment extends Fragment {
	
	RecyclerView recyclerNews;

	List<News> nlist;
	
	RecyclerView recyclerServers;
	ServersAdapter serversAdapter;
	List<Servers> slist;
	
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
		View inflate = inflater.inflate(R.layout.fragment_monitoring, container, false);
    	Animation animation = AnimationUtils.loadAnimation(getActivity(), R.anim.button_click);
		
	    recyclerNews = inflate.findViewById(R.id.newsRV);
		recyclerNews.setHasFixedSize(true);
		LinearLayoutManager layoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.HORIZONTAL, false);
		recyclerNews.setLayoutManager(layoutManager);
		
		this.nlist = Lists.nlist;

		
		recyclerServers = inflate.findViewById(R.id.ourServersRV);
		recyclerServers.setHasFixedSize(true);
		LinearLayoutManager layoutManagerr = new LinearLayoutManager(getActivity());
		recyclerServers.setLayoutManager(layoutManagerr);
		
		this.slist = Lists.slist;
		serversAdapter = new ServersAdapter(getContext(), this.slist);
		recyclerServers.setAdapter(serversAdapter);
        new retrofit2.Retrofit.Builder().baseUrl("https://raw.githubusercontent.com/").addConverterFactory(retrofit2.converter.gson.GsonConverterFactory.create()).build().create(com.criminal.launcher.Interface.class).getServers().enqueue(new retrofit2.Callback<java.util.List<com.criminal.launcher.services.model.Servers>>() {
            @Override public void onResponse(retrofit2.Call<java.util.List<com.criminal.launcher.services.model.Servers>> call, retrofit2.Response<java.util.List<com.criminal.launcher.services.model.Servers>> response) {
                if (response.isSuccessful() && response.body() != null) { Lists.slist.clear(); Lists.slist.addAll(response.body()); serversAdapter.notifyDataSetChanged(); }
            }
            @Override public void onFailure(retrofit2.Call<java.util.List<com.criminal.launcher.services.model.Servers>> call, Throwable t) { android.util.Log.e("CrossRP", "servers.json failed", t); }
        });
		
        return inflate;
    }
}
/**********************
 *******************
 WEIKTON x ERROR
 *******************
 **********************/