package uz.urinov.service;

import uz.urinov.dto.ProductCreateRequest;
import uz.urinov.dto.ProductDto;
import uz.urinov.dto.ProductUpdateRequest;

import java.util.List;

public interface ProductService {

    ProductDto create(ProductCreateRequest request);

    ProductDto getById(Long id);

    List<ProductDto> getAll();

    ProductDto update(Long id, ProductUpdateRequest request);

    void delete(Long id);
}
