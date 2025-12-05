package com.newland.nsdk.dock_demo.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.newland.nsdk.dock_demo.R;

import java.util.List;

public class BridgeRecycleViewAdapter extends RecyclerView.Adapter<BridgeRecycleViewAdapter.MyViewHolder> {
    private final List<BridgeItemBean> list;
    public BridgeRecycleViewAdapter(List<BridgeItemBean> list) {
        this.list = list;
    }
    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.recycleview_bridge, null);
        final MyViewHolder viewHolder = new MyViewHolder(view);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        BridgeItemBean bridgeItemBean = list.get(position);
        holder.parentLayout.setOnClickListener(l -> {
            if (listener != null) {
                listener.onClick(position);
            }
        });
        holder.iv.setImageResource(bridgeItemBean.imageId);
        holder.tv.setText(bridgeItemBean.itemName);

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    private onItemClickListener listener;
    public interface onItemClickListener {
        void onClick(int position);
    }

    public void setListener(onItemClickListener listener) {
        this.listener = listener;
    }

    class MyViewHolder extends RecyclerView.ViewHolder{
        ImageView iv;
        TextView tv;
        LinearLayout parentLayout;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            iv = itemView.findViewById(R.id.recycle_iv);
            tv = itemView.findViewById(R.id.recycle_tv);
            parentLayout = itemView.findViewById(R.id.linear_parentLayout);
        }
    }
}
