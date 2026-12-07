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
import vn.iotstar.model.CategoryDto;
import vn.iotstar.model.CategoryForm;
import vn.iotstar.model.PageResponse;
import vn.iotstar.service.CategoryService;

@RestController
@RequestMapping("/api/category")
public class CategoryApiController {
    private final CategoryService categoryService;

    public CategoryApiController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public PageResponse<CategoryDto> search(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size) {
        return PageResponse.from(
                categoryService.search(
                        keyword,
                        PageRequest.of(page, Math.max(1, Math.min(size, 100)),
                                Sort.by("categoryName").ascending())),
                CategoryDto::from);
    }

    @GetMapping("/{id}")
    public CategoryDto getById(@PathVariable Long id) {
        return CategoryDto.from(categoryService.findById(id));
    }

    @PostMapping(path = {"", "/addCategory"}, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CategoryDto create(@Valid @ModelAttribute CategoryForm form) {
        return CategoryDto.from(categoryService.create(form));
    }

    @PutMapping(path = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CategoryDto update(@PathVariable Long id, @Valid @ModelAttribute CategoryForm form) {
        return CategoryDto.from(categoryService.update(id, form));
    }

    @PutMapping(path = "/updateCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CategoryDto updateLegacy(
            @RequestParam Long categoryId,
            @Valid @ModelAttribute CategoryForm form) {
        return CategoryDto.from(categoryService.update(categoryId, form));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        categoryService.delete(id);
    }

    @DeleteMapping("/deleteCategory")
    public void deleteLegacy(@RequestParam Long categoryId) {
        categoryService.delete(categoryId);
    }

    @PostMapping("/getCategory")
    public CategoryDto getLegacy(@RequestParam Long id) {
        return CategoryDto.from(categoryService.findById(id));
    }
}
