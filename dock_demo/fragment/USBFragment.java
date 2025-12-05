package com.newland.nsdk.dock_demo.fragment;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.fragment.app.Fragment;

import com.newland.nsdk.dock.Dock;
import com.newland.nsdk.dock.DockException;
import com.newland.nsdk.dock.DockUSB;
import com.newland.nsdk.dock.DockUSBManager;
import com.newland.nsdk.dock_demo.R;
import com.newland.nsdk.dock_demo.helper.WirelessDockPortHelper;
import com.newland.nsdk.dock_demo.utils.DeviceConfig;
import com.newland.nsdk.dock_demo.utils.DockExecutors;
import com.newland.nsdk.dock_demo.utils.EventMessage;
import com.newland.nsdk.dock_demo.utils.ISOUtils;
import com.newland.nsdk.dock_demo.utils.MessageUtils;

import org.greenrobot.eventbus.EventBus;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

//This is used for operating USB(open, read, write).
public class USBFragment extends Fragment {
    private Context mContext;
    private ImageView ivUsbState;
    private int portType = DeviceConfig.PortTypes.USB1;
    private int deviceType =  DeviceConfig.DeviceType.WIRELESS_DH10;
    private Dock dock;
    private DockUSBManager usbManager;
    private DockUSB usb = null;
    private WirelessDockPortHelper wirelessDockPortHelper;
    private EventBus eventBus;
    private boolean isOpen;
    private CheckBox cbOpenUSB;

    public USBFragment(Context mContext, Dock dock, int portType, int deviceType) {
        this.mContext = mContext;
        this.dock = dock;
        this.portType = portType;
        this.deviceType = deviceType;
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_u_s_b, null);
        initViews(view);
        return view;
    }

    private void initViews(View view) {
        eventBus = EventBus.getDefault();
        showNormalMessage("You can click the menu items on the right-top of the interface to skip to other test module or connect to wireless DH10 conveniently.");
        if (deviceType == DeviceConfig.DeviceType.WIRELESS_DH10) {
            usbManager = dock.getUsbManager();
        }
        cbOpenUSB = view.findViewById(R.id.cbOpenUSB);
        ivUsbState = view.findViewById(R.id.iv_usbState);
        ivUsbState.setTag(R.drawable.disconnect);

        CheckBox cbDataOperations = view.findViewById(R.id.cb_dataOperations);
        LinearLayout llCollapse = view.findViewById(R.id.linear_collapseView);
        llCollapse.setVisibility(View.GONE);
        RadioGroup rgReadWrite = view.findViewById(R.id.rg_readWrite);
        RadioButton rbReadData = view.findViewById(R.id.rb_readData);
        RadioButton rbWriteData = view.findViewById(R.id.rb_writeData);
        LinearLayout llWriteParameters = view.findViewById(R.id.linear_writeDataParameters);
        LinearLayout llReadParameters = view.findViewById(R.id.linear_readDataParameters);
        llWriteParameters.setVisibility(View.GONE);
        llReadParameters.setVisibility(View.VISIBLE);
        ImageView ivDataState = view.findViewById(R.id.iv_dataState);
        Button btnConfirm = view.findViewById(R.id.btn_readWriteConfirm);
        cbOpenUSB.setOnCheckedChangeListener((compoundButton, isChecked) -> {
            if (isChecked) {
                cbDataOperations.setChecked(false);
                if (!isOpen) {
                    openUSB();
                } else {
                    closeUSB();
                }
            }
        });
        cbDataOperations.setOnCheckedChangeListener(((compoundButton, isChecked) -> {
            llCollapse.setVisibility(View.VISIBLE);
            if (isChecked) {
                cbOpenUSB.setChecked(false);
                llCollapse.setVisibility(View.VISIBLE);
                rgReadWrite.setVisibility(View.VISIBLE);
                rbReadData.setChecked(true);
                ivDataState.setImageResource(R.drawable.read);
                rgReadWrite.setOnCheckedChangeListener((radioGroup, i) -> {
                    if (rbReadData.isChecked()) {
                        llWriteParameters.setVisibility(View.GONE);
                        llReadParameters.setVisibility(View.VISIBLE);
                        ivDataState.setImageResource(R.drawable.read);
                    } else if (rbWriteData.isChecked()) {
                        llReadParameters.setVisibility(View.GONE);
                        llWriteParameters.setVisibility(View.VISIBLE);
                        ivDataState.setImageResource(R.drawable.write);
                    }
                });
            } else {
                llCollapse.setVisibility(View.GONE);
                ivDataState.setImageResource(R.drawable.no_transmit);
            }

        }));
        btnConfirm.setOnClickListener(l-> {
            if (rbReadData.isChecked()) {
                readData(view);
            } else if (rbWriteData.isChecked()) {
                writeData(view);
            }
        });




    }

    private void openUSB() {
        if (isOpen) {
            return;
        }
        if (deviceType == DeviceConfig.DeviceType.WIRELESS_DH10) {
            DockExecutors.threadStart(()-> {
                try {
                    //USB1->1, USB2->2
                    usb = usbManager.getUSB(portType + 1);
                    wirelessDockPortHelper = new WirelessDockPortHelper(usb, DeviceConfig.PortTypes.USB2);
                    wirelessDockPortHelper.open();
                    showNormalMessage(String.format(Locale.US, "Open USB%d success.", portType + 1));
                    //In order to change the button status.
                    ivUsbState.setImageResource(R.drawable.connect);
                    ivUsbState.setTag(R.drawable.connect);
                    isOpen = true;
                    setCheckBoxText("Close USB");
                    cbOpenUSB.setChecked(false);
                } catch (DockException e) {
                    showErrorMessage(String.format(Locale.US, "Failed to open USB%d[%d]:%s", portType + 1, e.getCode(), e.getMessage()));
                    ivUsbState.setImageResource(R.drawable.disconnect);
                    cbOpenUSB.setChecked(false);
                }
            });
        }

    }

    private void writeData(View view) {
        if (!isOpen) {
            showTipMessage("Please open USB first");
            return;
        }
        if (deviceType == DeviceConfig.DeviceType.WIRELESS_DH10) {
            if (usb == null) {
                showTipMessage("Please open usb first.");
                return;
            }
            DockExecutors.threadStart(()-> {
                CheckBox cbHex = view.findViewById(R.id.cb_hex);
                EditText editData = view.findViewById(R.id.edit_usb_write_data);
                EditText editTimeout = view.findViewById(R.id.edit_usb_read_timeout);
                int timeout = Integer.parseInt(editTimeout.getText().toString());
                byte[] data = null;
                if (cbHex.isChecked()) {
                    data = ISOUtils.hex2byte(editData.getText().toString());
                } else {
                    data = editData.getText().toString().getBytes(StandardCharsets.US_ASCII);
                }

                try {
                    wirelessDockPortHelper.writeData(data, timeout);
                    showNormalMessage("Write data success.");
                } catch (DockException e) {
                    showErrorMessage(String.format(Locale.US, "Failed to write data[%d]:%s", e.getCode(), e.getMessage()));
                }
            });
        }


    }

    private void readData(View view) {
        if (!isOpen) {
            showTipMessage("Please open USB first");
            return;
        }
        if (deviceType == DeviceConfig.DeviceType.WIRELESS_DH10) {
            if (usb == null) {
                showTipMessage("Please open usb first.");
                return;
            }
            DockExecutors.threadStart(()-> {
                EditText editTimeout = view.findViewById(R.id.edit_usb_read_timeout);
                int timeout = 0;
                if (!TextUtils.isEmpty(editTimeout.getText().toString())) {
                    timeout = Integer.parseInt(editTimeout.getText().toString());
                }
                EditText editLength = view.findViewById(R.id.edit_usb_read_length);
                int length = 0;
                if (!TextUtils.isEmpty(editLength.getText().toString())) {
                    length = Integer.parseInt(editLength.getText().toString());
                }
                try {
                    wirelessDockPortHelper.readData(timeout, length, new WirelessDockPortHelper.USBDataListener() {
                        @Override
                        public void onReceiveData(byte[] data) {
                            showNormalMessage("ReadData:" + ISOUtils.hexString(data));
                        }

                        @Override
                        public void onFinish() {
                            showTipMessage("Finish reading.");
                        }

                        @Override
                        public void onError(int errorCode, String errorMessage) {
                            showErrorMessage(String.format(Locale.US, "Failed to read data[%d]:%s", errorCode, errorMessage));
                        }
                    });
                } catch (DockException e) {
                    e.printStackTrace();
                }
            });
        }

    }

    private void closeUSB() {
        if (!isOpen) {
            showTipMessage("Please open USB first");
            return;
        }
        if (deviceType == DeviceConfig.DeviceType.WIRELESS_DH10) {
            DockExecutors.threadStart(()-> {
                try {
                    usb.close();
                    usb = null;
                    ivUsbState.setImageResource(R.drawable.disconnect);
                    setTag(ivUsbState, R.drawable.disconnect);
                    isOpen = false;
                    showNormalMessage("Close USB port success.");
                    setCheckBoxText("Open USB");
                    cbOpenUSB.setChecked(false);
                } catch (DockException e) {
                    showErrorMessage("Failed to close USB port");
                    cbOpenUSB.setChecked(false);
                }
            });
        }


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

    private void setTag(ImageView view, int pictureId) {
        view.setTag(pictureId);
    }

    //Change the text of Check Box(Open USB)
    private void setCheckBoxText(String text) {
        Message message = new Message();
        message.obj = text;
        mHandler.sendMessage(message);
    }

    private Handler mHandler = new Handler(Looper.getMainLooper(), message -> {
        cbOpenUSB.setText(message.obj.toString());
        return true;
    });
}