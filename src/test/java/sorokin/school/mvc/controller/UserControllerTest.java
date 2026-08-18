package sorokin.school.mvc.controller;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import sorokin.school.mvc.controller.dto.UserDto;

import sorokin.school.mvc.model.User;
import sorokin.school.mvc.service.UserService;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@AutoConfigureMockMvc
@SpringBootTest
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void shouldSuccessCreateUser() throws Exception {
        UserDto userDto = new UserDto();
        userDto.setName("Иван");
        userDto.setAge(18);
        userDto.setEmail("test@test.test");

        String dtoJson = objectMapper.writeValueAsString(userDto);

        String createdUserJson = mockMvc.perform(
                        post("/users")
                                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                                .content(dtoJson))
                .andExpect(status().is(201))
                .andReturn().getResponse().getContentAsString();

        User userResponse = objectMapper.readValue(createdUserJson, User.class);
        Assertions.assertNotNull(userResponse.getId());
        Assertions.assertEquals(userDto.getName(), userResponse.getName());
    }

    @Test
    void shouldSuccessUpdateUser() throws Exception {
        User userToCreate = new User();
        userToCreate.setName("Старое Имя");
        userToCreate.setAge(20);
        userToCreate.setEmail("old@test.test");

        User createdUser = userService.createUser(userToCreate);
        Long userId = createdUser.getId();

        UserDto updateDto = new UserDto();
        updateDto.setName("Новое Имя");
        updateDto.setAge(25);
        updateDto.setEmail("new@test.test");

        String dtoJson = objectMapper.writeValueAsString(updateDto);

        String responseJson = mockMvc.perform(put("/users/" + userId)
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(dtoJson))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        User userResponse = objectMapper.readValue(responseJson, User.class);
        Assertions.assertEquals(userId, userResponse.getId());
        Assertions.assertEquals("Новое Имя", userResponse.getName());
        Assertions.assertEquals(25, userResponse.getAge());

        User userInStorage = userService.getUserById(userId);
        Assertions.assertEquals("Новое Имя", userInStorage.getName());
    }

    @Test
    void shouldNotFoundUser() throws Exception {
        mockMvc.perform(get("/users/{id}", Integer.MAX_VALUE))
                .andExpect(status().is(404));
    }

    @Test
    void shouldSuccessDeleteUser() throws Exception {
        User user = new User();
        user.setName("Тест");
        user.setAge(20);
        user.setEmail("test@test.test");

        User savedUser = userService.createUser(user);
        Long id = savedUser.getId();

        mockMvc.perform(delete("/users/" + id))
                .andExpect(status().isNoContent());
    }
}
