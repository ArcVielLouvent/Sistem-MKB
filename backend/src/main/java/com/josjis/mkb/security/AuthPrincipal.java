package com.josjis.mkb.security;

import com.josjis.mkb.domain.enums.RoleStaff;

/** Identitas staff yang sedang login, diambil dari token. */
public record AuthPrincipal(Long idStaff, RoleStaff role) {
}
