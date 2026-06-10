package com.example.fault_management_system.repository;

import com.example.fault_management_system.model.FSM;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface FSMRepository
        extends MongoRepository<FSM, String> {

    Optional<FSM> findByDeviceNameAndInterfaceNameAndType(
            String deviceName,
            String interfaceName,
            String type
    );

    Optional<FSM> findByDeviceNameAndType(
            String deviceName,
            String type
    );
}