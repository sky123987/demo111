package org.example.demo111.Config.GetIp;
import com.google.common.net.InetAddresses;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.util.Set;
import java.util.regex.Pattern;
//ip提取和脱敏处理
@Component
@Slf4j
public class GetIpUtils {
    private static final Pattern IP_CHARS = Pattern.compile("^[0-9a-fA-F:.]+$");
    private static final int MAX_IP_LEN = 64;
    private static final Set<String> TRUSTED_PROXIES = Set.of(
            "192.168.114.130",
            "127.0.0.1",
            "0:0:0:0:0:0:0:1",
            "::1"
    );//设置可信代理列表
    private static final Pattern IPV4_PATTERN = Pattern.compile(
            "^((25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)\\.){3}(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)$"
    );//设置ipv4地址正则表达式

    //获取客户端ip地址，优先级：X-Forwarded-For > X-Real-IP > RemoteAddr
    //获取客户端ip地址
    public static String getClientIp(HttpServletRequest request) {
        String ip = normalizeIp(request.getRemoteAddr());
        if (!valid(ip) || !TRUSTED_PROXIES.contains(ip)) {
            return mask(valid(ip) ? ip : "unknown");
        }

        ip = extraFirstIp(request.getHeader("X-Forwarded-For"));
        //XFF标准http头，记录代理路径，第一个是客户端真实ip，后面的若干是经过的代理服务器的ip
        if(valid(ip)){
            return mask(ip);
        }
        ip=extraFirstIp(request.getHeader("X-Real-IP"));
        //记录直连ip
        if(valid(ip)){
            return mask(ip);
        }
        return mask(valid(ip) ? ip : "unknown");
        //直连ip，没有代理时记录它
    }
    public static String extraFirstIp(String xff){
        if(!checkIp(xff)){
            return null;
        }
        int flag=xff.indexOf(",");
        String first=flag>0?xff.substring(0,flag).trim():xff.trim();
        return normalizeIp(first);
    }
    //检测ip地址是否符合规范
    public static Boolean checkIp(String xff){
        if(xff == null || xff.isEmpty() || xff.length() > MAX_IP_LEN){
            return false;
        }
        return IP_CHARS.matcher(xff).matches();
    }

    //检测ip地址是否有效
    public static boolean valid(String ip) {
        if (ip == null) {
            return false;
        }
        String s = ip.trim();
        if (s.isEmpty() || s.length() > 45 || "unknown".equalsIgnoreCase(s)) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 0x20 || c == 0x7f) {
                return false;
            }
        }
        return isValidIpFormat(s);
    }
    //标准化ip地址
    public static String normalizeIp(String ip){
        if(ip==null){
            return null;
        }
        //处理ipv6地址，格式是[ip]
        if (ip.startsWith("[") && ip.endsWith("]")) {
            ip = ip.substring(1, ip.length() - 1);
        }
        //处理ipv4映射的ipv6地址，格式是::ffff:ipv4
        if (ip.regionMatches(true, 0, "::ffff:", 0, 7)) {
            String v4 = ip.substring(7);
            if (IPV4_PATTERN.matcher(v4).matches()) {
                return v4;
            }
        }
        return ip;
    }
    //判断ip地址格式是否正确
    public static boolean isValidIpFormat(String ip){
        if(ip==null){
            return false;
        }
        if(IPV4_PATTERN.matcher(ip).matches()){
            return true;
        }
        if(ip.contains(":")&&ip.matches("^[0-9a-fA-F:.]+$")){
            try {
                InetAddress address = InetAddress.getByName(ip);
                return address instanceof Inet6Address || address instanceof Inet4Address;
            } catch (Exception e) {
                return false;
            }
        }
        return false;
    }
    //ip脱敏
    public static String mask(String ip) {
        String maskIp = normalizeIp(ip);//剥去ipv6的前缀
        if(maskIp==null) return "unknown";
        if (maskIp.contains(".")) {
            String[] p = maskIp.split("\\.");
            return p[0] + "." + p[1] + "." + p[2] + ".x";
        }
        try {
            InetAddress a = InetAddresses.forString(maskIp);
            byte[] b = a.getAddress();
            // 取前 6 字节（/48）做前缀，后 10 字节隐去
            return String.format("%02x%02x:%02x%02x:%02x%02x::x",
                    b[0], b[1], b[2], b[3], b[4], b[5]);
        } catch (Exception e) {
            return "unknown";
        }
    }
}
