package com.danz.hosting;
public final class NodeRuntime {
    static { System.loadLibrary("danznode"); }
    private NodeRuntime() {}
    public static native int startNode(String[] args);
}
