package com.newland.nsdk.dock_demo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;

import androidx.appcompat.app.AppCompatActivity;

import com.newland.nsdk.dock_demo.adapter.GridViewAdapter;
import com.newland.nsdk.dock_demo.databinding.ActivityMainBinding;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * This is Main interface when you start the application, you can select your dock device to test its modules' function.
 */
public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private final String[] dockNames = new String[] {"Wireless DH10"};
    private final int[] dockImages = new int[] {R.drawable.dh10w};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        initViews();
    }

    private void initViews() {
        setTitle("Device Selection");
        List<Map<String, Object>> gridViewList = new ArrayList<>();
        for (int i = 0; i< dockNames.length; i++) {
            Map<String, Object> objectMap = new HashMap<>();
            objectMap.put("ImageView", dockImages[i]);
            objectMap.put("TextView", dockNames[i]);
            gridViewList.add(objectMap);
        }
        GridViewAdapter adapter = new GridViewAdapter(gridViewList, this);
        binding.grid.setAdapter(adapter);
        binding.grid.setOnItemClickListener((adapterView, view, position, l) -> {
            Intent intent = new Intent(MainActivity.this, PortBridgeActivity.class);
            intent.putExtra("DeviceName", dockNames[position]);
            intent.putExtra("DeviceType", position);
            startActivity(intent);
        });
    }
}