package com.example.fault_management_system.repository;

import com.example.fault_management_system.model.Alarm;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AlarmRepository
        extends MongoRepository<Alarm, String> {

    List<Alarm>
    findByDeviceNameAndInterfaceNameAndStatus(
            String deviceName,
            String interfaceName,
            String status
    );
}