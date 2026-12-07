package vn.iotstar.model;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CategoryForm {
    @NotBlank(message = "Category name is required")
    @Size(max = 200, message = "Category name must be at most 200 characters")
    private String categoryName;

    private MultipartFile icon;
}
