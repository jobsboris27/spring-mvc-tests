package sorokin.school.mvc.service;

import org.springframework.stereotype.Service;

import org.springframework.stereotype.Service;
import sorokin.school.mvc.exception.ResourceNotFoundException;
import sorokin.school.mvc.model.Pet;
import sorokin.school.mvc.model.User;

import java.util.HashMap;
import java.util.Map;

@Service
public class PetService {

    private final Map<Long, Pet> petsStorage = new HashMap<>();
    private Long idCounter = 1L;
    private final UserService userService;

    public PetService(UserService userService) {
        this.userService = userService;
    }

    public Pet createPet(Pet pet) {
        User owner = userService.getUserById(pet.getUserId());

        pet.setId(idCounter++);
        petsStorage.put(pet.getId(), pet);

        owner.getPets().add(pet);
        return pet;
    }

    public void deletePet(Long id) {
        Pet pet = petsStorage.get(id);
        if (pet == null) {
            throw new ResourceNotFoundException("Питомец с id " + id + " не найден");
        }

        User owner = userService.getUserById(pet.getUserId());
        owner.getPets().removeIf(p -> p.getId().equals(id));

        petsStorage.remove(id);
    }

    public void deletePetFromStorageOnly(Long id) {
        petsStorage.remove(id);
    }
}
