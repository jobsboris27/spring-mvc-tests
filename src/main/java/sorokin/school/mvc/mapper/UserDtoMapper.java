package sorokin.school.mvc.mapper;

import org.springframework.stereotype.Component;
import sorokin.school.mvc.controller.dto.UserDto;
import sorokin.school.mvc.model.User;

import java.util.ArrayList;

@Component
public class UserDtoMapper {
    public User map(UserDto dto) {
        if (dto == null) {
            return null;
        }

        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setAge(dto.getAge());
        user.setPets(new ArrayList<>());

        return user;
    }
}