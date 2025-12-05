package com.newland.nsdk.dock_demo.utils;

public class EnumUtils {
    public static String getParityBit(String tempStr) {
        switch (tempStr) {
            case "Odd Check":
                return "O";
            case "Even Check":
                return "E";
            default:
                return "N";
        }
    }
}
