package uz.urinov.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uz.urinov.dto.ProductCreateRequest;
import uz.urinov.dto.ProductDto;
import uz.urinov.dto.ProductUpdateRequest;
import uz.urinov.enums.CacheMode;
import uz.urinov.service.ManualCachingProductService;
import uz.urinov.service.ProductService;
import uz.urinov.service.ProductServiceImpl;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductServiceImpl productServiceImpl;
    private final ManualCachingProductService manualCachingProductService;

    @PostMapping
    public ResponseEntity<ProductDto> create(@RequestBody ProductCreateRequest request,
                                             @RequestParam(value = "cacheMode", defaultValue = "NONE_CACHE") CacheMode cacheMode) {
        log.info("Creating product with cache mode: {}", cacheMode);
        ProductService service = resolveProductService(cacheMode);
        ProductDto dto = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getById(@PathVariable Long id,
                                              @RequestParam(value = "cacheMode", defaultValue = "NONE_CACHE") CacheMode cacheMode) {
        log.info("Getting product {} with  cacheMode={}",id, cacheMode);
        ProductService service = resolveProductService(cacheMode);
        ProductDto dto = service.getById(id);
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    public ResponseEntity<List<ProductDto>> getAll() {
        return ResponseEntity.ok(productServiceImpl.getAll());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> update(@PathVariable Long id,
                                             @RequestBody ProductUpdateRequest request,
                                             @RequestParam(value = "cacheMode", defaultValue = "NONE_CACHE") CacheMode cacheMode) {
        log.info("Updating product {} with  cacheMode={}",id, cacheMode);
        ProductService service = resolveProductService(cacheMode);
        ProductDto update = service.update(id, request);
        return ResponseEntity.ok(update);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
                                       @RequestParam(value = "cacheMode", defaultValue = "NONE_CACHE") CacheMode cacheMode) {
        log.info("Deleting product {} with cacheMode={}",id, cacheMode);
        ProductService service = resolveProductService(cacheMode);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    private ProductService resolveProductService(CacheMode cacheMode) {
        return switch (cacheMode){
            case NONE_CACHE -> productServiceImpl;
            case MANUAL -> manualCachingProductService;
        };
    }
}
