package com.andreemeilioc.eunoia_e_comm.products.services.implement;

import com.andreemeilioc.eunoia_e_comm.core.configs.exceptions.ResourceNotFoundException;
import com.andreemeilioc.eunoia_e_comm.products.mappers.CategoryMapper;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.requests.CategoryWritingRequest;
import com.andreemeilioc.eunoia_e_comm.products.models.dtos.responses.CategoryBasicResponse;
import com.andreemeilioc.eunoia_e_comm.products.models.entities.Category;
import com.andreemeilioc.eunoia_e_comm.products.repositories.CategoryRepository;
import com.andreemeilioc.eunoia_e_comm.products.services.contract.CategoryServiceContract;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class CategoryServiceImpl implements CategoryServiceContract {

    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public Page<CategoryBasicResponse> getAllCategories(
            Integer page,
            Integer size,
            String sortBy,
            String sortOrder
    ) {
        final Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.valueOf(sortOrder.toUpperCase()), sortBy)
        );

        final Page<Category> categories = categoryRepository.findAll(pageable);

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

    @Override
    public CategoryBasicResponse createCategory(CategoryWritingRequest request) {
        return categoryMapper.categoryEntityToBasicResponse(
                categoryRepository.save(new Category(request.getCategoryName()))
        );
    }

    @Transactional
    @Override
    public CategoryBasicResponse updateCategory(CategoryWritingRequest request, String categoryId) {
        Category category = categoryRepository.findById(categoryId).orElseThrow(
                () -> new ResourceNotFoundException("Category with id " + categoryId + " has not been found")
        );
        category.setCategoryName(request.getCategoryName());

        return categoryMapper.categoryEntityToBasicResponse(category);
    }

    @Override
    public Boolean deleteCategory(String categoryId) {
        final Category category = categoryRepository.findById(categoryId).orElseThrow(
                () -> new ResourceNotFoundException("Category with id " + categoryId + " has not been found")
        );
        categoryRepository.delete(category);

        return true;
    }
}
