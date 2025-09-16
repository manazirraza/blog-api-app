package com.blog.services;

import java.util.List;

import com.blog.entities.Post;
import com.blog.payloads.PostDto;
import com.blog.payloads.PostResponse;

public interface PostService {
	//create
	PostDto createPost(PostDto postDto, Integer userId, Integer categoryId);
	
	//update
	PostDto updatePost(PostDto postDto, Integer id);
	
	//delete
	void deletePost(Integer postId);
	
	//getByID
	PostDto getPostById(Integer postId);
	
	//getAll
	PostResponse getAllPosts(Integer pageNumber, Integer pageSize, String sortBy, String sortDir);
	
	//get all post by category
	
	PostResponse getPostByCategory(Integer catId, Integer pageNumber, Integer pageSize);

	//get all post by user
	
	PostResponse getPostByUser(Integer userId, Integer pageNumber, Integer pageSize);
		
	//search post
	List<PostDto> searchPosts(String keyword);


	
	
	

}
