package com.pradip.monitor.grafanaformonitoring;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GrafanaController {

    @GetMapping("/monitor")
    public String monitor()
    {
        return "Monitoring";
    }
}
