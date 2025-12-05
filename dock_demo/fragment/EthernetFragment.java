package com.newland.nsdk.dock_demo.fragment;

import android.content.Context;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;

import com.newland.nsdk.dock.Dock;
import com.newland.nsdk.dock.DockEthernet;
import com.newland.nsdk.dock.DockException;
import com.newland.nsdk.dock.model.EthernetConfig;
import com.newland.nsdk.dock_demo.R;
import com.newland.nsdk.dock_demo.utils.DockExecutors;
import com.newland.nsdk.dock_demo.utils.EventMessage;
import com.newland.nsdk.dock_demo.utils.MessageUtils;
import com.newland.nsdk.dock_demo.utils.MyDialogUtils;

import org.greenrobot.eventbus.EventBus;

public class EthernetFragment extends Fragment {
    private TextView tvGetEthernetConfig, tvSetEthernetConfig, tvTcpPortForward;
    private Context context;
    private EventBus eventBus;
    private DockEthernet dockEthernet;
    public EthernetFragment(Context context, Dock dock) {
        this.context = context;
        dockEthernet = dock.getEthernet();
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = LayoutInflater.from(context).inflate(R.layout.fragment_ethernet, null);
        initViews(view);
        return view;
    }

    private void initViews(View view) {
        eventBus = EventBus.getDefault();
        tvGetEthernetConfig = view.findViewById(R.id.tv_getEternetConfig);
        tvSetEthernetConfig = view.findViewById(R.id.tv_setEthernetConfig);
        tvTcpPortForward = view.findViewById(R.id.tv_tcpPortForward);
        tvGetEthernetConfig.setOnClickListener(l-> getEthernetConfig());
        tvSetEthernetConfig.setOnClickListener(l-> setEthernetConfig());
        tvTcpPortForward.setOnClickListener(l-> tcpPortForward());
    }

    private void getEthernetConfig() {
        DockExecutors.threadStart(() -> {
            try {
                EthernetConfig config = dockEthernet.getConfig();
                showNormalMessage("IP Address: " + config.ipAddress);
                showNormalMessage("Gate Way: " + config.gateway);
                showNormalMessage("Subnet Mask: " + config.subnetMask);
                showNormalMessage("DNS: " + config.dns);
                showNormalMessage("MAC Address: " + dockEthernet.getMacAddress());
                showNormalMessage("DHCP enable: " + dockEthernet.isDhcpEnabled());
            } catch (DockException e) {
                showErrorMessage(e.getMessage());
            }
        });
    }

    private void setEthernetConfig() {
        MyDialogUtils.createCustomDialog(context, "Set Ethernet Configuration", R.layout.dialog_set_ethernet_config, new MyDialogUtils.MyDialogCallback2() {
            @Override
            public void onResult(int id, View view) {
                EditText editIPAddress = view.findViewById(R.id.edit_ipAddress);
                EditText editGateWay = view.findViewById(R.id.edit_gateWay);
                EditText editSubnetMask = view.findViewById(R.id.edit_subnetMask);
                EditText editDNS = view.findViewById(R.id.edit_dns);
                Switch swDHCPEnable = view.findViewById(R.id.sw_enbaleDHCP);
                EthernetConfig config = new EthernetConfig();
                config.ipAddress = TextUtils.isEmpty(editIPAddress.getText().toString()) ? "" : editIPAddress.getText().toString();
                config.gateway = TextUtils.isEmpty(editGateWay.getText().toString()) ? "" : editGateWay.getText().toString();
                config.subnetMask = TextUtils.isEmpty(editSubnetMask.getText().toString()) ? "" : editSubnetMask.getText().toString();
                config.dns = TextUtils.isEmpty(editDNS.getText().toString()) ? "" : editDNS.getText().toString();
                DockExecutors.threadStart(()-> {
                    try {
                        dockEthernet.setConfig(config);
                        if (swDHCPEnable.isChecked()) {
                            dockEthernet.enableDhcp();
                        }
                        showNormalMessage("Set Ethernet configuration success.");
                    } catch (DockException e) {
                        showErrorMessage(e.getMessage());
                    }
                });
            }
        });
    }

    private void tcpPortForward() {
        MyDialogUtils.createCustomDialog(context, "TCP Port Foward", R.layout.dialog_tcp_forward, new MyDialogUtils.MyDialogCallback2() {
            @Override
            public void onResult(int id, View view) {
                EditText editTcpPort = view.findViewById(R.id.edit_tcpPort);
                Switch swEnbale =view.findViewById(R.id.sw_enableTcpForward);
                if (TextUtils.isEmpty(editTcpPort.getText().toString())) {
                    showTipMessage("TCP Port shall not be null.");
                }
                DockExecutors.threadStart(()-> {
                    try {
                        dockEthernet.tcpPortForward(Integer.parseInt(editTcpPort.getText().toString()), swEnbale.isChecked());
                        showNormalMessage("TCP port forward success.");
                    } catch (DockException e) {
                        showErrorMessage(e.getMessage());
                    }
                });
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



}