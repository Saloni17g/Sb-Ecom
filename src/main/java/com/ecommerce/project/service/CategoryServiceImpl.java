package com.ecommerce.project.service;

import com.ecommerce.project.exceptions.APIException;
import com.ecommerce.project.exceptions.ResourceNotFoundException;
import com.ecommerce.project.model.Category;
import com.ecommerce.project.payLoad.CategoryDTO;
import com.ecommerce.project.payLoad.CategoryResponse;
import com.ecommerce.project.repositories.CategoryRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

   // private List<Category> categories= new ArrayList<>();
   // private Long nextId = 1L;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public CategoryResponse getAllCategories(Integer pageNumber, Integer pageSize,String sortBy,String sortOrder) {
        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageDetails = PageRequest.of(pageNumber,pageSize,sortByAndOrder);
        Page<Category> categoryPage = categoryRepository.findAll(pageDetails);
       // List<Category> categories=categoryRepository.findAll();
        List<Category> categories= categoryPage.getContent();
        if(categories.isEmpty()){
            throw new APIException("No Category created till now !!");
        }
        List<CategoryDTO> categoryDTOS=categories.stream()
                .map(c->modelMapper.map(c,CategoryDTO.class)).toList();

        CategoryResponse categoryResponse=new CategoryResponse();
        categoryResponse.setContent(categoryDTOS);
        categoryResponse.setPageNumber(categoryPage.getNumber());
        categoryResponse.setPageSize(categoryPage.getSize());
        categoryResponse.setTotalPages(categoryPage.getTotalPages());
        categoryResponse.setTotalElements(categoryPage.getTotalElements());
        categoryResponse.setLastPage(categoryPage.isLast());
        return categoryResponse;
    }

    @Override
    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        Category category=modelMapper.map(categoryDTO,Category.class);
        Category categoryFromDb= categoryRepository.findByCategoryName(category.getCategoryName());
          //category.setCategoryId(nextId++);
          //categories.add(category);
        if(categoryFromDb!=null){
            throw new APIException("Category with the name "+category.getCategoryName()+" already exists");
        }
        Category savedCategory = categoryRepository.save(category);
        return modelMapper.map(savedCategory,CategoryDTO.class);
    }

    @Override
    public CategoryDTO deleteCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category","category Id",categoryId));
        //.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Category not found"));
//        List<Category> categories = categoryRepository.findAll();
//        Category category= categories.stream()
//                .filter(c->c.getCategoryId().equals(categoryId))
//                .findFirst()
//                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
        //.orElse(null);
//        if(category==null){
//            return "Category Not Found";
//        }
        //categories.remove(category);
        categoryRepository.delete(category);
        return modelMapper.map(category,CategoryDTO.class);
    }

    @Override
    public CategoryDTO updateCategory(CategoryDTO categoryDTO, Long categoryId) {
       // List<Category> categories = categoryRepository.findAll();
      //  Optional<Category> savedCategoryOptional = categoryRepository.findById(categoryId);
        Category savedCategory = categoryRepository.findById(categoryId)
                .orElseThrow(()-> new ResourceNotFoundException("Category","category Id",categoryId));
                //.orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));

        Category category=modelMapper.map(categoryDTO,Category.class);
        category.setCategoryId(categoryId);
        savedCategory=categoryRepository.save(category);

        return modelMapper.map(savedCategory,CategoryDTO.class);

        //        Optional<Category> optionalCategory=categories.stream()
        //                .filter(c->c.getCategoryId().equals(categoryId))
        //                .findFirst();
        //        if(optionalCategory.isPresent()){
        //             Category existingCategory =optionalCategory.get();
        //             //existingCategory.setCategoryId(category.getCategoryId());
        //             existingCategory.setCategoryName(category.getCategoryName());
        //            return categoryRepository.save(existingCategory);
        //        }else {
        //              throw  new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found");
        //        }
       // return "";
    }


}
