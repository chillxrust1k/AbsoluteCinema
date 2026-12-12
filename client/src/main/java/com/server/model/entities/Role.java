
package com.server.model.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class Role {
    private Integer id;

    private String role_name;

    @Override
    public String toString() {
        return role_name;
    }
}
