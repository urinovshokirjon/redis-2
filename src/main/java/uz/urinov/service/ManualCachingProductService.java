package uz.urinov.service;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;
import uz.urinov.dto.ProductCreateRequest;
import uz.urinov.dto.ProductDto;
import uz.urinov.dto.ProductUpdateRequest;
import uz.urinov.entity.ProductEntity;
import uz.urinov.mapper.ProductMapper;
import uz.urinov.repository.ProductRepository;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
//@AllArgsConstructor
public class ManualCachingProductService implements ProductService {

    private final ProductRepository productRepository;
    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    private static final String PRODUCT_CACHE_KEY = "product:";

    @Override
    @Transactional
    public ProductDto create(ProductCreateRequest request) {
        log.info("Creating product in DB: {}", request.name());
        ProductEntity entity = ProductMapper.toEntity(request);
        productRepository.save(entity);
        return ProductMapper.toDto(entity);
    }

    @SneakyThrows
    @Override
    @Transactional(readOnly = true)
    public ProductDto getById(Long id) {

        log.info(">>> Getting product: id={}", id);
        var cacheKey = PRODUCT_CACHE_KEY + id;

        String objFromCache = stringRedisTemplate.opsForValue()
                .get(cacheKey);

        if (objFromCache != null) {
            log.info(">>> Getting product CACHE: id={}", id);
            ProductEntity entityCache = objectMapper.readValue(objFromCache, ProductEntity.class);
            return ProductMapper.toDto(entityCache);
        }
        log.info(">>> Product not found in cache: id={}", id);
        ProductEntity entityDb = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        stringRedisTemplate.opsForValue()
                .set(cacheKey, objectMapper.writeValueAsString(entityDb));
        log.info(">>> SET Product cached: id={}", id);

        return ProductMapper.toDto(entityDb);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDto> getAll() {
        return productRepository.findAll()
                .stream()
                .map(ProductMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public ProductDto update(Long id, ProductUpdateRequest request) {
        log.info("Updating product with id [{}] from DATABASE", id);
        ProductEntity entity = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        ProductMapper.updateEntity(entity, request);
        productRepository.save(entity);
        return ProductMapper.toDto(entity);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }
}
