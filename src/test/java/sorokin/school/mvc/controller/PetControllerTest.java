package sorokin.school.mvc.controller;


import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import sorokin.school.mvc.controller.dto.PetDto;
import sorokin.school.mvc.model.Pet;
import sorokin.school.mvc.model.User;
import sorokin.school.mvc.service.PetService;
import sorokin.school.mvc.service.UserService;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private PetService petService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldSuccessCreatePet() throws Exception {
        User owner = new User();
        owner.setName("Хозяин");
        owner.setAge(30);
        owner.setEmail("owner@test.test");
        User savedOwner = userService.createUser(owner);

        PetDto petDto = new PetDto();
        petDto.setName("Шарик");
        petDto.setUserId(savedOwner.getId());

        String dtoJson = objectMapper.writeValueAsString(petDto);

        String responseJson = mockMvc.perform(post("/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dtoJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Pet petResponse = objectMapper.readValue(responseJson, Pet.class);

        Assertions.assertNotNull(petResponse.getId());
        Assertions.assertEquals("Шарик", petResponse.getName());
        Assertions.assertEquals(savedOwner.getId(), petResponse.getUserId());

        User updatedOwner = userService.getUserById(savedOwner.getId());
        Assertions.assertFalse(updatedOwner.getPets().isEmpty());
        Assertions.assertEquals("Шарик", updatedOwner.getPets().get(0).getName());
    }

    @Test
    void shouldReturnBadRequestWhenPetNameIsEmpty() throws Exception {
        PetDto invalidPetDto = new PetDto();
        invalidPetDto.setName("");
        invalidPetDto.setUserId(1L);

        String dtoJson = objectMapper.writeValueAsString(invalidPetDto);

        mockMvc.perform(post("/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dtoJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldNotFoundWhenOwnerNotFound() throws Exception {
        PetDto petDto = new PetDto();
        petDto.setName("Мурка");
        petDto.setUserId(999L);

        String dtoJson = objectMapper.writeValueAsString(petDto);

        mockMvc.perform(post("/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dtoJson))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldSuccessDeletePet() throws Exception {
        User owner = new User();
        owner.setName("Алексей");
        owner.setAge(25);
        owner.setEmail("alex@test.test");
        User savedOwner = userService.createUser(owner);

        Pet pet = new Pet();
        pet.setName("Бобик");
        pet.setUserId(savedOwner.getId());
        Pet savedPet = petService.createPet(pet);

        mockMvc.perform(delete("/pets/" + savedPet.getId()))
                .andExpect(status().isNoContent());

        User updatedOwner = userService.getUserById(savedOwner.getId());
        Assertions.assertTrue(updatedOwner.getPets().isEmpty());
    }

    @Test
    void shouldNotFoundWhenDeleteNonExistentPet() throws Exception {
        mockMvc.perform(delete("/pets/999"))
                .andExpect(status().isNotFound());
    }
}
