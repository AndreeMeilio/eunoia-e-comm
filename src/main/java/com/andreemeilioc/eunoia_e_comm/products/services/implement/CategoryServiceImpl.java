package com.andreemeilioc.eunoia_e_comm.products.services.implement;

import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.BussinessRequirementInvalidException;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceNotFoundException;
import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceUniqueException;
import com.andreemeilioc.eunoia_e_comm.products.mappers.CategoryMapper;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.CategoryWritingRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.CategoryBasicResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Category;
import com.andreemeilioc.eunoia_e_comm.products.repositories.CategoryRepository;
import com.andreemeilioc.eunoia_e_comm.products.repositories.CategorySpecification;
import com.andreemeilioc.eunoia_e_comm.products.repositories.ProductRepository;
import com.andreemeilioc.eunoia_e_comm.products.services.contract.CategoryServiceContract;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryServiceContract {

    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private ProductRepository productRepository;

    @Override
    public Page<CategoryBasicResponse> getAllCategories(
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder,
            String key
    ) {
        final Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.valueOf(sortOrder.toUpperCase()), sortBy)
        );

        final Specification<Category> specification = CategorySpecification.searchCategory(key);

        final Page<Category> categories = categoryRepository.findAll(specification, pageable);

        return categories.map(category -> categoryMapper.categoryEntityToBasicResponse(category));
    }

    @Override
    public CategoryBasicResponse getDetailCategory(String categoryId) {
        return categoryMapper.categoryEntityToBasicResponse(
                categoryRepository.findById(categoryId).orElseThrow(
                        () -> new ResourceNotFoundException("Category with id " + categoryId + " has not been found")
                )
        );
    }

    @Transactional
    @Override
    public CategoryBasicResponse createCategory(CategoryWritingRequest request) {
        if (categoryRepository.existsByCategoryNameIgnoreCase(request.getCategoryName()))
            throw new ResourceUniqueException("Category " + request.getCategoryName() + " is already exists");

        Category category = categoryRepository.save(new Category(request.getCategoryName(), request.getCategoryDescription()));
        if (request.getProducts() != null && !request.getProducts().isEmpty()){
            categoryRepository.updateProductToSpecificCategory(category, request.getProducts());
        }

        return categoryMapper.categoryEntityToBasicResponse(
                category
        );
    }

    @Transactional
    @Override
    public CategoryBasicResponse updateCategory(CategoryWritingRequest request, String categoryId) {
        if (categoryRepository.existsByCategoryNameIgnoreCase(request.getCategoryName()))
            throw new ResourceUniqueException("Category " + request.getCategoryName() + "is already exists");

        Category category = categoryRepository.findById(categoryId).orElseThrow(
                () -> new ResourceNotFoundException("Category with id " + categoryId + " has not been found")
        );
        category.setCategoryName(request.getCategoryName());

        return categoryMapper.categoryEntityToBasicResponse(category);
    }

    @Transactional
    @Override
    public Boolean deleteCategory(String categoryId) {
        final Category category = categoryRepository.findById(categoryId).orElseThrow(
                () -> new ResourceNotFoundException("Category with id " + categoryId + " has not been found")
        );
        if (productRepository.existsByCategory(category))
            throw new BussinessRequirementInvalidException("Category " + category.getCategoryName() + " is bound to several products");

        categoryRepository.delete(category);

        return true;
    }

    @Override
    public CategoryBasicResponse addProductToCategory(String categoryId, List<String> products) {
        final Category category = categoryRepository.findById(categoryId).orElseThrow(
                () -> new ResourceNotFoundException("Category with id " + categoryId + " has not found")
        );

        if (products != null && !products.isEmpty())
            categoryRepository.updateProductToSpecificCategory(category, products);

        return categoryMapper.categoryEntityToBasicResponse(category);
    }

    @Override
    public CategoryBasicResponse removeProductFromCategory(String categoryId, List<String> products) {
        final Category category = categoryRepository.findById(categoryId).orElseThrow(
                () -> new ResourceNotFoundException("Category with id " + categoryId + " has not found")
        );

        if (products != null && !products.isEmpty())
            categoryRepository.updateProductRemoveFromSpecificCategory(category, products);

        return categoryMapper.categoryEntityToBasicResponse(category);
    }
}
