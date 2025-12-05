package com.newland.nsdk.dock_demo;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;

import com.newland.nsdk.dock_demo.adapter.BridgeItemBean;
import com.newland.nsdk.dock_demo.adapter.BridgeRecycleViewAdapter;
import com.newland.nsdk.dock_demo.adapter.DividerGridItemDecoration;
import com.newland.nsdk.dock_demo.databinding.ActivityPortBridgeBinding;
import com.newland.nsdk.dock_demo.utils.DeviceConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * This is a bridge activity which shows the available port and supported external device of the selection hub in MainActivity.
 */
public class PortBridgeActivity extends AppCompatActivity {
    private ActivityPortBridgeBinding binding;
    public static final String DEVICE_TYPE = "DeviceType";
    private int deviceType;
    private static final String DEViCE_NAME = "DeviceName";
    private String deviceName = "Wireless DH10";
    private List<BridgeItemBean> portsItemList;
    private List<BridgeItemBean> terminalItemList;
    private List<BridgeItemBean> functionItemList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPortBridgeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        initViews(savedInstanceState);
    }

    private void initViews(Bundle savedInstanceState) {
        SharedPreferences sharedPreferences = getSharedPreferences("PortBridgeActivity", MODE_PRIVATE);
        SharedPreferences.Editor mEditor = sharedPreferences.edit();
        deviceType = getIntent().getIntExtra(DEVICE_TYPE, 0);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        if (savedInstanceState != null) {
            deviceType = savedInstanceState.getInt(DEVICE_TYPE);
        }
        deviceName = TextUtils.isEmpty(getIntent().getStringExtra(DEViCE_NAME)) ? sharedPreferences.getString(DEViCE_NAME, "") : getIntent().getStringExtra(DEViCE_NAME);
        setTitle(deviceName);
        mEditor.putString(DEViCE_NAME, deviceName);
        mEditor.apply();
        portsItemList = getPortsItemList(deviceType);
        terminalItemList = getTerminalItemList(deviceType);
        if (deviceType == DeviceConfig.DeviceType.WIRELESS_DH10) {
            functionItemList = getFunctionItemList();
            binding.linearRecycleFunctions.setVisibility(View.VISIBLE);
            GridLayoutManager functionsLayoutManager = new GridLayoutManager(this, 3);
            binding.recycleFunctions.setLayoutManager(functionsLayoutManager);
            BridgeRecycleViewAdapter functionAdapter = new BridgeRecycleViewAdapter(functionItemList);
            functionAdapter.setListener(position -> {
                jumpToModuleActivity(functionItemList.get(position).itemName);
            });
            binding.recycleFunctions.addItemDecoration(new DividerGridItemDecoration(this));
            binding.recycleFunctions.setAdapter(functionAdapter);

        }

        BridgeRecycleViewAdapter portsAdapter = new BridgeRecycleViewAdapter(portsItemList);

        GridLayoutManager portGridLayoutManager = new GridLayoutManager(this, 3);
        GridLayoutManager terminalGridLayoutManager = new GridLayoutManager(this, 3);
        binding.recyclePorts.setLayoutManager(portGridLayoutManager);
        binding.recycleTerminals.setLayoutManager(terminalGridLayoutManager);
        portsAdapter.setListener((position) -> {
            jumpToModuleActivity(portsItemList.get(position).itemName);
        });
        BridgeRecycleViewAdapter terminalAdapter = new BridgeRecycleViewAdapter(terminalItemList);
        terminalAdapter.setListener((position) -> {
            jumpToModuleActivity(terminalItemList.get(position).itemName);
        });
        binding.recyclePorts.addItemDecoration(new DividerGridItemDecoration(this));
        binding.recycleTerminals.addItemDecoration(new DividerGridItemDecoration(this));
        binding.recyclePorts.setAdapter(portsAdapter);
        binding.recycleTerminals.setAdapter(terminalAdapter);
    }

    private List<BridgeItemBean> getPortsItemList(int deviceType) {
        List<BridgeItemBean> list = new ArrayList<>();
        List<String> itemNameList = DeviceConfig.getPortTypes(deviceType);
        for (int i = 0; i < itemNameList.size(); i++) {
            int picId = getDrawableId(itemNameList.get(i));
            BridgeItemBean bean = new BridgeItemBean(picId, itemNameList.get(i));
            list.add(bean);
        }
        return list;
    }

    private List<BridgeItemBean> getTerminalItemList(int deviceType) {
        List<BridgeItemBean> list = new ArrayList<>();
        List<String> terminalCaseList= DeviceConfig.getSupportedSlaveDevices(deviceType);
        for (int i = 0; i < terminalCaseList.size(); i++) {
            int picId = getDrawableId(terminalCaseList.get(i));
            BridgeItemBean bean = new BridgeItemBean(picId, terminalCaseList.get(i));
            list.add(bean);
        }
        return list;
    }

    private List<BridgeItemBean> getFunctionItemList() {
        List<BridgeItemBean> list = new ArrayList<>();
        List<String> functionCaseList = DeviceConfig.getFunctions();
        for (int i = 0; i < functionCaseList.size(); i++) {
            int picId = getDrawableId(functionCaseList.get(i));
            BridgeItemBean bean = new BridgeItemBean(picId, functionCaseList.get(i));
            list.add(bean);
        }
        return list;
    }

    private void jumpToModuleActivity(String itemName) {
        Intent intent = new Intent(PortBridgeActivity.this, ModuleActivity.class);
        String moduleTitle = deviceName + "_" + itemName;
        intent.putExtra("Title", moduleTitle);
        intent.putExtra("ModuleType", itemName);
        intent.putExtra(DEVICE_TYPE, deviceType);
        intent.putExtra(DEViCE_NAME, deviceName);
        startActivity(intent);
    }


    private int getDrawableId(String itemName) {
        switch (itemName) {
            case "USB1":
            case "USB2":
                return R.drawable.usb;
            case "RS232":
                return R.drawable.rs232;
            case "Ethernet":
                return R.drawable.ethernet;
            case "WifiApManager":
                return R.drawable.wifi_ap;
            case "LogManager":
                return R.drawable.logcat;
            default:
                return R.drawable.cashbox;
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(DEVICE_TYPE, deviceType);
    }
}