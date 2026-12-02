package org.springblade.core.log.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springblade.core.secure.BladeUser;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.secure.auth.AuthFun;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Proxy;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LogReadAccessTest {
    @AfterEach
    void clearRequest() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void onlyAdministratorsCanReadEveryLogEndpoint() {
        for (String roles : List.of("administrator", "admin", "administrator,dataSource")) {
            bindRole(roles);
            assertEndpoints(true);
        }
    }

    @Test
    void clientsAndOtherStaffDoNotReceiveLogAccess() {
        for (String roles : List.of("senior", "senior,dataSource", "client", "ordinary", "devops", "finance", "senior", "senior,dataSource", "senior-other", "")) {
            bindRole(roles);
            assertEndpoints(false);
        }
        RequestContextHolder.resetRequestAttributes();
        assertEndpoints(false);
    }

    private void bindRole(String roles) {
        BladeUser user = new BladeUser();
        user.setRoleName(roles);
        // Use the same request attribute that AuthUtil uses after authenticating a token.
        HttpServletRequest request = (HttpServletRequest) Proxy.newProxyInstance(
            getClass().getClassLoader(), new Class<?>[]{HttpServletRequest.class},
            (proxy, method, args) -> {
                if (method.getName().equals("getAttribute") && args[0].equals("_BLADE_USER_REQUEST_ATTR_")) return user;
                return null;
            });
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    private void assertEndpoints(boolean allowed) {
        SpelExpressionParser parser = new SpelExpressionParser();
        for (Class<?> controller : List.of(LogApiController.class, LogUsualController.class, LogErrorController.class)) {
            PreAuth classRule = controller.getAnnotation(PreAuth.class);
            for (var method : controller.getDeclaredMethods()) {
                if (!method.isAnnotationPresent(GetMapping.class)) continue;
                PreAuth methodRule = method.getAnnotation(PreAuth.class);
                String expression = (methodRule == null ? classRule : methodRule).value();
                assertEquals(allowed, parser.parseExpression(expression).getValue(new AuthFun(), Boolean.class),
                    controller.getSimpleName() + "." + method.getName());
            }
        }
    }
}
