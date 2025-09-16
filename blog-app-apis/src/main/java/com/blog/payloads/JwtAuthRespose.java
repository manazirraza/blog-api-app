package com.blog.payloads;

import org.springframework.stereotype.Component;

import lombok.Data;

@Component
@Data
public class JwtAuthRespose {

	private String token;
}
