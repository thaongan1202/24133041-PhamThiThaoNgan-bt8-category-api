package vn.iotstar.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import vn.iotstar.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByProductNameIgnoreCase(String productName);

    boolean existsByCategory_CategoryId(Long categoryId);

    @EntityGraph(attributePaths = "category")
    Optional<Product> findWithCategoryByProductId(Long productId);

    @Query(value = """
            select p from Product p join fetch p.category
            where (:categoryId is null or p.category.categoryId = :categoryId)
              and (:keyword = '' or
                   lower(p.productName) like lower(concat(concat('%', :keyword), '%')) or
                   lower(p.description) like lower(concat(concat('%', :keyword), '%')))
            """,
            countQuery = """
                    select count(p) from Product p
                    where (:categoryId is null or p.category.categoryId = :categoryId)
                      and (:keyword = '' or
                           lower(p.productName) like lower(concat(concat('%', :keyword), '%')) or
                           lower(p.description) like lower(concat(concat('%', :keyword), '%')))
                    """)
    Page<Product> search(
            @Param("keyword") String keyword,
            @Param("categoryId") Long categoryId,
            Pageable pageable);
}
