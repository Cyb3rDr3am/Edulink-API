package edulink.utility;

import jakarta.ws.rs.core.HttpHeaders;


public class RequestInformation {
    public static boolean isFromMobileDeviceAndNotOnBrowser(HttpHeaders headers) {
        String userAgentHeader = headers.getHeaderString("User-Agent");
        if (userAgentHeader != null && !userAgentHeader.isEmpty()) {
            String userAgent = userAgentHeader.toLowerCase();
            boolean isMobileDevice = userAgent.contains("android") ||
                                     userAgent.contains("webos") ||
                                     userAgent.contains("iphone") ||
                                     userAgent.contains("ipad") ||
                                     userAgent.contains("ipod") ||
                                     userAgent.contains("blackberry") ||
                                     userAgent.contains("iemobile") ||
                                     userAgent.contains("opera mini");
            boolean isNotBrowser = !userAgent.contains("mozilla") &&
                                    !userAgent.contains("chrome") &&
                                    !userAgent.contains("safari") &&
                                    !userAgent.contains("firefox") &&
                                    !userAgent.contains("opera");
            return isMobileDevice && isNotBrowser;
        }
        return false;
    }
}
