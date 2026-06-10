package com.example.fault_management_system.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "network_hierarchy")
public class NetworkHierarchy {

    @Id
    private String id;

    private String deviceName;

    private String parentDevice;

    private String hierarchyLevel;

    public NetworkHierarchy() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getParentDevice() {
        return parentDevice;
    }

    public void setParentDevice(String parentDevice) {
        this.parentDevice = parentDevice;
    }

    public String getHierarchyLevel() {
        return hierarchyLevel;
    }

    public void setHierarchyLevel(String hierarchyLevel) {
        this.hierarchyLevel = hierarchyLevel;
    }
}