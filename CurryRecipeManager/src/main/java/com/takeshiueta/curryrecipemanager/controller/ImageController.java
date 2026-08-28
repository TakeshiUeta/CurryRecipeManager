package com.takeshiueta.curryrecipemanager.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.takeshiueta.curryrecipemanager.service.ImageService;

/** 画像管理コントローラ */
@Controller
@RequestMapping("/recipe")
public class ImageController {
	// 画像管理ビジネスロジック
	@Autowired
	ImageService imageService;

	@PostMapping("/image/upload")
	public String postUploadInsert(@RequestParam Integer id, @RequestParam MultipartFile file) {
		imageService.saveImage(id, file);
		return "redirect:/recipe/sc101recipe-list";
	}
}
