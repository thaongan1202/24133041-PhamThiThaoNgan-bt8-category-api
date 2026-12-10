package vn.iotstar.controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import vn.iotstar.model.PageResponse;
import vn.iotstar.model.ProductDto;
import vn.iotstar.model.ProductForm;
import vn.iotstar.service.ProductService;

@RestController
@RequestMapping("/api/product")
public class ProductApiController {
    private final ProductService productService;

    public ProductApiController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public PageResponse<ProductDto> search(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size) {
        return PageResponse.from(
                productService.search(keyword, categoryId, pageRequest(page, size)),
                ProductDto::from);
    }

    @GetMapping("/{id}")
    public ProductDto getById(@PathVariable Long id) {
        return ProductDto.from(productService.findById(id));
    }

    @PostMapping(path = {"", "/addProduct"}, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProductDto create(@Valid @ModelAttribute ProductForm form) {
        return ProductDto.from(productService.create(form));
    }

    @PutMapping(path = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProductDto update(@PathVariable Long id, @Valid @ModelAttribute ProductForm form) {
        return ProductDto.from(productService.update(id, form));
    }

    @PutMapping(path = "/updateProduct", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProductDto updateLegacy(
            @RequestParam Long productId,
            @Valid @ModelAttribute ProductForm form) {
        return ProductDto.from(productService.update(productId, form));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        productService.delete(id);
    }

    @DeleteMapping("/deleteProduct")
    public void deleteLegacy(@RequestParam Long productId) {
        productService.delete(productId);
    }

    private PageRequest pageRequest(int page, int size) {
        return PageRequest.of(page, Math.max(1, Math.min(size, 100)), Sort.by("productName").ascending());
    }
}
