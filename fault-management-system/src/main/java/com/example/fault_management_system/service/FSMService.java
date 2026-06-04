package com.example.fault_management_system.service;

import com.example.fault_management_system.model.FSM;
import com.example.fault_management_system.model.Inventory;
import com.example.fault_management_system.repository.FSMRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class FSMService {

    private final FSMRepository fsmRepository;

    public FSMService(FSMRepository fsmRepository) {
        this.fsmRepository = fsmRepository;
    }

    public void updateFSM(Inventory inventory) {

        Optional<FSM> optionalFSM =
                fsmRepository.findByDeviceNameAndInterfaceName(
                        inventory.getDeviceName(),
                        inventory.getInterfaceName()
                );

        FSM fsm;

        if (optionalFSM.isPresent()) {

            fsm = optionalFSM.get();

        } else {

            fsm = new FSM();
        }

        fsm.setDeviceName(inventory.getDeviceName());
        fsm.setInterfaceName(inventory.getInterfaceName());
        fsm.setCurrentState(inventory.getStatus());
        fsm.setLastUpdated(inventory.getTimestamp());

        fsmRepository.save(fsm);

        //System.out.println("FSM Updated");
    }
}