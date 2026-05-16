package uz.urinov.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Override
    @Transactional
    public ProductDto create(ProductCreateRequest request) {
        ProductEntity entity = ProductMapper.toEntity(request);
        productRepository.save(entity);
        return ProductMapper.toDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDto getById(Long id) {
        ProductEntity entity = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        return ProductMapper.toDto(entity);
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
