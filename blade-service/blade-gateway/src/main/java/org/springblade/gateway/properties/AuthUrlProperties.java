package org.springblade.gateway.properties;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.LinkedHashSet;


@Data
@ConfigurationProperties("sign.url")
public class AuthUrlProperties {


    /**
     * 需要签名的URL
     */
    private LinkedHashSet<String> signUrls;


}
