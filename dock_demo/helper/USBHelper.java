package com.newland.nsdk.dock_demo.helper;

import android.content.Context;
import android.hardware.usb.UsbConstants;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbEndpoint;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import android.util.Log;


import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * This is a helper class for USB connection and operations.
 */
public class USBHelper {
    private UsbDevice usbDevice;
    private UsbDeviceConnection usbDeviceConnection;
    private Context mContext;
    private UsbManager usbManager;
    private HashMap<String, UsbDevice> deviceHashMap;
    private static final String TAG = "USBHelper";
    private UsbEndpoint inEndpoint, outEndpoint;
    private UsbInterface usbInterface;

    public USBHelper(Context mContext) {
        this.mContext = mContext;
    }

    public void open()throws Exception {
        usbManager = (UsbManager) mContext.getSystemService(Context.USB_SERVICE);
        deviceHashMap = usbManager.getDeviceList();
        Set<Map.Entry<String, UsbDevice>> entrySet = deviceHashMap.entrySet();
        for (Map.Entry entry : entrySet) {
            usbDevice = (UsbDevice) entry.getValue();
            usbDeviceConnection = usbManager.openDevice(usbDevice);
            usbInterface = usbDevice.getInterface(findFirstCDC(usbDevice));
            if (openCDC(usbDeviceConnection, usbInterface)) {
                break;
            }
        }
    }
    public byte[] read(int length, int timeout) {
        byte[] readData = new byte[length];
        int bytesRead = usbDeviceConnection.bulkTransfer(inEndpoint, readData, readData.length, timeout);
        Log.d(TAG, "readLength:" + bytesRead);
        return readData;
    }

    public void write(byte[] data, int timeout) {
        int writtenBytes = usbDeviceConnection.bulkTransfer(outEndpoint, data, data.length, timeout);
        Log.d(TAG, "WrittenBytes:" + writtenBytes);
    }

    public void close() {
        if (usbDeviceConnection == null || usbInterface == null) {
            return;
        }
        setControlCommand(usbDeviceConnection, 0x22, 0x0000, null);
        usbDeviceConnection.releaseInterface(usbInterface);
        usbDeviceConnection.close();
    }

    private int findFirstCDC(UsbDevice device) {
        int interfaceCount = device.getInterfaceCount();


        for (int iIndex = 0; iIndex < interfaceCount; ++iIndex) {
            if (device.getInterface(iIndex).getInterfaceClass() == UsbConstants.USB_CLASS_CDC_DATA) {
                return iIndex;
            }
        }

        Log.i(TAG, "There is no CDC class interface");
        return -1;
    }

    private boolean openCDC(UsbDeviceConnection connection, UsbInterface mInterface) {
        if (connection.claimInterface(mInterface, true)) {
            Log.i(TAG, "Interface succesfully claimed");
        } else {
            Log.i(TAG, "Interface could not be claimed");
            return false;
        }

        // Assign endpoints
        int numberEndpoints = mInterface.getEndpointCount();
        for (int i = 0; i <= numberEndpoints - 1; i++) {
            UsbEndpoint endpoint = mInterface.getEndpoint(i);
            if (endpoint.getType() == UsbConstants.USB_ENDPOINT_XFER_BULK
                    && endpoint.getDirection() == UsbConstants.USB_DIR_IN) {
                inEndpoint = endpoint;
            } else if (endpoint.getType() == UsbConstants.USB_ENDPOINT_XFER_BULK
                    && endpoint.getDirection() == UsbConstants.USB_DIR_OUT) {
                outEndpoint = endpoint;
            }
        }

        if (outEndpoint == null || inEndpoint == null) {
            Log.i(TAG, "Interface does not have an IN or OUT interface");
            return false;
        }

        // Default Setup
        setControlCommand(connection, 0x20, 0, CDC_DEFAULT_LINE_CODING);
        setControlCommand(connection, 0x22, 0x003, null);

        return true;
    }

    private static final byte[] CDC_DEFAULT_LINE_CODING = new byte[]{
            (byte) 0x00, // Offset 0:4 dwDTERate
            (byte) 0xC2,
            (byte) 0x01,
            (byte) 0x00,
            (byte) 0x00, // Offset 5 bCharFormat (1 Stop bit)
            (byte) 0x00, // bParityType (None)
            (byte) 0x08  // bDataBits (8)
    };

    private void setControlCommand(UsbDeviceConnection connection, int request, int value, byte[] data) {
        int dataLength = 0;
        if (data != null) {
            dataLength = data.length;
        }
        int response = connection.controlTransfer(0x21, request, value, 0, data, dataLength, 0);
        Log.i(TAG, "Control Transfer Response: " + response);
    }
}
