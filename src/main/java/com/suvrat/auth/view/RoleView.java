package com.suvrat.auth.view;

import org.springframework.beans.factory.annotation.Value;

public record RoleView(
        @Value("#{target.td + ' ' + target.roleCode}")
        String roleCode
) { }
