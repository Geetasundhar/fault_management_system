package com.example.fault_management_system.parser;

import com.example.fault_management_system.model.Inventory;
import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class RegexLogParser {

    // Interface Logs
    private static final Pattern INTERFACE_PATTERN =
            Pattern.compile(
                    "<\\d+>(\\w+\\s+\\d+\\s+\\d+:\\d+:\\d+)\\s+" +
                    "([A-Z0-9\\-]+)-(\\d+\\.\\d+\\.\\d+\\.\\d+).*?" +
                    "ifIndex\\s+(\\d+),\\s+" +
                    "ifAdminStatus\\s+(\\w+)\\(\\d+\\),\\s+" +
                    "ifOperStatus\\s+(\\w+)\\(\\d+\\),\\s+" +
                    "ifName\\s+([a-zA-Z0-9\\-/]+)"
            );

    // Device Logs
    private static final Pattern DEVICE_PATTERN =
            Pattern.compile(
                    "<\\d+>(\\w+\\s+\\d+\\s+\\d+:\\d+:\\d+)\\s+" +
                    "([A-Z0-9\\-]+)-(\\d+\\.\\d+\\.\\d+\\.\\d+).*?" +
                    "SNMP_TRAP_(CORE|COUNTRY|STATE|DISTRICT|CITY|AREA|DEVICE)_(DOWN|UP)"
            );

    public Inventory parse(String log) {

        // ===============================
        // INTERFACE LOG PARSING
        // ===============================

        Matcher interfaceMatcher =
                INTERFACE_PATTERN.matcher(log);

        if (interfaceMatcher.find()) {

            Inventory inventory =
                    new Inventory();

            inventory.setType(
                    "INTERFACE"
            );

            inventory.setRawLog(
                    log
            );

            inventory.setTimestamp(
                    interfaceMatcher.group(1)
            );

            inventory.setDeviceName(
                    interfaceMatcher.group(2)
            );

            inventory.setIpAddress(
                    interfaceMatcher.group(3)
            );

            inventory.setIfIndex(
                    Integer.parseInt(
                            interfaceMatcher.group(4)
                    )
            );

            inventory.setAdminStatus(
                    interfaceMatcher.group(5)
            );

            String operStatus =
                    interfaceMatcher.group(6);

            inventory.setOperStatus(
                    operStatus
            );

            inventory.setStatus(
                    operStatus.toUpperCase()
            );

            inventory.setInterfaceName(
                    interfaceMatcher.group(7)
            );

            return inventory;
        }

        // ===============================
        // DEVICE LOG PARSING
        // ===============================

        Matcher deviceMatcher =
                DEVICE_PATTERN.matcher(log);

        if (deviceMatcher.find()) {

            Inventory inventory =
                    new Inventory();

            inventory.setType(
                    "DEVICE"
            );

            inventory.setRawLog(
                    log
            );

            inventory.setTimestamp(
                    deviceMatcher.group(1)
            );

            inventory.setDeviceName(
                    deviceMatcher.group(2)
            );

            inventory.setIpAddress(
                    deviceMatcher.group(3)
            );

            inventory.setHierarchyLevel(
                    deviceMatcher.group(4)
            );

            inventory.setStatus(
                    deviceMatcher.group(5)
            );

            return inventory;
        }

        System.out.println(
                "Log Parsing Failed : " + log
        );

        return null;
    }
}