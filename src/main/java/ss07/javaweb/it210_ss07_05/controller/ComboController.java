package ss07.javaweb.it210_ss07_05.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import ss07.javaweb.it210_ss07_05.model.Combo;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Controller
public class ComboController {

    private static List<Combo> comboList = new ArrayList<>();

    // Some sample foods to choose from
    private List<String> availableFoods = List.of("Phở", "Bún chả", "Bánh mì", "Gỏi cuốn", "Cơm tấm");

    @GetMapping("/combo/new")
    public String showComboForm(Model model) {
        model.addAttribute("combo", new Combo());
        model.addAttribute("availableFoods", availableFoods);
        return "combo_form";
    }

    @PostMapping("/combo/save")
    public String saveCombo(@ModelAttribute("combo") Combo combo, Model model) {

        if (combo.getItemList() == null || combo.getItemList().size() < 2) {
            model.addAttribute("error", "Combo phải có ít nhất 2 món.");
            model.addAttribute("availableFoods", availableFoods);
            return "combo_form";
        }

        if (combo.getBanner() != null && !combo.getBanner().isEmpty()) {
            String originalFilename = combo.getBanner().getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String fileName = UUID.randomUUID().toString() + extension;
            String uploadDir = "C:/RikkeiFood_Temp/";
            try {
                combo.getBanner().transferTo(new File(uploadDir + fileName));
                combo.setBannerUrl(fileName); // Save relative URL to the static resource mapping
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        comboList.add(combo);

        // Print to console
        System.out.println("New Combo saved: " + combo.toJson());

        model.addAttribute("combo", combo);
        return "combo_success";
    }

    @GetMapping("/combo")
    public String listCombos(Model model) {
        model.addAttribute("comboList", comboList);
        return "combo_list";
    }
}
