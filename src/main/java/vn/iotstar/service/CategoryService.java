package vn.iotstar.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.iotstar.entity.Category;
import vn.iotstar.exception.ConflictException;
import vn.iotstar.exception.NotFoundException;
import vn.iotstar.model.CategoryForm;
import vn.iotstar.repository.CategoryRepository;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final IStorageService storageService;

    public CategoryService(CategoryRepository categoryRepository, IStorageService storageService) {
        this.categoryRepository = categoryRepository;
        this.storageService = storageService;
    }

    @Transactional(readOnly = true)
    public Page<Category> search(String keyword, Pageable pageable) {
        String query = keyword == null ? "" : keyword.trim();
        return query.isEmpty()
                ? categoryRepository.findAll(pageable)
                : categoryRepository.findByCategoryNameContainingIgnoreCase(query, pageable);
    }

    @Transactional(readOnly = true)
    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category " + id + " was not found"));
    }

    @Transactional
    public Category create(CategoryForm form) {
        String name = form.getCategoryName().trim();
        ensureNameAvailable(name, null);
        Category category = new Category();
        category.setCategoryName(name);
        String icon = saveFile(form);
        category.setIcon(icon);
        try {
            return categoryRepository.save(category);
        } catch (RuntimeException e) {
            storageService.delete(icon);
            throw e;
        }
    }

    @Transactional
    public Category update(Long id, CategoryForm form) {
        Category category = findById(id);
        String name = form.getCategoryName().trim();
        ensureNameAvailable(name, id);
        category.setCategoryName(name);
        String oldIcon = category.getIcon();
        String newIcon = saveFile(form);
        if (newIcon != null) category.setIcon(newIcon);
        Category saved = categoryRepository.save(category);
        if (newIcon != null && oldIcon != null) storageService.delete(oldIcon);
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        Category category = findById(id);
        categoryRepository.delete(category);
        storageService.delete(category.getIcon());
    }

    private void ensureNameAvailable(String name, Long currentId) {
        categoryRepository.findByCategoryNameIgnoreCase(name).ifPresent(existing -> {
            if (!existing.getCategoryId().equals(currentId)) {
                throw new ConflictException("A category with this name already exists");
            }
        });
    }

    private String saveFile(CategoryForm form) {
        if (form.getIcon() == null || form.getIcon().isEmpty()) return null;
        String filename = storageService.getStorageFilename(form.getIcon());
        storageService.store(form.getIcon(), filename);
        return filename;
    }
}
