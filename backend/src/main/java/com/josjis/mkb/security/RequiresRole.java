package com.josjis.mkb.security;

import com.josjis.mkb.domain.enums.RoleStaff;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Membatasi endpoint ke peran tertentu. Tanpa anotasi ini, endpoint cukup butuh login. */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface RequiresRole {
    RoleStaff[] value();
}
