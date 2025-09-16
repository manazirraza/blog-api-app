package com.blog.services.impl;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.blog.entities.Category;
import com.blog.exceptions.ResourceNotFoundException;
import com.blog.payloads.CategoryDto;
import com.blog.repositories.CategoryRepo;
import com.blog.services.CategoryService;

@Service
public class CategoryServiceImpl implements CategoryService {

	@Autowired
	private CategoryRepo catRepo;
	
	@Autowired
	private ModelMapper modelMapper;
	
	@Override
	public CategoryDto createCategory(CategoryDto categoryDto) {
		
		Category cat = DtoToCat(categoryDto);
		Category saved = catRepo.save(cat);
		
		return CatToDto(saved);
	}

	@Override
	public CategoryDto updateCategory(CategoryDto categoryDto, Integer categoryId) {
		
		Category cat = catRepo.findById(categoryId).orElseThrow(()->new ResourceNotFoundException("Category", "id", categoryId));
		
		cat.setCategoryTitle(categoryDto.getCategoryTitle());
		cat.setCategoryDescription(categoryDto.getCategoryDescription());
		catRepo.save(cat);
		
		return CatToDto(cat);
	}

	@Override
	public void deleteCategory(Integer categoryId) {
		Category cat = catRepo.findById(categoryId).orElseThrow(()->new ResourceNotFoundException("Category", "id", categoryId));
		catRepo.delete(cat);
		
	}

	@Override
	public CategoryDto getCategoryById(Integer categoryId) {
		
		Category cat = catRepo.findById(categoryId).orElseThrow(()->new ResourceNotFoundException("Category", "id", categoryId));

		return CatToDto(cat);
	}

	@Override
	public List<CategoryDto> getAllCategory() {
		List<Category> calAll = catRepo.findAll();
		
		List<CategoryDto> collect = calAll.stream().map(cat-> CatToDto(cat)).collect(Collectors.toList());
		return collect;
	}
	
	private Category DtoToCat(CategoryDto catDto) {
		
		Category category = modelMapper.map(catDto, Category.class);
		return category;
	}
	
	private CategoryDto CatToDto(Category cat) {
		
		CategoryDto categoryDto = modelMapper.map(cat, CategoryDto.class);
		return categoryDto;
	}

}
