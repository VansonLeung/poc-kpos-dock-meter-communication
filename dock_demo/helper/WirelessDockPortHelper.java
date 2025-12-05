package com.newland.nsdk.dock_demo.helper;

import android.content.Context;

import com.newland.nsdk.dock.Dock;
import com.newland.nsdk.dock.DockException;
import com.newland.nsdk.dock.DockPort;
import com.newland.nsdk.dock.DockUSB;
import com.newland.nsdk.dock_demo.utils.DeviceConfig;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

//This is a helper class for Wireless DH10 device.
public class WirelessDockPortHelper {
    private Dock dock;
    private DockUSB usb;
    private DockPort port;
    private int portType;
    private int deviceType;
    private boolean isReading = false;

    public WirelessDockPortHelper(DockUSB usb, int portType) {
        this.usb = usb;
        this.portType = portType;
    }

    public WirelessDockPortHelper(DockPort port, int portType) {
        this.port = port;
        this.portType = portType;
    }

    public WirelessDockPortHelper(Dock dock, int portType, int deviceType) {
        this.portType = portType;
        this.deviceType = deviceType;
        this.dock = dock;
           switch (portType) {
               case DeviceConfig.PortTypes.USB1:
                   usb = dock.getUsbManager().getUSB(1);
                   break;
               case DeviceConfig.PortTypes.USB2:
                   usb = dock.getUsbManager().getUSB(2);
                   break;
               case DeviceConfig.PortTypes.RS232:
                   port = dock.getPortManager().getPort(portType, "115200,8,N,1");
                   break;
           }

    }

    public WirelessDockPortHelper(Dock dock) {
        this.dock = dock;

    }

    public void open() throws DockException{
        if (deviceType == DeviceConfig.DeviceType.WIRELESS_DH10) {
            switch (portType) {
                case DeviceConfig.PortTypes.USB1:
                case DeviceConfig.PortTypes.USB2:
                    usb.open();
                    break;
                case DeviceConfig.PortTypes.RS232:
                    port.open();
                    break;
            }
        }
    }

    public void close() throws DockException {
        switch (portType) {
            case DeviceConfig.PortTypes.USB1:
            case DeviceConfig.PortTypes.USB2:
                if (usb != null) {
                    usb.close();
                }
                break;
            case DeviceConfig.PortTypes.RS232:
                if (port != null) {
                    port.close();
                }
                break;
        }
    }

    /**
     *
     * @param timeout   Unit:s
     * @param listener
     * @throws DockException
     */
    public void readData(int timeout, int readLength, USBDataListener listener) throws DockException {
        int readCount = 0;
        int remainLength = readLength;
        if (readLength < 0) {
            throw new DockException("Read Length shall be >=0.", -6);
        }
        if (timeout < 0) {
            throw new DockException("Timeout shall be >=0.", -6);
        }
        if (isReading) {
            return;
        }
        long startTime = System.currentTimeMillis();
        long endTime = startTime + timeout * 1000L;
        byte[] result = null;
        ByteArrayOutputStream bao = new ByteArrayOutputStream();
        while (endTime - System.currentTimeMillis() > 0) {
            isReading = true;
            byte[] data = null;
            if (deviceType == DeviceConfig.DeviceType.WIRELESS_DH10) {
                if (portType == DeviceConfig.PortTypes.USB1 || portType == DeviceConfig.PortTypes.USB2) {
                    data = usb.read(remainLength, 1000);
                } else if (portType == DeviceConfig.PortTypes.RS232) {
                    data = port.read(remainLength, 1000);
                }
            }
            if (data == null || data.length == 0) {
                continue;
            } else {
                try {
                    bao.write(data);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            readCount += data.length;
            remainLength = readLength - data.length;
            if (readCount >= readLength) {
                break;
            }
        }
        listener.onReceiveData(bao.toByteArray());
        try {
            bao.flush();
            bao.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        isReading = false;
        listener.onFinish();
    }

    public void writeData(byte[] data, int timeout) throws DockException {
        if (data == null || data.length == 0) {
            throw new DockException("Data to be written shall not be null", -6);
        }
        int remainLength = data.length;
        byte[] writeData = null;
        int writeLength = 4096;
        int writtenLength = 0;
        long startTime = System.currentTimeMillis();
        long endTime = startTime + timeout * 1000L;
        while (endTime - System.currentTimeMillis() > 0) {
            if (remainLength < 4096) {
                writeLength = remainLength;
            }
            writeData = new byte[writeLength];
            System.arraycopy(data, writtenLength, writeData, 0, writeLength);
            if (portType == DeviceConfig.PortTypes.USB1 || portType == DeviceConfig.PortTypes.USB2) {
                usb.write(writeData);
            } else if (portType == DeviceConfig.PortTypes.RS232) {
                port.write(writeData);
            }
            writtenLength += writeLength;
            remainLength -= writeLength;
            if (writtenLength >= data.length) {
                break;
            }
        }

    }

    public void openCashBox() throws DockException{
        dock.getCashBox().open();
    }








    public interface USBDataListener {
        void onReceiveData(byte[] data);

        void onFinish();

        void onError(int errorCode, String errorMessage);
    }



}
