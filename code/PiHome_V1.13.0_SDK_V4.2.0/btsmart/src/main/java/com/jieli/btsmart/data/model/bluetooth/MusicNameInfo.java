package com.jieli.btsmart.data.model.bluetooth;

import androidx.annotation.NonNull;

/**
 * Music name info
 */
public class MusicNameInfo {
    private int cluster;  //Cluster number -- used to locate the file path
    private String name;  //Music name

    public MusicNameInfo() {
    }

    public MusicNameInfo(int cluster, String name) {
        setCluster(cluster);
        setName(name);
    }

    public int getCluster() {
        return cluster;
    }

    public void setCluster(int cluster) {
        this.cluster = cluster;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
    @NonNull
    @Override
    public String toString() {
        return "MusicNameInfo{" +
                "cluster=" + cluster +
                ", name='" + name + '\'' +
                '}';
    }
}
