package com.suvrat.auth.view;

import org.springframework.beans.factory.annotation.Value;

public interface RoleViewOpen {

    @Value("#{target.id + ' ' + target.roleCode}")
    String getRole();

}
