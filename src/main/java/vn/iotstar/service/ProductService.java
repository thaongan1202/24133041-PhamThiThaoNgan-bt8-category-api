package vn.iotstar.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.exception.ConflictException;
import vn.iotstar.exception.NotFoundException;
import vn.iotstar.model.ProductForm;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final IStorageService storageService;

    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            IStorageService storageService) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.storageService = storageService;
    }

    @Transactional(readOnly = true)
    public Page<Product> search(String keyword, Long categoryId, Pageable pageable) {
        String query = keyword == null ? "" : keyword.trim();
        return productRepository.search(query, categoryId, pageable);
    }

    @Transactional(readOnly = true)
    public Product findById(Long id) {
        return productRepository.findWithCategoryByProductId(id)
                .orElseThrow(() -> new NotFoundException("Product " + id + " was not found"));
    }

    @Transactional
    public Product create(ProductForm form) {
        return saveFromForm(null, form);
    }

    @Transactional
    public Product update(Long id, ProductForm form) {
        return saveFromForm(id, form);
    }

    @Transactional
    public void delete(Long id) {
        Product product = findById(id);
        productRepository.delete(product);
        storageService.delete(product.getImages());
    }

    private Product saveFromForm(Long id, ProductForm form) {
        String name = form.getProductName().trim();
        productRepository.findByProductNameIgnoreCase(name).ifPresent(existing -> {
            if (!existing.getProductId().equals(id)) {
                throw new ConflictException("A product with this name already exists");
            }
        });

        Category category = categoryRepository.findById(form.getCategoryId())
                .orElseThrow(() -> new NotFoundException("Selected category was not found"));
        Product product = id == null ? new Product() : findById(id);
        String oldImage = product.getImages();
        product.setProductName(name);
        product.setQuantity(form.getQuantity());
        product.setUnitPrice(form.getUnitPrice());
        product.setDescription(form.getDescription().trim());
        product.setDiscount(form.getDiscount());
        product.setStatus(form.getStatus());
        product.setCategory(category);

        MultipartFile uploaded = form.getImageFile();
        String newImage = null;
        if (uploaded != null && !uploaded.isEmpty()) {
            newImage = storageService.getStorageFilename(uploaded);
            storageService.store(uploaded, newImage);
        }
        if (newImage != null) {
            product.setImages(newImage);
        }

        Product saved = productRepository.save(product);
        if (newImage != null && oldImage != null && !oldImage.equals(newImage)) {
            storageService.delete(oldImage);
        }
        return saved;
    }
}
