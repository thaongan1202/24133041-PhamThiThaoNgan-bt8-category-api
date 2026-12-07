package vn.iotstar.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import vn.iotstar.entity.Category;

@Getter
@AllArgsConstructor
public class CategoryDto {
    private Long categoryId;
    private String categoryName;
    private String icon;

    public static CategoryDto from(Category category) {
        return new CategoryDto(category.getCategoryId(), category.getCategoryName(), category.getIcon());
    }
}
