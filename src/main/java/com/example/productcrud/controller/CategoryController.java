package com.example.productcrud.controller;

import com.example.productcrud.model.Category;
import com.example.productcrud.model.User;
import com.example.productcrud.repository.UserRepository;
import com.example.productcrud.service.CategoryService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;
    private final UserRepository userRepository;

    public CategoryController(CategoryService categoryService, UserRepository userRepository) {
        this.categoryService = categoryService;
        this.userRepository = userRepository;
    }

    private User getCurrentUser(UserDetails userDetails) {
        return userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));
    }

    @GetMapping
    public String listCategories(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User currentUser = getCurrentUser(userDetails);
        model.addAttribute("categories", categoryService.findAllByUser(currentUser));
        return "category/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("category", new Category());
        return "category/form";
    }

    @PostMapping("/save")
    public String saveCategory(@ModelAttribute Category category,
                               @AuthenticationPrincipal UserDetails userDetails,
                               RedirectAttributes redirectAttributes) {
        User currentUser = getCurrentUser(userDetails);

        String trimmedName = category.getName() != null ? category.getName().trim() : "";
        if (trimmedName.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nama kategori tidak boleh kosong!");
            return category.getId() == null ? "redirect:/categories/new"
                    : "redirect:/categories/" + category.getId() + "/edit";
        }

        // Cek duplikat nama: untuk CREATE dan EDIT (kecuali nama kategori itu sendiri)
        categoryService.findAllByUser(currentUser).stream()
                .filter(c -> c.getName().equalsIgnoreCase(trimmedName)
                        && !c.getId().equals(category.getId()))
                .findFirst()
                .ifPresent(c -> {
                    throw new IllegalArgumentException("duplikat");
                });

        try {
            category.setName(trimmedName);
            category.setUser(currentUser);
            categoryService.save(category);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Nama kategori sudah digunakan!");
            return category.getId() == null ? "redirect:/categories/new"
                    : "redirect:/categories/" + category.getId() + "/edit";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Kategori berhasil disimpan!");
        return "redirect:/categories";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id,
                               @AuthenticationPrincipal UserDetails userDetails,
                               Model model, RedirectAttributes redirectAttributes) {
        User currentUser = getCurrentUser(userDetails);
        return categoryService.findByIdAndUser(id, currentUser)
                .map(cat -> {
                    model.addAttribute("category", cat);
                    return "category/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage", "Kategori tidak ditemukan.");
                    return "redirect:/categories";
                });
    }

    @PostMapping("/{id}/delete")
    public String deleteCategory(@PathVariable Long id,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 RedirectAttributes redirectAttributes) {
        User currentUser = getCurrentUser(userDetails);
        categoryService.findByIdAndUser(id, currentUser)
                .ifPresentOrElse(
                        cat -> {
                            categoryService.deleteByIdAndUser(id, currentUser);
                            redirectAttributes.addFlashAttribute("successMessage", "Kategori berhasil dihapus!");
                        },
                        () -> redirectAttributes.addFlashAttribute("errorMessage", "Kategori tidak ditemukan.")
                );
        return "redirect:/categories";
    }
}
