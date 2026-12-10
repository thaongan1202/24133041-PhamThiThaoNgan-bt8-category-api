package vn.iotstar.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import vn.iotstar.entity.Product;

@Getter
@AllArgsConstructor
public class ProductDto {
    private Long productId;
    private String productName;
    private Integer quantity;
    private Double unitPrice;
    private String images;
    private String description;
    private Double discount;
    private String createDate;
    private Integer status;
    private Long categoryId;
    private String categoryName;

    public static ProductDto from(Product product) {
        return new ProductDto(
                product.getProductId(),
                product.getProductName(),
                product.getQuantity(),
                product.getUnitPrice(),
                product.getImages(),
                product.getDescription(),
                product.getDiscount(),
                product.getCreateDate() == null ? null : product.getCreateDate().toString(),
                product.getStatus() == null ? null : product.getStatus().intValue(),
                product.getCategory().getCategoryId(),
                product.getCategory().getCategoryName());
    }
}
