package ss07.javaweb.it210_ss07_05.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ss07.javaweb.it210_ss07_05.model.Food;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Controller
public class FoodController {
    private static final List<Food> FOOD_STORE = new ArrayList<>();

    private static final String[] CATEGORIES = {"Khai vị", "Món chính", "Đồ uống"};

    private static final String UPLOAD_DIR = "C:/RikkeiFood_Temp/";
    private static final long MAX_FILE_BYTES = 2L * 1024 * 1024; // 2MB

    @GetMapping("/foods/new")
    public String newFoodForm(Model model) {
        model.addAttribute("categories", CATEGORIES);
        return "food_form";
    }

    @PostMapping("/foods")
    public String createFood(
            @RequestParam("name") String name,
            @RequestParam("category") String category,
            @RequestParam("price") double price,
            @RequestParam("image") MultipartFile file,
            RedirectAttributes redirectAttributes,
            Model model
    ) {
        if (file == null || file.isEmpty()) {
            model.addAttribute("error", "Vui lòng đính kèm ảnh.");
            return "food_form";
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            model.addAttribute("error", "Chỉ chấp nhận file ảnh (jpg, png, jpeg).");
            return "food_form";
        }

        String originalFilename = file.getOriginalFilename();
        String lower = originalFilename == null ? "" : originalFilename.toLowerCase();
        if (!(lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png"))) {
            model.addAttribute("error", "Định dạng file không hợp lệ. Chỉ jpg, jpeg, png.");
            return "food_form";
        }

        if (price < 0) {
            model.addAttribute("error", "Giá phải lớn hơn hoặc bằng 0.");
            return "food_form";
        }
        if (file.getSize() > MAX_FILE_BYTES) {
            model.addAttribute("error", "Kích thước ảnh phải <= 2MB.");
            return "food_form";
        }

        File uploadDir = new File(UPLOAD_DIR);
        if (!uploadDir.exists()) {
            boolean created = uploadDir.mkdirs();
            if (!created) {
                model.addAttribute("error", "Không thể tạo thư mục lưu file trên server.");
                return "food_form";
            }
        }

        String safeName = System.currentTimeMillis() + "_" + originalFilename.replaceAll("\\s+", "_");
        File serverFile = new File(UPLOAD_DIR, safeName);
        try {
            file.transferTo(serverFile);
        } catch (IOException e) {
            model.addAttribute("error", "Lỗi khi lưu file: " + e.getMessage());
            return "food_form";
        }

        String imageUrlPath = "/uploads/" + safeName;
        Food food = new Food(name, category, price, imageUrlPath);
        synchronized (FOOD_STORE) {
            FOOD_STORE.add(food);
        }

        int currentIndex = FOOD_STORE.size() - 1;

        System.out.println("Added food: " + food);
        System.out.println("Total foods: " + FOOD_STORE.size());

        redirectAttributes.addFlashAttribute("success", "Thêm món thành công.");
        return "redirect:/foods/detail?id=" + currentIndex;
    }

    @GetMapping("/foods/detail")
    public String foodDetail(@RequestParam("id") int id, Model model) {
        if (id < 0 || id >= FOOD_STORE.size()) {
            return "redirect:/foods";
        }
        Food food = FOOD_STORE.get(id);
        model.addAttribute("food", food);
        model.addAttribute("physicalPath", UPLOAD_DIR + food.getImagePath().replace("/uploads/", ""));
        return "food_detail";
    }

    @GetMapping("/foods")
    public String listFoods(Model model){
        model.addAttribute("foods", FOOD_STORE);
        return "food_list";
    }
}
