package com.example.fault_management_system.service;

import com.example.fault_management_system.model.NetworkHierarchy;
import com.example.fault_management_system.repository.NetworkHierarchyRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class NetworkHierarchyService {

    private final NetworkHierarchyRepository
            networkHierarchyRepository;

    public NetworkHierarchyService(
            NetworkHierarchyRepository networkHierarchyRepository
    ) {
        this.networkHierarchyRepository =
                networkHierarchyRepository;
    }

    public NetworkHierarchy getHierarchy(
            String deviceName
    ) {

        Optional<NetworkHierarchy> hierarchy =
                networkHierarchyRepository
                        .findByDeviceName(
                                deviceName
                        );

        return hierarchy.orElse(null);
    }

    public String getParentDevice(
            String deviceName
    ) {

        NetworkHierarchy hierarchy =
                getHierarchy(deviceName);

        if (hierarchy == null) {

            return null;
        }

        return hierarchy.getParentDevice();
    }

    public String getHierarchyLevel(
            String deviceName
    ) {

        NetworkHierarchy hierarchy =
                getHierarchy(deviceName);

        if (hierarchy == null) {

            return null;
        }

        return hierarchy.getHierarchyLevel();
    }
}