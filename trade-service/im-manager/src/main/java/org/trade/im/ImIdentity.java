package org.trade.im;

import static org.trade.im.ImTypes.*;

import jakarta.servlet.http.HttpServletRequest;

import org.springblade.core.secure.BladeUser;
import org.springblade.core.secure.utils.AuthUtil;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
class ImIdentity {
    private final JdbcTemplate db;
    private final ImSites sites;

    ImIdentity(JdbcTemplate db, ImSites sites) {
        this.db = db;
        this.sites = sites;
    }

    Actor login() {
        BladeUser user = AuthUtil.getUser();
        require(
                user != null
                        && user.getUserId() != null
                        && user.getUserId() > 0
                        && user.getTenantId() != null
                        && !user.getTenantId().isBlank()
                        && user.getAccount() != null
                        && !user.getAccount().isBlank(),
                401,
                "LOGIN_REQUIRED");
        Object principal = user.getDetail() == null ? null : user.getDetail().get("imPrincipal");
        boolean agent = "agent".equals(principal);
        if (principal == null
                && (user.getRoleId() == null
                        || user.getRoleId().isBlank()
                        || "-1".equals(user.getRoleId()))) {
            // Legacy agent tokens have no role. An overlapping Blade account needs a fresh signed
            // identity.
            Integer overlap =
                    db.queryForObject(
                            "SELECT COUNT(*) FROM blade_user WHERE tenant_id=? AND id=?",
                            Integer.class,
                            user.getTenantId(),
                            user.getUserId());
            require(overlap != null && overlap == 0, 401, "LOGIN_REQUIRED");
            agent = true;
        }
        var request =
                ((org.springframework.web.context.request.ServletRequestAttributes)
                                org.springframework.web.context.request.RequestContextHolder
                                        .currentRequestAttributes())
                        .getRequest();
        var site = sites.resolve(request, user.getTenantId());
        return new Actor(
                user.getTenantId(),
                (agent ? "a:" : "u:") + user.getUserId(),
                false,
                false,
                site.brand());
    }

    Actor desk() {
        Actor actor = login();
        require(actor.id().startsWith("u:"), 403, "DESK_FORBIDDEN");
        BladeUser user = AuthUtil.getUser();
        int level = deskLevel(actor.tenant(), user.getUserId().toString(), user.getRoleId());
        require(level > 0, 403, "DESK_FORBIDDEN");
        return new Actor(actor.tenant(), actor.id(), true, level == 2, actor.brand());
    }

    // Intersect roles selected at login with the account's current assignments. Deactivation,
    // removing a role or revoking its menu affects the next request with the same token.
    int deskLevel(String tenant, String userId, String selectedRoles) {
        return db.queryForObject(
                """
                SELECT COALESCE(MAX(CASE WHEN r.role_alias='administrator' THEN 2 ELSE 1 END),0)
                FROM blade_user u JOIN blade_role r ON r.tenant_id=u.tenant_id
                  AND FIND_IN_SET(r.id,u.role_id)>0 AND r.is_deleted=0
                WHERE u.tenant_id=? AND u.id=? AND u.status=1 AND u.is_deleted=0
                  AND (? IS NULL OR FIND_IN_SET(r.id,?)>0)
                  AND (r.role_alias='administrator' OR EXISTS (
                    SELECT 1 FROM blade_role_menu rm JOIN blade_menu m ON m.id=rm.menu_id
                    WHERE rm.role_id=r.id AND m.code='msg:im-desk' AND m.is_deleted=0))
                """,
                Integer.class,
                tenant,
                userId,
                selectedRoles,
                selectedRoles);
    }

    @Transactional
    public String issue(HttpServletRequest request) {
        var site = sites.resolve(request, null);
        String guestTenant = site.tenant();
        require(
                guestTenant != null && guestTenant.matches("[a-zA-Z0-9_-]{1,32}"),
                403,
                "GUEST_DISABLED");
        limit("issue:" + digest(request.getRemoteAddr()), 120);
        String token = id() + id();
        db.update(
                "INSERT INTO im_guest(digest,tenant,brand,identity_id,expires_at)"
                        + " VALUES(?,?,?,?,?)",
                digest(token),
                guestTenant,
                site.brand(),
                id(),
                now() + 86400000);
        return token;
    }

    void limit(String key, int maximum) {
        long minute = now() / 60000;
        db.update(
                """
                INSERT INTO im_quota(quota_key,minute_id,hits) VALUES(?,?,1)
                ON DUPLICATE KEY UPDATE hits=hits+1
                """,
                key,
                minute);
        Integer hits =
                db.queryForObject(
                        "SELECT hits FROM im_quota WHERE quota_key=? AND minute_id=?",
                        Integer.class,
                        key,
                        minute);
        require(hits != null && hits <= maximum, 429, "RATE_LIMITED");
    }

    Actor guest(String token) {
        return guest(token, false);
    }

    Actor guest(String token, boolean lock) {
        require(token != null && token.length() == 72, 403, "GUEST_EXPIRED");
        return db
                .query(
                        "SELECT tenant,identity_id,brand FROM im_guest WHERE digest=? AND"
                                + " expires_at>?"
                                + (lock ? " FOR UPDATE" : ""),
                        (rs, row) ->
                                new Actor(
                                        rs.getString(1),
                                        "g:" + rs.getString(2),
                                        false,
                                        false,
                                        rs.getString(3)),
                        digest(token),
                        now())
                .stream()
                .findFirst()
                .orElseThrow(() -> new Problem(403, "GUEST_EXPIRED"));
    }

    static String digest(String token) {
        try {
            return HexFormat.of()
                    .formatHex(
                            MessageDigest.getInstance("SHA-256")
                                    .digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
