package com.blog.controllers;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.util.StreamUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.blog.config.AppConstants;
import com.blog.entities.Post;
import com.blog.payloads.ApiResponse;
import com.blog.payloads.PostDto;
import com.blog.payloads.PostResponse;
import com.blog.repositories.PostRepo;
import com.blog.services.FileService;
import com.blog.services.PostService;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api")
public class PostController {
	
	@Autowired
	private PostService postService;
	
	@Autowired
	private FileService fileService;
	
	//create
	@PostMapping("/user/{userId}/category/{categoryId}/posts")
	public ResponseEntity<PostDto> createPost(
			@RequestBody PostDto postDto,
			@PathVariable Integer userId,
			@PathVariable Integer categoryId )
	{
		
		PostDto createPost = postService.createPost(postDto, userId, categoryId);
		return new ResponseEntity<PostDto>(createPost , HttpStatus.CREATED);
	}
	
	
//	//get by user
	@GetMapping("/user/{userId}/posts")
	public ResponseEntity<PostResponse> getPostByUser(
			@PathVariable Integer userId,
			@RequestParam(value = "pageNumber", defaultValue = "0", required = false) Integer PageNumber,
			@RequestParam(value="pageSize", defaultValue = "5", required = false) Integer pageSize
			
			){
		
		PostResponse postByUser = postService.getPostByUser(userId, PageNumber, pageSize );
		return new ResponseEntity<PostResponse>(postByUser, HttpStatus.OK);
	}
	
	
	//get by category
		@GetMapping("/category/{categoryId}/posts")
		public ResponseEntity<PostResponse> getPostByCategory(
				@PathVariable Integer categoryId,
				@RequestParam(value = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer PageNumber,
				@RequestParam(value="pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize
				){
			
			PostResponse postByCategory = postService.getPostByCategory(categoryId, PageNumber, pageSize);
			return new ResponseEntity<PostResponse>(postByCategory, HttpStatus.OK);
		}
		
		
		
		//get bY ID
		@GetMapping("/posts/{postId}")
		public ResponseEntity<PostDto> getPost(@PathVariable Integer postId){
			
			PostDto post = postService.getPostById(postId);
			return ResponseEntity.ok(post);
			
		}
		
		//get ALL Post
		@GetMapping("/posts")
		public ResponseEntity<PostResponse> getAllPost(
				@RequestParam(value="pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
				@RequestParam(value="pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
				@RequestParam(value = "sortBy", defaultValue = AppConstants.SORT_BY, required = false) String sortBy,
				@RequestParam(value = "sortDir", defaultValue = AppConstants.SORT_DIR, required = false) String sortDir
				){
		PostResponse allPosts = postService.getAllPosts(pageNumber, pageSize,sortBy, sortDir);
			
			return new ResponseEntity<PostResponse>(allPosts, HttpStatus.OK);
			
		}
		
		//delete post
		@DeleteMapping("/posts/{postId}")
		public ResponseEntity<ApiResponse> deletePost(@PathVariable Integer postId){
			
			postService.deletePost(postId);
			return new ResponseEntity(new ApiResponse("Post deleted successfully", true), HttpStatus.OK);
		}
		
		//update post
		@PutMapping("/posts/{postId}")
		public ResponseEntity<PostDto> updatePost(@RequestBody PostDto postDto, @PathVariable Integer postId){
			PostDto updatedPost = postService.updatePost(postDto, postId);
			
			return ResponseEntity.ok(updatedPost);
		}
		
		//search method
		@GetMapping("posts/search/{keyword}")
		public ResponseEntity<List<PostDto>> searchPostByTitle(@PathVariable String keyword){
			
			List<PostDto> posts = postService.searchPosts(keyword);
			return new ResponseEntity<List<PostDto>>(posts, HttpStatus.OK);
			
		}
		
		@Value("${project.image}")
		private String path;
	
		//Post Image Upload
		@PostMapping("/post/image/upload/{postId}")
		public ResponseEntity<PostDto> uploadPostImage(
				@RequestParam("image") MultipartFile image,
				@PathVariable Integer postId
				) throws IOException{
			
			PostDto postDto = postService.getPostById(postId);
			String fileName = fileService.uploadImage(path, image);
			System.out.println(fileName);
			
			
			postDto.setImageName(fileName);
			PostDto updatePost = postService.updatePost(postDto, postId);
			
			return new ResponseEntity<PostDto>(updatePost, HttpStatus.OK);
			
		}
		
		
		@GetMapping(value = "post/image/{imageName}", produces = MediaType.IMAGE_JPEG_VALUE)
		public void downloadImage(
				@PathVariable("imageName") String imageName,
				HttpServletResponse response) throws IOException 
		{
			InputStream resource = fileService.getResource(path, imageName);
			response.setContentType(MediaType.IMAGE_JPEG_VALUE);
			org.springframework.util.StreamUtils.copy(resource, response.getOutputStream());
		}
	
		
	
	
	
	
	
	
	
	
	

}
