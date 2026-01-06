package com.practice.security.service.impl;

import com.practice.security.model.Permission;
import com.practice.security.model.UserAccount;
import com.practice.security.service.PermissionService;
import org.springframework.stereotype.Service;
import org.springframework.util.AntPathMatcher;

import java.util.List;
import java.util.Objects;

@Service
public class PermissionServiceImpl implements PermissionService {

    private final AntPathMatcher matcher = new AntPathMatcher();

    @Override
    public boolean isAuthorized(UserAccount user, String path, String method, String serviceId) {
        if (user.getPermissions() == null || user.getPermissions().isEmpty()) return false;

        for (Permission p : user.getPermissions()) {
            if (!Objects.equals(p.getServiceId(), serviceId)) continue;

            boolean methodOk = p.getMethods() == null || p.getMethods().isEmpty() || p.getMethods().contains(method);
            boolean pathOk = matchesAny(path, p.getPaths());

            if (methodOk && pathOk) return true;
        }
        return false;
    }

    private boolean matchesAny(String path, List<String> patterns) {
        if (patterns == null || patterns.isEmpty()) return false;
        for (String pat : patterns) {
            if (matcher.match(pat, path)) return true;
        }
        return false;
    }
}
