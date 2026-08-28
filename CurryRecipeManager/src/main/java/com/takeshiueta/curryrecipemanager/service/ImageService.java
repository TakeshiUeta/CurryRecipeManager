package com.takeshiueta.curryrecipemanager.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.takeshiueta.curryrecipemanager.entity.Recipe;
import com.takeshiueta.curryrecipemanager.mapper.RecipeMapper;

/** 画像管理ビジネスロジック */
@Service
public class ImageService {
	// レシピマッパー
	@Autowired
	RecipeMapper recipeMapper;

	// 画像保存
	public String saveImage(Integer id, MultipartFile file) {
		// ファイル名を取得
		String fileName = file.getOriginalFilename();
		// 拡張子を取得
		String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
		// 取り込んだファイルがJPEG/JPG,PNG,WebP,GIFなのか確認
		if (!extension.equals("jpg") && !extension.equals("jpeg") && !extension.equals("png")
				&& !extension.equals("webp") && !extension.equals("gif")) {

			throw new IllegalArgumentException("対応していない画像形式です。");
		}
		// ファイルサイズが5MB以内か確認
		if (file.getSize() > 5 * 1024 * 1024) {
			throw new IllegalArgumentException("画像ファイルは5MB以内にしてください。");
		}
		// 取り込んだファイル名をレシピid.拡張子にする
		fileName = id + "." + extension;
		// 取り込んだファイルを所定のフォルダに格納
		Path uploadDir = Paths.get("images/recipe");
		// フォルダが存在しなければ作成
		try {
			Files.createDirectories(uploadDir);
		} catch (IOException e) {
			throw new IllegalStateException("画像保存先のフォルダ作成に失敗しました。", e);
		}
		// 保存先
		Path filePath = uploadDir.resolve(fileName);
		// ファイルを保存
		try {
			file.transferTo(filePath);
		} catch (IllegalStateException | IOException e) {
			throw new IllegalStateException("画像ファイルの保存に失敗しました。", e);
		}
		// 保存した画像パス
		String imagePath = "/images/recipe/" + fileName;
		// レシピ基本情報Entityにidと画像パスをセット
		Recipe recipe = new Recipe();
		recipe.setId(id);
		recipe.setImagePath(imagePath);
		// フォルダパスをDBに登録
		recipeMapper.updateImagePath(recipe);
		// 保存した画像パスを返す
		return imagePath;
	}

	// ファイル更新
	// レシピId,送信されたファイルを引数に保存した画像パス
	// 旧画像あり
	// 新画像を保存
	// DBを新画像パスに更新
	// 旧画像を削除

	// ファイル削除
	// レシピIdを引数に
	public void deleteImage(Integer id) {
	}
	// DBからファイルパスをゲット
	// パスからファイルを削除
	// DBのファイルパスを削除

}
