package sorokin.school.mvc.service;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import sorokin.school.mvc.exception.ResourceNotFoundException;
import sorokin.school.mvc.model.User;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserService {

    private final Map<Long, User> usersStorage = new HashMap<>();
    private Long idCounter = 1L;
    private final PetService petService;

    public UserService(@Lazy PetService petService) {
        this.petService = petService;
    }

    public User createUser(User user) {
        user.setId(idCounter++);
        usersStorage.put(user.getId(), user);
        return user;
    }

    public User updateUser(Long id, User updatedData) {
        User user = getUserById(id);
        user.setName(updatedData.getName());
        user.setEmail(updatedData.getEmail());
        user.setAge(updatedData.getAge());
        return user;
    }

    public User getUserById(Long id) {
        User user = usersStorage.get(id);
        if (user == null) {
            throw new ResourceNotFoundException("Пользователь с id " + id + " не найден");
        }
        return user;
    }

    public void deleteUser(Long id) {
        User user = getUserById(id);

        var petsCopy = java.util.List.copyOf(user.getPets());
        petsCopy.forEach(pet -> petService.deletePetFromStorageOnly(pet.getId()));

        usersStorage.remove(id);
    }

    public boolean existsById(Long id) {
        return usersStorage.containsKey(id);
    }
}
