package org.example.demo111.Config.OSS;

import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.stream.Collectors;

public final class OssUrlUtils {
    private OssUrlUtils() {
    }

    /**
     * 根据 endpoint、bucket 和 objectKey 拼出对象的完整 URL。
     * 例如：https://testdemo123123414.oss-cn-beijing.aliyuncs.com/certificate/12/uuid.pdf
     */
    public static String buildUrl(String endpoint, String bucketName, String objectKey) {
        String endpointWithScheme = endpoint.contains("://") ? endpoint : "https://" + endpoint;
        URI uri = URI.create(endpointWithScheme);
        String path = Arrays.stream(objectKey.replaceFirst("^/+", "").split("/", -1))
                .map(OssUrlUtils::encode)
                .collect(Collectors.joining("/"));
        String port = uri.getPort() == -1 ? "" : ":" + uri.getPort();
        return uri.getScheme() + "://" + bucketName + "." + uri.getHost() + port + "/" + path;
    }

    /**
     * 从完整 URL 中还原 objectKey；如果传入的本来就是 objectKey，则原样返回。
     */
    public static String extractObjectKey(String urlOrKey) {
        if (!urlOrKey.startsWith("http://") && !urlOrKey.startsWith("https://")) {
            return urlOrKey;
        }
        String rawPath = URI.create(urlOrKey).getRawPath();
        String path = rawPath.startsWith("/") ? rawPath.substring(1) : rawPath;
        return Arrays.stream(path.split("/", -1))
                .map(OssUrlUtils::decode)
                .collect(Collectors.joining("/"));
    }

    private static String encode(String segment) {
        return URLEncoder.encode(segment, StandardCharsets.UTF_8).replace("+", "%20");
    }

    private static String decode(String segment) {
        return URLDecoder.decode(segment, StandardCharsets.UTF_8);
    }
}
