package com.example.demo.controller;

import java.util.List;
import java.util.Comparator;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpSession;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.example.demo.Repository.PredictionRepository;
import com.example.demo.Repository.UserRepository;
import com.example.demo.UserEntity.User;
import com.example.demo.UserEntity.Prediction;

@Controller
public class ProfileController {

    private final UserRepository userRepo;
    private final PredictionRepository predRepo;
    private final BCryptPasswordEncoder passwordEncoder;

    private static final String SESSION_USER = "loggedInUser";

    public ProfileController(UserRepository userRepo,
                             PredictionRepository predRepo) {

        this.userRepo = userRepo;
        this.predRepo = predRepo;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    // =================================
    // AUTO CREATE ADMIN
    // =================================
    @PostConstruct
    public void createAdmin() {

        User admin = userRepo.findByEmail("admin@gmail.com");

        if (admin == null) {

            User newAdmin = new User();
            newAdmin.setName("Admin");
            newAdmin.setEmail("admin@gmail.com");
            newAdmin.setPassword(passwordEncoder.encode("admin123"));
            newAdmin.setRole("ADMIN");

            userRepo.save(newAdmin);

            System.out.println("Default Admin Created!");
        }
    }

    // =================================
    // HOME PAGE
    // =================================
    @GetMapping("/")
    public String home() {
        return "home";
    }

    // =================================
    // REGISTER PAGE
    // =================================
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    // =================================
    // REGISTER USER
    // =================================
    @PostMapping("/register")
    public String register(@ModelAttribute User user, Model model) {

        if (userRepo.findByEmail(user.getEmail()) != null) {
            model.addAttribute("error", "Email already registered!");
            return "register";
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("USER");

        userRepo.save(user);

        return "redirect:/login";
    }

    // =================================
    // LOGIN PAGE
    // =================================
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // =================================
    // ADMIN LOGIN PAGE
    // =================================
    @GetMapping("/admin-login")
    public String adminLoginPage() {
        return "admin-login";
    }

    // =================================
    // LOGIN
    // =================================
    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        Model model,
                        HttpSession session) {

        User user = userRepo.findByEmail(email);

        if (user == null ||
            !passwordEncoder.matches(password, user.getPassword())) {

            model.addAttribute("error", "Invalid Credentials");
            return "login";
        }

        session.setAttribute(SESSION_USER, user);

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/admin-dashboard";
        } else {
            return "redirect:/user-dashboard";
        }
    }

    // =================================
    // ADMIN LOGIN
    // =================================
    @PostMapping("/admin-login")
    public String adminLogin(@RequestParam String email,
                             @RequestParam String password,
                             Model model,
                             HttpSession session) {

        User user = userRepo.findByEmail(email);

        if (user == null ||
            !"ADMIN".equalsIgnoreCase(user.getRole()) ||
            !passwordEncoder.matches(password, user.getPassword())) {

            model.addAttribute("error", "Invalid admin credentials");
            return "admin-login";
        }

        session.setAttribute(SESSION_USER, user);

        return "redirect:/admin-dashboard";
    }

    // =================================
    // USER DASHBOARD
    // =================================
    @GetMapping("/user-dashboard")
    public String userDashboard(HttpSession session, Model model) {

        User user = (User) session.getAttribute(SESSION_USER);

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("username", user.getName());
        model.addAttribute("email", user.getEmail());

        List<Prediction> predictions = predRepo.findByUser(user);

        double portfolioValue = 0;
        int total = predictions.size();
        int correctCount = 0;

        for (Prediction p : predictions) {

            portfolioValue += p.getAmount();

            if (p.isCorrect()) {
                correctCount++;
            }
        }

        // =========================
        // ACCURACY
        // =========================
        double accuracy = total == 0 ? 0 :
                ((double) correctCount / total) * 100;

        accuracy = Math.round(accuracy * 10.0) / 10.0;

        // =========================
        // DAILY PNL
        // =========================
        double dailyPnL = portfolioValue * 0.02;

        // =========================
        // SHARPE RATIO
        // =========================
        double sharpeRatio = accuracy / 25;

        sharpeRatio = Math.round(sharpeRatio * 100.0) / 100.0;

        // =========================
        // RISK SCORE (Improved)
        // =========================
        double riskScore =
                portfolioValue * (1 - accuracy / 100) * 0.1;

        riskScore = Math.round(riskScore * 10.0) / 10.0;

        // =========================
        // RISK LEVEL
        // =========================
        String riskLevel;

        if (riskScore < 5000) {
            riskLevel = "LOW";
        }
        else if (riskScore < 20000) {
            riskLevel = "MEDIUM";
        }
        else {
            riskLevel = "HIGH";
        }

        // =========================
        // RECENT PREDICTIONS
        // =========================
        List<Prediction> recentPredictions = predictions.stream()
                .sorted(Comparator.comparing(Prediction::getDateTime).reversed())
                .limit(5)
                .toList();

        // =========================
        // FORMAT NUMBERS
        // =========================
        model.addAttribute("portfolioValue",
                String.format("%,.2f", portfolioValue));

        model.addAttribute("dailyPnL",
                String.format("%,.2f", dailyPnL));

        model.addAttribute("accuracy", accuracy);
        model.addAttribute("sharpeRatio", sharpeRatio);

        model.addAttribute("riskScore",
                String.format("%,.2f", riskScore));

        model.addAttribute("riskLevel", riskLevel);

        model.addAttribute("recentPredictions", recentPredictions);

        return "user-dashboard";
    }
    // =================================
    // PERFORMANCE PAGE
    // =================================
    @GetMapping("/performance")
    public String performance(Model model, HttpSession session) {

        User user = (User) session.getAttribute(SESSION_USER);

        if (user == null) {
            return "redirect:/login";
        }

        long total = predRepo.countByUser(user);
        long correct = predRepo.countByUserAndCorrect(user, true);
        long wrong = total - correct;

        double accuracy = total == 0 ? 0 : ((double) correct / total) * 100;

        model.addAttribute("total", total);
        model.addAttribute("correct", correct);
        model.addAttribute("wrong", wrong);
        model.addAttribute("accuracy", Math.round(accuracy * 10.0) / 10.0);

        return "performance";
    }

    // =================================
    // ADMIN DASHBOARD
    // =================================
    @GetMapping("/admin-dashboard")
    public String adminDashboard(Model model, HttpSession session) {

        User user = (User) session.getAttribute(SESSION_USER);

        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        model.addAttribute("totalUsers", userRepo.count());
        model.addAttribute("totalPredictions", predRepo.count());

        return "admin-dashboard";
    }

    // =================================
    // ADMIN USERS
    // =================================
    @GetMapping("/admin-users")
    public String adminUsers(Model model, HttpSession session) {

        User user = (User) session.getAttribute(SESSION_USER);

        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        model.addAttribute("users", userRepo.findAll());

        return "admin-users";
    }

    // =================================
    // DELETE USER
    // =================================
    @GetMapping("/delete-user/{id}")
    public String deleteUser(@PathVariable Long id,
                             HttpSession session) {

        User user = (User) session.getAttribute(SESSION_USER);

        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        userRepo.deleteById(id);

        return "redirect:/admin-users";
    }

    // =================================
    // ADMIN ANALYTICS
    // =================================
    @GetMapping("/admin-analytics")
    public String adminAnalytics(Model model, HttpSession session) {

        User user = (User) session.getAttribute(SESSION_USER);

        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        model.addAttribute("totalUsers", userRepo.count());
        model.addAttribute("totalPredictions", predRepo.count());

        return "admin-analytics";
    }

    // =================================
    // ADMIN PREDICTIONS
    // =================================
    @GetMapping("/admin-predictions")
    public String adminPredictions(Model model, HttpSession session) {

        User user = (User) session.getAttribute(SESSION_USER);

        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/login";
        }

        model.addAttribute("predictions", predRepo.findAll());

        return "admin-predictions";
    }

    // =================================
    // LOGOUT
    // =================================
    @GetMapping("/logout")
    public String logout(HttpSession session) {

        session.invalidate();

        return "redirect:/login";
    }
}
