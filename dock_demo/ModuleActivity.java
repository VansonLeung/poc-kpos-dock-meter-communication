package com.newland.nsdk.dock_demo;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.text.Html;
import android.text.method.ScrollingMovementMethod;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.newland.nsdk.dock.Dock;
import com.newland.nsdk.dock.DockException;
import com.newland.nsdk.dock.DockManager;

import com.newland.nsdk.dock.ServiceCallback;
import com.newland.nsdk.dock.model.USBInfo;
import com.newland.nsdk.dock_demo.databinding.ActivityModuleBinding;
import com.newland.nsdk.dock_demo.fragment.EthernetFragment;
import com.newland.nsdk.dock_demo.fragment.USBFragment;
import com.newland.nsdk.dock_demo.fragment.WifiApManagerFragment;
import com.newland.nsdk.dock_demo.utils.DeviceConfig;
import com.newland.nsdk.dock_demo.utils.EventMessage;
import com.newland.nsdk.dock_demo.utils.MessageUtils;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.Locale;

/**
 * This is an activity showing the test items of selection device ports or external device in the bridge activity.
 */
public class ModuleActivity extends AppCompatActivity {
    private ActivityModuleBinding binding;
    private static final int MESSAGE = 90;
    private static final int CLEAR = 91;
    private String moduleName;
    private String deviceName;
    private int deviceType;
    private int portType;
    private Dock dock;
    private MessageUtils messageUtils;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityModuleBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        moduleName = getIntent().getStringExtra("ModuleType");
        deviceName = getIntent().getStringExtra("DeviceName");
        deviceType = getIntent().getIntExtra("DeviceType", DeviceConfig.DeviceType.WIRELESS_DH10);
        if (deviceType == DeviceConfig.DeviceType.WIRELESS_DH10) {
            initDock();
        }
        initViews();
    }

    private void initDock() {
        dock = DockManager.getDock(this);
        boolean isSupportDock = dock.isSupported();
        if (!isSupportDock) {
            showTipMessage("This device does not support wireless dock service, you can choose other dock device to connect...");
            return;
        }
        try {
            dock.init(new ServiceCallback() {
                @Override
                public void onStatusChanged(int i) throws RemoteException {

                }

                @Override
                public void onConnectionChanged(boolean isConnect) throws RemoteException {
                    if (isConnect) {
                        binding.tvModule.setText("Wireless DH10 is connected");
                    }
                }

                @Override
                public void onUsbDeviceChanged(int i, USBInfo usbInfo, boolean b) throws RemoteException {

                }

                @Override
                public IBinder asBinder() {
                    return null;
                }
            });
        } catch (DockException e) {
            showErrorMessage(String.format(Locale.US,"Failed to init Dock[%d]:%s", e.getCode(), e.getMessage()));
        }
    }

    private void initViews() {
        messageUtils = new MessageUtils();
        binding.tvModule.setMovementMethod(ScrollingMovementMethod.getInstance());

        String moduleTitle = getIntent().getStringExtra("Title");
        setTitle(moduleTitle);
        switch (moduleName) {
            case "USB1":
                replaceFragment(new USBFragment(this, dock, DeviceConfig.PortTypes.USB1, deviceType));
                break;
            case "USB2":
                replaceFragment(new USBFragment(this, dock, DeviceConfig.PortTypes.USB2, deviceType));
                break;
            case "Ethernet":
                replaceFragment(new EthernetFragment(this, dock));
                break;
            case "WifiApManager":
                replaceFragment(new WifiApManagerFragment(this, dock));
                break;
        }
        binding.btnClear.setOnClickListener(l-> clearMessage());
    }


    private void clearMessage() {
        Message message = new Message();
        message.what = CLEAR;
        mHandler.sendMessage(message);
    }

    private void showMessage(int type, String message) {
        Message mess = new Message();
        mess.what = MESSAGE;
        mess.obj = message;
        mHandler.sendMessage(mess);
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


    private Handler mHandler = new Handler(Looper.getMainLooper(), message -> {
        switch (message.what) {
            case MESSAGE:
                binding.tvModule.setText(Html.fromHtml(messageUtils.showMessage(message.what, message.obj.toString()), null, null));
                break;
            case CLEAR:
                binding.tvModule.setText("");
                messageUtils.setNewMessage("");
                break;
        }
        return true;
    });

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        switch (deviceType) {
            case DeviceConfig.DeviceType.WIRELESS_DH10:
                getMenuInflater().inflate(R.menu.dh10w_module_menu, menu);
                break;
        }

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()) {
            case R.id.connectDevice:
                dock.startSettings();
                return true;
            case R.id.dh10w_usb1:
            case R.id.dh10_usb1:
                replaceTitle("USB1");
                replaceFragment(new USBFragment(this, dock, DeviceConfig.PortTypes.USB1, deviceType));
                return true;
            case R.id.dh10w_usb2:
            case R.id.dh10_usb2:
                replaceTitle("USB2");
                replaceFragment(new USBFragment(this, dock, DeviceConfig.PortTypes.USB2, deviceType));
                return true;
            case android.R.id.home:
                Intent intent = new Intent(ModuleActivity.this, PortBridgeActivity.class);
                intent.putExtra("DeviceType", deviceType);
                startActivity(intent);
                finish();
                return true;

        }
        return super.onOptionsItemSelected(item);
    }

    private void replaceTitle(String itemName) {
        setTitle(deviceName + "_" + itemName);
    }

    private void replaceFragment(Fragment fragment) {
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frame, fragment).commit();
    }


    @Override
    protected void onStart() {
        super.onStart();
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
    }

    @Subscribe(threadMode = ThreadMode.ASYNC, sticky = true, priority = 1)
    public void onReceiveMsg(EventMessage eventMessage) {
        runOnUiThread(()-> {
           binding.tvModule.setText(Html.fromHtml(messageUtils.showMessage(eventMessage.getType(), eventMessage.getMessage()), null, null));
        });
    }
}