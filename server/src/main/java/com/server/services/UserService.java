package com.server.services;

import com.server.exceptions.ResponseException;
import com.server.interfaces.Service;
import com.server.model.entities.Person;
import com.server.model.entities.Role;
import com.server.model.entities.User;
import com.server.repositories.UserDAO;
import com.server.security.PasswordHasher;
import com.server.security.Roles;
import com.server.validators.PersonValidator;
import com.server.validators.UserValidator;

import java.util.List;
import java.util.Objects;

public class UserService implements Service<User> {
    private final UserDAO userDAO = new UserDAO();

    public User login(User credentials) {
        if (!new UserValidator().isValid(credentials)) {
            throw new ResponseException("Введите логин и пароль");
        }

        User existingUser = userDAO.findByUsername(credentials.getUsername());
        if (existingUser == null || !PasswordHasher.matches(credentials.getPassword(), existingUser.getPassword())) {
            throw new ResponseException("Неверный логин или пароль");
        }

        // Старые записи с паролем в открытом виде перехешируем при первом входе
        if (!PasswordHasher.isHashed(existingUser.getPassword())) {
            existingUser.setPassword(PasswordHasher.hash(credentials.getPassword()));
            userDAO.update(existingUser);
        }

        return existingUser;
    }

    /**
     * Регистрация всегда создаёт обычного пользователя: роль из запроса клиента игнорируется.
     */
    public User register(User user, PersonService personService, RoleService roleService) {
        if (!new UserValidator().isValid(user) || !new PersonValidator().isValid(user.getPerson())) {
            throw new ResponseException("Заполните все обязательные поля");
        }
        if (userDAO.findByUsername(user.getUsername()) != null) {
            throw new ResponseException("Пользователь с таким логином уже существует");
        }

        Role role = roleService.findRoleByName(Roles.USER);
        if (role == null) {
            throw new ResponseException("Роль пользователя не настроена на сервере");
        }

        Person person = user.getPerson();
        person.setId(null);
        personService.saveEntity(person);

        user.setId(null);
        user.setPerson(person);
        user.setRole(role);
        user.setPassword(PasswordHasher.hash(user.getPassword()));
        userDAO.save(user);

        return user;
    }

    /**
     * Обновляет профиль. Обычный пользователь может менять только себя и не может менять роль.
     * Пустой пароль означает «оставить прежний».
     */
    public User updateProfile(User changes, User actor, PersonService personService) {
        if (changes == null || changes.getId() == null) {
            throw new ResponseException("Не указан пользователь для изменения");
        }
        boolean isAdmin = Roles.isAdmin(actor);
        if (!isAdmin && !Objects.equals(changes.getId(), actor.getId())) {
            throw new ResponseException("Недостаточно прав для изменения другого пользователя");
        }

        User existing = userDAO.findById(changes.getId());
        if (existing == null) {
            throw new ResponseException("Пользователь не найден");
        }

        String username = changes.getUsername();
        if (username == null || username.isBlank()) {
            throw new ResponseException("Логин не может быть пустым");
        }
        User sameUsername = userDAO.findByUsername(username);
        if (sameUsername != null && !Objects.equals(sameUsername.getId(), existing.getId())) {
            throw new ResponseException("Пользователь с таким логином уже существует");
        }

        Person person = changes.getPerson();
        if (!new PersonValidator().isValid(person)) {
            throw new ResponseException("Имя и фамилия обязательны");
        }
        Person existingPerson = existing.getPerson();
        existingPerson.setFirstName(person.getFirstName());
        existingPerson.setLastName(person.getLastName());
        existingPerson.setEmail(person.getEmail());
        personService.updateEntity(existingPerson);

        existing.setUsername(username.trim());
        if (changes.getPassword() != null && !changes.getPassword().isBlank()) {
            existing.setPassword(PasswordHasher.hash(changes.getPassword()));
        }
        userDAO.update(existing);

        return existing;
    }

    @Override
    public User findEntity(int id) {
        return userDAO.findById(id);
    }

    @Override
    public void saveEntity(User user) {
        userDAO.save(user);
    }

    @Override
    public void deleteEntity(User userToDelete) {
        User existingUser = userDAO.findByUsername(userToDelete.getUsername());
        if (existingUser == null) {
            throw new ResponseException("Пользователь не найден");
        }
        userDAO.delete(existingUser);
    }

    @Override
    public void updateEntity(User user) {
        userDAO.update(user);
    }

    @Override
    public List<User> findAllEntities() {
        return userDAO.findAll();
    }

    public User findByUsername(String username) {
        return userDAO.findByUsername(username);
    }

    /**
     * Копия пользователя без хеша пароля — только она уходит клиенту.
     */
    public static User withoutPassword(User user) {
        if (user == null) {
            return null;
        }
        User copy = new User();
        copy.setId(user.getId());
        copy.setUsername(user.getUsername());
        copy.setRole(user.getRole());
        copy.setPerson(user.getPerson());
        return copy;
    }
}
