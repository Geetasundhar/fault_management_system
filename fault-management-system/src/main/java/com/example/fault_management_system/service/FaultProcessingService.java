package com.example.fault_management_system.service;

import com.example.fault_management_system.model.Inventory;
import com.example.fault_management_system.parser.RegexLogParser;
import org.springframework.stereotype.Service;

@Service
public class FaultProcessingService {

    private final RegexLogParser regexLogParser;

    private final EventService eventService;

    private final InventoryService inventoryService;

    private final FSMService fsmService;

    private final AlarmService alarmService;

    public FaultProcessingService(
            RegexLogParser regexLogParser,
            EventService eventService,
            InventoryService inventoryService,
            FSMService fsmService,
            AlarmService alarmService
    ) {
        this.regexLogParser = regexLogParser;
        this.eventService = eventService;
        this.inventoryService = inventoryService;
        this.fsmService = fsmService;
        this.alarmService = alarmService;
    }

    public void process(String log) {

        Inventory inventory =
                regexLogParser.parse(log);

        eventService.saveEvent(inventory);

        inventoryService.saveInventory(inventory);

        fsmService.updateFSM(inventory);

        alarmService.processAlarm(inventory);
    }
}