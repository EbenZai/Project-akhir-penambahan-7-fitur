package com.example.productcrud.controller;

import com.example.productcrud.dto.ChangePasswordRequest;
import com.example.productcrud.model.User;
import com.example.productcrud.repository.UserRepository;
import com.example.productcrud.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UserController {

    private final UserRepository userRepository;
    private final UserService userService;

    public UserController(UserRepository userRepository, UserService userService) {
        this.userRepository = userRepository;
        this.userService = userService;
    }

    private User getCurrentUser(UserDetails userDetails) {
        return userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));
    }

    @GetMapping("/profile")
    public String showProfile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        model.addAttribute("user", getCurrentUser(userDetails));
        return "user/profile";
    }

    @GetMapping("/profile/edit")
    public String showEditProfile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        model.addAttribute("user", getCurrentUser(userDetails));
        return "user/profile-edit";
    }

    @PostMapping("/profile/edit")
    public String saveProfile(@AuthenticationPrincipal UserDetails userDetails,
                              @RequestParam(required = false) String fullName,
                              @RequestParam(required = false) String email,
                              @RequestParam(required = false) String phoneNumber,
                              @RequestParam(required = false) String address,
                              @RequestParam(required = false) String bio,
                              @RequestParam(required = false) String profileImageUrl,
                              RedirectAttributes redirectAttributes) {
        User user = getCurrentUser(userDetails);
        user.setFullName(fullName != null ? fullName.trim() : null);
        user.setEmail(email != null ? email.trim() : null);
        user.setPhoneNumber(phoneNumber != null ? phoneNumber.trim() : null);
        user.setAddress(address != null ? address.trim() : null);
        user.setBio(bio != null ? bio.trim() : null);
        user.setProfileImageUrl(profileImageUrl != null ? profileImageUrl.trim() : null);
        userRepository.save(user);
        redirectAttributes.addFlashAttribute("success", "Profil berhasil diperbarui!");
        return "redirect:/profile";
    }

    @GetMapping("/profile/change-password")
    public String showChangePasswordForm(Model model) {
        model.addAttribute("changePasswordRequest", new ChangePasswordRequest());
        return "user/change-password";
    }

    @PostMapping("/profile/change-password")
    public String processChangePassword(@ModelAttribute ChangePasswordRequest req,
                                        @AuthenticationPrincipal UserDetails userDetails,
                                        RedirectAttributes redirectAttributes) {
        if (req.getNewPassword() == null || req.getNewPassword().trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Password baru tidak boleh kosong!");
            return "redirect:/profile/change-password";
        }
        if (!req.getNewPassword().equals(req.getConfirmNewPassword())) {
            redirectAttributes.addFlashAttribute("error", "Konfirmasi password tidak cocok!");
            return "redirect:/profile/change-password";
        }

        User currentUser = getCurrentUser(userDetails);
        boolean success = userService.changePassword(currentUser,
                req.getOldPassword(), req.getNewPassword());

        if (!success) {
            redirectAttributes.addFlashAttribute("error", "Password lama tidak sesuai!");
            return "redirect:/profile/change-password";
        }

        redirectAttributes.addFlashAttribute("success", "Password berhasil diubah!");
        return "redirect:/profile";
    }
}