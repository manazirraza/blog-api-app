package com.blog.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.blog.payloads.ApiResponse;
import com.blog.payloads.CategoryDto;
import com.blog.services.CategoryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/category")
public class CategoryController {
	
	@Autowired
	private CategoryService catService;
	
	
	//create
	@PostMapping("/")
	public ResponseEntity<CategoryDto> saveCategory(@Valid @RequestBody CategoryDto catDto){
		
		CategoryDto category = catService.createCategory(catDto);
		
		return new ResponseEntity<>(category, HttpStatus.CREATED);
	}
	
	//update- PUT
	@PutMapping("/{catId}")
	public ResponseEntity<CategoryDto> updateCat(@Valid @RequestBody CategoryDto catDto, @PathVariable Integer catId){
		
		CategoryDto updatedCategory = catService.updateCategory(catDto, catId);
		
		return new ResponseEntity<>(updatedCategory, HttpStatus.OK);
		
		
	}
	
	//delete
	@DeleteMapping("/{catId}")
	public ResponseEntity<ApiResponse> deleteCat( @PathVariable Integer catId){
		
		catService.deleteCategory(catId);
		return new ResponseEntity<>(new ApiResponse("Category Deleted successfully", true),HttpStatus.OK);
		
	}
	
	//GetBy ID
	@GetMapping("/{catId}")
	public ResponseEntity<CategoryDto> getById( @PathVariable Integer catId){
		
		CategoryDto byId = catService.getCategoryById(catId);
		return ResponseEntity.ok(byId);
		
		
	}
	
	//get all
	
	@GetMapping("/")
	public ResponseEntity<List<CategoryDto>> getAllCat(){
		
		List<CategoryDto> allCategory = catService.getAllCategory();
		return ResponseEntity.ok(allCategory);
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	

}
