package com.cloudvault.controller;

import com.cloudvault.service.S3Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.net.URL;

@Controller
public class VaultController {

    private final S3Service s3Service;

    public VaultController(S3Service s3Service) {
        this.s3Service = s3Service;
    }

    @Value("${aws.s3.bucketName}")
    private String bucketName;

    @GetMapping("/error")
    public String error(Model model) {
        model.addAttribute("status", 500);
        model.addAttribute("error", "Error");
        model.addAttribute("message", "An unexpected error occurred.");
        return "error";
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("bucketName", bucketName);
        model.addAttribute("files", s3Service.listFiles());
        String s3Error = s3Service.getLastError();
        if (s3Error != null && !s3Error.isEmpty()) {
            model.addAttribute("error", "S3 error: " + s3Error);
        } else {
            model.addAttribute("error", null);
        }
        model.addAttribute("message", null);
        return "index";
    }

    @GetMapping("/login")
    public String login(@RequestParam(required = false) String error,
                        @RequestParam(required = false) String logout,
                        Model model) {
        if (error != null) {
            model.addAttribute("error", "Invalid username or password.");
        }
        if (logout != null) {
            model.addAttribute("logout", "You have been logged out.");
        }
        return "login";
    }

    @PostMapping("/upload")
    public String upload(@RequestParam("file") MultipartFile file,
                         RedirectAttributes redirectAttributes) {
        try {
            if (file.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Please select a file to upload.");
                return "redirect:/";
            }
            s3Service.uploadFile(file.getOriginalFilename(), file.getBytes(), file.getContentType());
            redirectAttributes.addFlashAttribute("message", "File uploaded successfully: " + file.getOriginalFilename());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", "Upload failed: " + ex.getMessage());
        }
        return "redirect:/";
    }

    @GetMapping("/download")
    public String download(@RequestParam("key") String key,
                           RedirectAttributes redirectAttributes) {
        try {
            URL presignedUrl = s3Service.generatePresignedUrl(key);
            return "redirect:" + presignedUrl.toString();
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", "Download failed: " + ex.getMessage());
            return "redirect:/";
        }
    }

    @GetMapping("/delete")
    public String delete(@RequestParam("key") String key,
                         RedirectAttributes redirectAttributes) {
        try {
            s3Service.deleteFile(key);
            redirectAttributes.addFlashAttribute("message", "File deleted: " + key);
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", "Delete failed: " + ex.getMessage());
        }
        return "redirect:/";
    }
}
