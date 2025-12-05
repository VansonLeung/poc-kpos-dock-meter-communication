package com.newland.nsdk.dock_demo.utils;

import java.util.ArrayList;
import java.util.List;

public class DeviceConfig {
    public static final int PORTS = 1;
    public static final int TERMINALS = 2;


    public static class DeviceType {
        public static final int WIRELESS_DH10 = 0;
    }

    public static class PortTypes {
        public static final int USB1 = 0;
        public static final int USB2 = 1;
        public static final int RS232 = 2;
        public static final int ETHERNET = 3;
    }




    public static List<String> getSupportedSlaveDevices(int deviceType) {
        List<String> supportedSlaveDevices = new ArrayList<>();
        switch (deviceType) {
            case DeviceType.WIRELESS_DH10:
                break;
        }
        return supportedSlaveDevices;
    }

    public static List<String> getFunctions() {
        List<String> functions = new ArrayList<>();
        functions.add("WifiApManager");
        return functions;
    }

    public static List<String> getPortTypes(int deviceType) {
        List<String> portTypes = new ArrayList<>();
        switch (deviceType) {
            case DeviceType.WIRELESS_DH10:
                portTypes.add("USB1");
                portTypes.add("USB2");
                portTypes.add("Ethernet");
                break;
        }
        return portTypes;
    }

}
