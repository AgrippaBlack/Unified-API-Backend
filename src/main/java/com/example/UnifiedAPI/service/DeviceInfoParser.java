package com.example.UnifiedAPI.service;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import nl.basjes.parse.useragent.UserAgent;
import nl.basjes.parse.useragent.UserAgentAnalyzer;
import org.springframework.stereotype.Component;

@Component
public class DeviceInfoParser {

    private final UserAgentAnalyzer analyzer ;

    public DeviceInfoParser()
    {
       this.analyzer = UserAgentAnalyzer.newBuilder()
               .hideMatcherLoadStats()
               .withCache(1000)
               .withField(UserAgent.AGENT_NAME)
               .withField(UserAgent.OPERATING_SYSTEM_NAME)
               .withField(UserAgent.DEVICE_CLASS)
               .build();
    }

    @PostConstruct
    void warmup()
    {
        parseUserAgent("\"Mozilla/5.0 (warmup) AppleWebKit/537.36\"", null);
    }


    public DeviceInfo parse(HttpServletRequest request)
    {
        String userAgent = request.getHeader("User-Agent");
        String ipAddress = extractIpAddress(request);
        return parseUserAgent(userAgent,ipAddress);
    }

    DeviceInfo parseUserAgent(String userAgent , String ipAddress)
    {
        DeviceInfo info = new DeviceInfo();
        info.userAgent = userAgent;
        info.ipAddress = ipAddress;

        if(userAgent != null && !userAgent.isBlank())
        {
            UserAgent parsed = analyzer.parse(userAgent);
            info.browserName = parsed.getValue(UserAgent.AGENT_NAME);
            info.osName = parsed.getValue(UserAgent.OPERATING_SYSTEM_NAME);
            info.deviceType = parsed.getValue(UserAgent.DEVICE_CLASS);
        }

        return info ;
    }

    private String extractIpAddress(HttpServletRequest request)
    {
        String forwarded = request.getHeader("X-Forwarded-For");
        if(forwarded != null && !forwarded.isBlank())
        {
            return forwarded.split(",")[0].trim();
        }

        return request.getRemoteAddr();
    }

    public static class DeviceInfo
    {
        public String userAgent;
        public String ipAddress;
        public String browserName ;
        public String osName ;
        public String deviceType;
    }


}
