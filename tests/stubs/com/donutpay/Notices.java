package com.donutpay;
final class Notices {
    static final java.util.List<String> LOG = new java.util.ArrayList<>();
    static void push(String s) { LOG.add(s); }
    static void push(String s, int c) { LOG.add(s); }
}
