
package com.server.validators;

import com.server.interfaces.Validatable;
import com.server.model.entities.Role;

public class RoleValidator implements Validatable<Role> {

    @Override
    public boolean isValid(Role role) {
        return role != null &&
                role.getRole_name() != null &&
                !role.getRole_name().isEmpty();
    }
}
