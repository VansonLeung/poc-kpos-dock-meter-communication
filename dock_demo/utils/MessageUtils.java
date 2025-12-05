package com.newland.nsdk.dock_demo.utils;

public class MessageUtils {
    private String message = "";
    private String newMessage = "";
    public static final int NORMAL = 0;
    public static final int TIP = 1;
    public static final int ERROR = 2;

    public String showMessage(int type, String mess) {
        switch (type) {
            case NORMAL:
                message = "<font color = 'black'>" + mess + "</font>";
                break;
            case TIP:
                message = "<font color = 'blue'>" + mess + "</font>";
                break;
            case ERROR:
                message = "<font color = 'red'>" + mess + "</font>";
                break;
        }
        newMessage = message + "<br/>" + newMessage;
        return newMessage;
    }

    public void setNewMessage(String newMessage) {
        this.newMessage = newMessage;
    }
}
