package sorokin.school.mvc.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class PetDto {
    private Long id;

    @NotBlank(message = "Имя питомца не может быть пустым")
    private String name;

    @NotNull(message = "Питомец должен быть привязан к пользователю (userId не может быть null)")
    private Long userId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
