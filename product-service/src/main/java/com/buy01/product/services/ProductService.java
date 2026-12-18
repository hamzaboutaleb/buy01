package com.buy01.product.services;

import java.time.Instant;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.buy01.product.dto.ProductRequest;
import com.buy01.product.dto.ProductResponse;
import com.buy01.product.model.Product;
import com.buy01.product.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {

    private static final String CURRENCY = "MAD";

    private final ProductRepository products;
    private final MongoTemplate mongo;
    private final ProductImages images;

    public Slice<ProductResponse> findPage(int page, int size) {
        return products.findAllByOrderByCreatedAtDescIdDesc(pageRequest(page, size))
                .map(ProductResponse::from);
    }

    public Slice<ProductResponse> findSellerPage(String sellerId, int page, int size) {
        return products.findBySellerIdOrderByCreatedAtDescIdDesc(sellerId, pageRequest(page, size))
                .map(ProductResponse::from);
    }

    private PageRequest pageRequest(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Page must be non-negative and size must be 1 to 100.");
        }
        return PageRequest.of(page, size);
    }

    public ProductResponse findById(String id) {
        return products.findById(id).map(ProductResponse::from).orElseThrow(this::notFound);
    }

    public ProductResponse create(String sellerId, ProductRequest request) {
        Instant now = Instant.now();
        var product =
                new Product(
                        null,
                        sellerId,
                        request.name().strip(),
                        request.description().strip(),
                        request.price(),
                        CURRENCY,
                        request.quantity(),
                        images.validate(sellerId, request.imageUrls()),
                        now,
                        now);
        return ProductResponse.from(products.insert(product));
    }

    public ProductResponse update(String id, String sellerId, ProductRequest request) {
        var changes =
                Update.update("name", request.name().strip())
                        .set("description", request.description().strip())
                        .set("price", request.price())
                        .set("quantity", request.quantity())
                        .set("imageUrls", images.validate(sellerId, request.imageUrls()))
                        .set("updatedAt", Instant.now());
        var options = FindAndModifyOptions.options().returnNew(true);
        var updated =
                mongo.findAndModify(ownedProduct(id, sellerId), changes, options, Product.class);
        if (updated == null) {
            throw notFound();
        }
        return ProductResponse.from(updated);
    }

    public void delete(String id, String sellerId) {
        if (mongo.findAndRemove(ownedProduct(id, sellerId), Product.class) == null) {
            throw notFound();
        }
    }

    private Query ownedProduct(String id, String sellerId) {
        return Query.query(Criteria.where("id").is(id).and("sellerId").is(sellerId));
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found.");
    }
}
