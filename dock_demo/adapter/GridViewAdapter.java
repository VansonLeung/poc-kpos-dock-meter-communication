package com.newland.nsdk.dock_demo.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.newland.nsdk.dock_demo.R;

import java.util.List;
import java.util.Map;

public class GridViewAdapter extends BaseAdapter {
    private List<Map<String, Object>> gridViewItemList;
    private Context mContext;

    public GridViewAdapter(List<Map<String, Object>> gridViewItemList, Context mContext) {
        this.gridViewItemList = gridViewItemList;
        this.mContext = mContext;
    }
    @Override
    public int getCount() {
        return gridViewItemList.size();
    }

    @Override
    public Object getItem(int position) {
        return gridViewItemList.get(position);
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder viewHolder;
        if (convertView == null) {
            convertView = LayoutInflater.from(mContext).inflate(R.layout.grid_style, null);
            viewHolder = new ViewHolder();
            viewHolder.iv = convertView.findViewById(R.id.grid_iv);
            viewHolder.tv = convertView.findViewById(R.id.grid_tv);
            convertView.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) convertView.getTag();
        }
        viewHolder.iv.setImageResource((Integer) gridViewItemList.get(position).get("ImageView"));
        viewHolder.tv.setText( gridViewItemList.get(position).get("TextView") + "");
        return convertView;
    }

    static class ViewHolder {
        ImageView iv;
        TextView tv;
    }
}
