
package com.server.model.entities;

import lombok.Data;

@Data
public class Person {
    private Integer id;

    private String last_name;

    private String first_name;

    private String email;
}
