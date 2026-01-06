package com.practice.security.service;

import com.practice.security.model.UserAccount;

public interface PermissionService {
  boolean isAuthorized(UserAccount user, String path, String method, String serviceId);
}
