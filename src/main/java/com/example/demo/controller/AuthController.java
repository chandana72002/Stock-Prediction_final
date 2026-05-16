//package com.example.demo.controller;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.*;
//
//import jakarta.servlet.http.HttpSession;
//
//import com.example.demo.Repository.PredictionRepository;
//import com.example.demo.Repository.UserRepository;
//import com.example.demo.UserEntity.User;
//
//@Controller
//public class AuthController {
//
//    @Autowired
//    private UserRepository repo;
//
//    @Autowired
//    private PredictionRepository predRepo;
//
//    // Home Page
//    @GetMapping("/")
//    public String home() {
//        return "home";
//    }
//
//    // Register Page
//    @GetMapping("/register")
//    public String registerPage() {
//        return "register";
//    }
//
//    // Register Save
//    @PostMapping("/register")
//    public String register(User user) {
//        user.setRole("USER");   // Default role
//        repo.save(user);
//        return "redirect:/login";
//    }
//
//    // Login Page
//    @GetMapping("/login")
//    public String loginPage() {
//        return "login";
//    }
//
//    // Login Check
//    @PostMapping("/login")
//    public String login(@RequestParam String email,
//                        @RequestParam String password,
//                        Model model,
//                        HttpSession session) {
//
//        User user = repo.findByEmailAndPassword(email, password);
//
//        if (user == null) {
//            model.addAttribute("error", "Invalid Credentials");
//            return "login";
//        }
//
//        // Store user in session
//        session.setAttribute("loggedInUser", user);
//
//        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
//            return "redirect:/admin-dashboard";
//        } else {
//            return "redirect:/user-dashboard";
//        }
//    }
//
//    // User Dashboard
//    @GetMapping("/user-dashboard")
//    public String userDashboard(HttpSession session) {
//
//        if (session.getAttribute("loggedInUser") == null) {
//            return "redirect:/login";
//        }
//
//        return "user-dashboard";
//    }
//
//    // Admin Dashboard
//    @GetMapping("/admin-dashboard")
//    public String adminDashboard(HttpSession session) {
//
//        User user = (User) session.getAttribute("loggedInUser");
//
//        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
//            return "redirect:/login";
//        }
//
//        return "admin-dashboard";
//    }
//
//    // Admin Analytics
//    @GetMapping("/admin-analytics")
//    public String analytics(Model model, HttpSession session) {
//
//        User user = (User) session.getAttribute("loggedInUser");
//
//        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
//            return "redirect:/login";
//        }
//
//        long users = repo.count();
//        long predictions = predRepo.count();
//
//        model.addAttribute("users", users);
//        model.addAttribute("predictions", predictions);
//
//        return "admin-analytics";
//    }
//
//    // Logout
//    @GetMapping("/logout")
//    public String logout(HttpSession session) {
//        session.invalidate();
//        return "redirect:/login";
//    }
//}