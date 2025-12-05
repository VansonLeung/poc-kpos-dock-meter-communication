package com.newland.nsdk.dock_demo.fragment;

import android.content.Context;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.os.Parcelable;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;

import com.newland.nsdk.dock.Dock;
import com.newland.nsdk.dock.DockException;
import com.newland.nsdk.dock.DockWifiApManager;
import com.newland.nsdk.dock_demo.R;
import com.newland.nsdk.dock_demo.utils.DockExecutors;
import com.newland.nsdk.dock_demo.utils.EventMessage;
import com.newland.nsdk.dock_demo.utils.MessageUtils;
import com.newland.nsdk.dock_demo.utils.MyDialogUtils;

import org.greenrobot.eventbus.EventBus;

import java.util.List;

public class WifiApManagerFragment extends Fragment {
    private Context context;
    private DockWifiApManager wifiApManager;
    private EventBus eventBus;
    private TextView tvGetDeviceList, tvGetChannel, tvSetChannel, tvGetFilter, tvSetFilter, tvGetBlackWhiteList, tvSetBlackWhiteList, tvGetWifiApMac, tvOpenWifiAp, tvCloseWifiAp;


    public WifiApManagerFragment(Context context, Dock dock) {
        this.context = context;
        wifiApManager = dock.getWifiApManager();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = LayoutInflater.from(context).inflate(R.layout.fragment_wifi_ap_manager, null);
        initViews(view);
        return view;
    }

    private void initViews(View view) {
        eventBus = EventBus.getDefault();
        tvGetDeviceList = view.findViewById(R.id.tv_getDeviceList);
        tvGetChannel = view.findViewById(R.id.tv_getChannel);
        tvSetChannel = view.findViewById(R.id.tv_setChannel);
        tvGetFilter = view.findViewById(R.id.tv_GetFilter);
        tvSetFilter = view.findViewById(R.id.tv_setFilter);
        tvGetBlackWhiteList = view.findViewById(R.id.tv_getBlackWhiteList);
        tvSetBlackWhiteList = view.findViewById(R.id.tv_setBlackWhiteList);
        tvGetWifiApMac = view.findViewById(R.id.tv_getWifiApMAC);
        tvOpenWifiAp = view.findViewById(R.id.tv_openWifiAp);
        tvCloseWifiAp = view.findViewById(R.id.tv_closeWifiAp);
        tvGetDeviceList.setOnClickListener(l-> getDeviceList());
        tvGetChannel.setOnClickListener(l-> getChannel());
        tvSetChannel.setOnClickListener(l-> setChannel());
        tvGetFilter.setOnClickListener(l-> getFilter());
        tvSetFilter.setOnClickListener(l-> setFilter());
        tvSetBlackWhiteList.setOnClickListener(l-> setBlackWhiteList());
        tvGetBlackWhiteList.setOnClickListener(l-> getBlackWhiteList());
        tvGetWifiApMac.setOnClickListener(l-> getWifiApMac());
        tvOpenWifiAp.setOnClickListener(l-> openWifiAp());
        tvCloseWifiAp.setOnClickListener(l-> closeWifiAp());
    }

    private void getDeviceList() {
        DockExecutors.threadStart(()-> {
            try {
                List<String> list = wifiApManager.getDeviceList();
                if (list.size() != 0) {
                    for (String device : list) {
                        showNormalMessage(device);
                    }
                } else {
                    showTipMessage("No available devices.");
                }
            } catch (DockException e) {
                showErrorMessage(e.getMessage());
            }
        });
    }

    private void getChannel() {
        DockExecutors.threadStart(()-> {
            try {
                int channel = wifiApManager.getChannel();
                showNormalMessage("Current channel: " + channel);
            } catch (DockException e) {
                showErrorMessage(e.getMessage());
            }
        });
    }

    private void setChannel() {
        MyDialogUtils.createCustomDialog(context, "Set Channel", R.layout.dialog_wifi_ap_mananger, new MyDialogUtils.MyDialogCallback() {
            @Override
            public void onInit(View view) {
                LinearLayout llChannel = view.findViewById(R.id.linear_channel);
                llChannel.setVisibility(View.VISIBLE);
                LinearLayout llSetFilter = view.findViewById(R.id.linear_setFilter);
                llSetFilter.setVisibility(View.GONE);
                LinearLayout llBlackWhiteList = view.findViewById(R.id.linear_blackWhiteList);
                llBlackWhiteList.setVisibility(View.GONE);
                Switch swAutoReboot = view.findViewById(R.id.sw_setFilter_autoReboot);
                swAutoReboot.setVisibility(View.GONE);
            }

            @Override
            public void onResult(int id, View view) {
                EditText editChannel = view.findViewById(R.id.edit_channel);
                String channel = editChannel.getText().toString();
                if (TextUtils.isEmpty(channel)) {
                    showTipMessage("Channel shall not be null.");
                }
                DockExecutors.threadStart(()-> {
                    try {
                        wifiApManager.setChannel(Integer.parseInt(channel));
                        showNormalMessage("Set Channel success.");
                    } catch (DockException e) {
                        showErrorMessage(e.getMessage());
                    }
                });
            }
        });
    }

    private void getFilter() {
        DockExecutors.threadStart(()-> {
            try {
                int mode = wifiApManager.getChannel();
                showNormalMessage("Filter mode: " + getFilterName(mode));
            } catch (DockException e) {
                showErrorMessage(e.getMessage());
            }
        });
    }

    private void setFilter() {
        MyDialogUtils.createCustomDialog(context, "Set Filter", R.layout.dialog_wifi_ap_mananger, new MyDialogUtils.MyDialogCallback() {
            @Override
            public void onInit(View view) {
                LinearLayout llChannel = view.findViewById(R.id.linear_channel);
                llChannel.setVisibility(View.GONE);
                LinearLayout llSetFilter = view.findViewById(R.id.linear_setFilter);
                llSetFilter.setVisibility(View.VISIBLE);
                LinearLayout llBlackWhiteList = view.findViewById(R.id.linear_blackWhiteList);
                llBlackWhiteList.setVisibility(View.GONE);
                Switch swAutoReboot = view.findViewById(R.id.sw_setFilter_autoReboot);
                swAutoReboot.setVisibility(View.GONE);
            }

            @Override
            public void onResult(int id, View view) {
                Spinner spnFilterMode = view.findViewById(R.id.spn_filterMode);
                int filterMode = getFilterMode(spnFilterMode.getSelectedItem().toString());
                DockExecutors.threadStart(()-> {
                    try {
                        wifiApManager.setFilter(filterMode);
                        showNormalMessage("Set Filter success.");
                    } catch (DockException e) {
                        showErrorMessage(e.getMessage());
                    }
                });
            }
        });
    }

    private void getBlackWhiteList() {
        MyDialogUtils.createCustomDialog(context, "Get Black White List", R.layout.dialog_wifi_ap_mananger, new MyDialogUtils.MyDialogCallback() {
            @Override
            public void onInit(View view) {
                LinearLayout llChannel = view.findViewById(R.id.linear_channel);
                llChannel.setVisibility(View.GONE);
                LinearLayout llSetFilter = view.findViewById(R.id.linear_setFilter);
                llSetFilter.setVisibility(View.GONE);
                LinearLayout llBlackWhiteList = view.findViewById(R.id.linear_blackWhiteList);
                llBlackWhiteList.setVisibility(View.VISIBLE);
                Spinner operationType = view.findViewById(R.id.spn_blackWhiteOperationType);
                operationType.setVisibility(View.GONE);
                LinearLayout llMacAddress = view.findViewById(R.id.linear_macAddress);
                llMacAddress.setVisibility(View.GONE);
                Switch swAutoReboot = view.findViewById(R.id.sw_setFilter_autoReboot);
                swAutoReboot.setVisibility(View.GONE);
            }

            @Override
            public void onResult(int id, View view) {
                Spinner spnInfoType = view.findViewById(R.id.spn_blackWhiteListType);
                int type = "Add".equalsIgnoreCase(spnInfoType.getSelectedItem().toString()) ? 0 : 1;
                DockExecutors.threadStart(()-> {
                    try {
                        List<String> blackWhiteList = wifiApManager.getBlackWhiteList(type);
                        if (blackWhiteList.size() != 0) {
                            for (String listItem : blackWhiteList) {
                                showNormalMessage(listItem);
                            }
                        } else {
                            showTipMessage("No black white list.");
                        }
                    } catch (DockException e) {
                        showErrorMessage(e.getMessage());
                    }
                });
            }
        });
    }

    private void setBlackWhiteList() {
        MyDialogUtils.createCustomDialog(context, "Get Black White List", R.layout.dialog_wifi_ap_mananger, new MyDialogUtils.MyDialogCallback() {
            @Override
            public void onInit(View view) {
                LinearLayout llChannel = view.findViewById(R.id.linear_channel);
                llChannel.setVisibility(View.GONE);
                LinearLayout llSetFilter = view.findViewById(R.id.linear_setFilter);
                llSetFilter.setVisibility(View.GONE);
                LinearLayout llBlackWhiteList = view.findViewById(R.id.linear_blackWhiteList);
                llBlackWhiteList.setVisibility(View.VISIBLE);
                Switch swAutoReboot = view.findViewById(R.id.sw_setFilter_autoReboot);
                swAutoReboot.setVisibility(View.GONE);
            }

            @Override
            public void onResult(int id, View view) {
                Spinner spnInfoType = view.findViewById(R.id.spn_blackWhiteListType);
                int type = "Black List".equalsIgnoreCase(spnInfoType.getSelectedItem().toString()) ? 0 : 1;
                Spinner spnOperationType = view.findViewById(R.id.spn_blackWhiteOperationType);
                int operationType = "Add".equals(spnOperationType.getSelectedItem().toString()) ? 0 : 1;
                EditText editMacAddress = view.findViewById(R.id.edit_macAddress);
                String macAddress = editMacAddress.getText().toString();
                if (TextUtils.isEmpty(macAddress)) {
                    showTipMessage("MAC address shall not be null.");
                    return;
                }
                DockExecutors.threadStart(()-> {
                    try {
                        wifiApManager.setBlackWhiteList(type, operationType, new String[] {macAddress});
                        showTipMessage("Set black white success.");
                    } catch (DockException e) {
                        showErrorMessage(e.getMessage());
                    }
                });
            }
        });
    }

    private void getWifiApMac() {
        DockExecutors.threadStart(()-> {
            try {
                String MAC = wifiApManager.getWifiApMac();
                showNormalMessage("MAC: " + MAC);
            } catch (DockException e) {
                showErrorMessage(e.getMessage());
            }
        });
    }

    private void openWifiAp() {
        DockExecutors.threadStart(()-> {
            try {
                wifiApManager.openWifiAp();
                showNormalMessage("Open Wifi Ap success.");
            } catch (DockException e) {
                showErrorMessage(e.getMessage());
            }
        });
    }

    private void closeWifiAp() {
        DockExecutors.threadStart(()-> {
            try {
                wifiApManager.closeWifiAp();
                showNormalMessage("Close Wifi Ap success.");
            } catch (DockException e) {
                showErrorMessage(e.getMessage());
            }
        });
    }


    private void showMessage(int type, String message) {
        eventBus.post(new EventMessage(type, message));
    }

    private void showNormalMessage(String message) {
        showMessage(MessageUtils.NORMAL, message);
    }

    private void showTipMessage(String message) {
        showMessage(MessageUtils.TIP, message);
    }

    private void showErrorMessage(String message) {
        showMessage(MessageUtils.ERROR, message);
    }
    private int getFilterMode(String modeStr) {
        switch (modeStr) {
            case "White List Accessible":
                return 1;
            case "Close Filter":
                return 2;
            default:
                return 0;
        }
    }
    private String getFilterName(int mode) {
        switch (mode) {
            case 0:
                return "Black List Disabled";
            case 1:
                return "White List Accessible";
            case 2:
                return "Close Filter";
        }
        return null;
    }
}