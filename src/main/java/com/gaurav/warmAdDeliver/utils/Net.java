package com.gaurav.warmAdDeliver.utils;

import java.net.InetAddress;

public class Net {
    public static boolean isValidIp(String ip) {
        try { InetAddress.getByName(ip); return true; }
        catch (Exception e) { return false; }
    }
}