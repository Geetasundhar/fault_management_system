package com.example.fault_management_system.parser;

import com.example.fault_management_system.model.Inventory;
import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class RegexLogParser {
	private static final Pattern LOG_PATTERN =
	        Pattern.compile(
	                "<\\d+>(\\w+\\s+\\d+\\s+\\d+:\\d+:\\d+)\\s+([A-Z0-9\\-]+)-(\\d+\\.\\d+\\.\\d+\\.\\d+).*?ifIndex\\s+(\\d+),\\s+ifAdminStatus\\s+(\\w+)\\(\\d+\\),\\s+ifOperStatus\\s+(\\w+)\\(\\d+\\),\\s+ifName\\s+([a-zA-Z0-9\\-/]+)"
	        );

    public Inventory parse(String log) {

        Matcher matcher =
                LOG_PATTERN.matcher(log);

        if (!matcher.find()) {

            System.out.println(
                    "Log Parsing Failed : " + log
            );

            return null;
        }

        Inventory inventory =
                new Inventory();

        inventory.setRawLog(log);

     
        inventory.setTimestamp(
                matcher.group(1)
        );

     
        inventory.setDeviceName(
                matcher.group(2)
        );

        inventory.setIpAddress(
                matcher.group(3)
        );

       
        inventory.setIfIndex(
                Integer.parseInt(
                        matcher.group(4)
                )
        );

        
        inventory.setAdminStatus(
                matcher.group(5)
        );

       
        String operStatus =
                matcher.group(6);

        inventory.setOperStatus(
                operStatus
        );

        
        inventory.setStatus(
                operStatus.toUpperCase()
        );

        inventory.setInterfaceName(
                matcher.group(7)
        );

        return inventory;
    }
}