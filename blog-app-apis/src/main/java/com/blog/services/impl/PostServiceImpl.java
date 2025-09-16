package com.blog.services.impl;

import java.awt.print.Pageable;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.blog.entities.Category;
import com.blog.entities.Post;
import com.blog.entities.User;
import com.blog.exceptions.ResourceNotFoundException;
import com.blog.payloads.PostDto;
import com.blog.payloads.PostResponse;
import com.blog.repositories.CategoryRepo;
import com.blog.repositories.PostRepo;
import com.blog.repositories.UserRepo;
import com.blog.services.PostService;

@Service
public class PostServiceImpl implements PostService {
	
	@Autowired
	private PostRepo postRepo;
	
	@Autowired
	private ModelMapper modelMapper;
	
	@Autowired
	private UserRepo userRepo;
	
	@Autowired
	private CategoryRepo categoryRepo;

	
	@Override
	public PostDto createPost(PostDto postDto, Integer userId, Integer categoryId) {
		Post post = dtoToPost(postDto);
		
		User user = userRepo.findById(userId).orElseThrow(()->new ResourceNotFoundException("User", "id", userId));
		Category category = categoryRepo.findById(categoryId).orElseThrow(()->new ResourceNotFoundException("Category", "id", categoryId));
		post.setImageName("default.png");
		post.setAddedDate(new Date());
		post.setUser(user);
		post.setCategory(category);
		postRepo.save(post);
		
		return postToDto(post);
	}

	@Override
	public PostDto updatePost(PostDto postDto, Integer id) {
		
		Post post = postRepo.findById(id).orElseThrow(()->new ResourceNotFoundException("post", "id", id));
		post.setTitle(postDto.getTitle());
		post.setContent(postDto.getContent());
		post.setAddedDate(new Date());
		post.setImageName(postDto.getImageName());
		
		postRepo.save(post);
		
		
		
		return postToDto(post);
	}

	@Override
	public void deletePost(Integer postId) {
		Post post = postRepo.findById(postId).orElseThrow(()->new ResourceNotFoundException("post", "id", postId));
		postRepo.delete(post);

	}

	@Override
	public PostDto getPostById(Integer postId) {
		
		 Post post = postRepo.findById(postId).orElseThrow(()->new ResourceNotFoundException("post", "id", postId));
		return postToDto(post);
	}

	@Override
	public PostResponse getAllPosts(Integer pageNumber, Integer pageSize,String sortBy, String sortDir) {
		
		Sort sort=null;
		if(sortDir.equalsIgnoreCase("asc")) {
			
			sort=sort.by(sortBy).ascending();
		}
		else {
			sort=sort.by(sortBy).descending();
		}
		
		PageRequest p = PageRequest.of(pageNumber, pageSize, sort);
		Page<Post> pagePost = postRepo.findAll(p);
		List<Post> posts = pagePost.getContent();
	 
		List<PostDto> allPosts = posts.stream().map(post->postToDto(post)).collect(Collectors.toList());
		
		PostResponse postResponse=new PostResponse();
		
		postResponse.setContent(allPosts);
		postResponse.setPageNumber(pagePost.getNumber());
		postResponse.setPageSize(pagePost.getSize());
		postResponse.setTotalPages(pagePost.getTotalPages());
		postResponse.setTotalElements(pagePost.getTotalElements());
		postResponse.setLastPage(pagePost.isLast());
		
		
		return postResponse;
	}

	@Override
	public PostResponse getPostByCategory(Integer catId, Integer pageNumber, Integer pageSize) {
		
		Category category = categoryRepo.findById(catId).orElseThrow(()->new ResourceNotFoundException("Category", "id", catId));
		
		PageRequest p = PageRequest.of(pageNumber, pageSize);
		Page<Post> pagePost = postRepo.findByCategory(category, p);
		List<Post> posts = pagePost.getContent();
		
		List<PostDto> postDtos = posts.stream().map(post->postToDto(post)).collect(Collectors.toList());
		
		PostResponse postResponse=new PostResponse();
		
		postResponse.setContent(postDtos);
		postResponse.setPageNumber(pagePost.getNumber());
		postResponse.setPageSize(pagePost.getSize());
		postResponse.setTotalPages(pagePost.getTotalPages());
		postResponse.setTotalElements(pagePost.getTotalElements());
		postResponse.setLastPage(pagePost.isLast());
		
		
		return postResponse;

		
	}

	@Override
	public PostResponse getPostByUser(Integer userId, Integer pageNumber, Integer pageSize) {
		
		User user = userRepo.findById(userId).orElseThrow(()->new ResourceNotFoundException("User", "id",userId ));
		
		PageRequest p = PageRequest.of(pageNumber, pageSize);
		Page<Post> pagePost = postRepo.findByUser(user, p);
		List<Post> posts= pagePost.getContent();
		
		List<PostDto> postDtos = posts.stream().map(post->postToDto(post)).collect(Collectors.toList());
		
		PostResponse postResponse=new PostResponse();
		
		postResponse.setContent(postDtos);
		postResponse.setPageNumber(pagePost.getNumber());
		postResponse.setPageSize(pagePost.getSize());
		postResponse.setTotalPages(pagePost.getTotalPages());
		postResponse.setTotalElements(pagePost.getTotalElements());
		postResponse.setLastPage(pagePost.isLast());
		
		
		return postResponse;
		
	}

	@Override
	public List<PostDto> searchPosts(String keyword) {
		List<Post> posts = postRepo.findByTitleContaining(keyword);
		List<PostDto> postDtos = posts.stream().map(post->postToDto(post)).collect(Collectors.toList());
		return postDtos;
	}
	
	
	private Post dtoToPost(PostDto postDto) {
		return modelMapper.map(postDto, Post.class);
	}
	
	private PostDto postToDto(Post post) {
		return modelMapper.map(post, PostDto.class);
	}

	

}
