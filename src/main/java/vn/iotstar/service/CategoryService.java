package vn.iotstar.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import vn.iotstar.entity.Category;
import vn.iotstar.exception.ConflictException;
import vn.iotstar.exception.NotFoundException;
import vn.iotstar.model.CategoryForm;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final IStorageService storageService;

    public CategoryService(
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            IStorageService storageService) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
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
        String filename = saveUploadedFile(form.getIcon());
        category.setIcon(filename);
        try {
            return categoryRepository.save(category);
        } catch (RuntimeException e) {
            storageService.delete(filename);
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
        String newIcon = saveUploadedFile(form.getIcon());
        if (newIcon != null) {
            category.setIcon(newIcon);
        }
        Category saved = categoryRepository.save(category);
        if (newIcon != null && oldIcon != null) {
            storageService.delete(oldIcon);
        }
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        Category category = findById(id);
        if (productRepository.existsByCategory_CategoryId(id)) {
            throw new ConflictException("Delete or move this category's products before deleting it");
        }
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

    private String saveUploadedFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        String filename = storageService.getStorageFilename(file);
        storageService.store(file, filename);
        return filename;
    }
}
