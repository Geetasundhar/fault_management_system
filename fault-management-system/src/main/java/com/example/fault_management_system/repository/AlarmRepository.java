package com.example.fault_management_system.repository;

import com.example.fault_management_system.model.Alarm;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AlarmRepository
extends MongoRepository<Alarm, String> {

List<Alarm>
findByDeviceNameAndInterfaceNameAndStatusAndType(
    String deviceName,
    String interfaceName,
    String status,
    String type
);

List<Alarm>
findByDeviceNameAndHierarchyLevelAndStatusAndType(
    String deviceName,
    String hierarchyLevel,
    String status,
    String type
);

List<Alarm>
findByAlarmState(
    String alarmState
);
List<Alarm>
findByDeviceNameAndStatusAndType(
        String deviceName,
        String status,
        String type
);

List<Alarm>
findByDeviceNameAndStatusAndAlarmStateAndType(
        String deviceName,
        String status,
        String type
);

}