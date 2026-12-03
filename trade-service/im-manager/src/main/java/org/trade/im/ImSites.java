package org.trade.im;

import static org.trade.im.ImTypes.*;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Map;

/** Maps the original host preserved by the gateway to a configured brand and guest tenant. */
@Component
class ImSites {
    record Site(String tenant, String brand) {}

    private final Map<String, Site> hosts;
    private final String defaultTenant;

    ImSites(
            ObjectMapper json,
            @Value("${im.sites:}") String configured,
            @Value("${im.guest-tenant:000000}") String defaultTenant) {
        this.defaultTenant = defaultTenant;
        try {
            hosts =
                    configured.isBlank()
                            ? Map.of()
                            : json.readValue(configured, new TypeReference<>() {});
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid IM_SITES configuration", ex);
        }
        for (Site site : hosts.values()) {
            if (site.tenant() == null
                    || !site.tenant().matches("[a-zA-Z0-9_-]{1,32}")
                    || site.brand() == null
                    || !site.brand().matches("[a-zA-Z0-9_-]{1,32}"))
                throw new IllegalArgumentException("Invalid IM site");
        }
    }

    Site resolve(HttpServletRequest request, String authenticatedTenant) {
        if (hosts.isEmpty())
            return new Site(
                    authenticatedTenant == null ? defaultTenant : authenticatedTenant, "default");
        Site site = hosts.get(request.getServerName().toLowerCase(Locale.ROOT));
        require(
                site != null
                        && (authenticatedTenant == null
                                || site.tenant().equals(authenticatedTenant)),
                403,
                "SITE_FORBIDDEN");
        return site;
    }
}
