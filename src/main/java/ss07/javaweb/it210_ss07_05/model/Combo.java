package ss07.javaweb.it210_ss07_05.model;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public class Combo {
    private String name;
    private List<String> itemList;
    private MultipartFile banner;
    private String bannerUrl;

    public Combo() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getItemList() {
        return itemList;
    }

    public void setItemList(List<String> itemList) {
        this.itemList = itemList;
    }

    public MultipartFile getBanner() {
        return banner;
    }

    public void setBanner(MultipartFile banner) {
        this.banner = banner;
    }

    public String getBannerUrl() {
        return bannerUrl;
    }

    public void setBannerUrl(String bannerUrl) {
        this.bannerUrl = bannerUrl;
    }

    // A simple method to return JSON-like string if Jackson is not available
    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"name\":\"").append(name != null ? name : "").append("\",");
        sb.append("\"bannerUrl\":\"").append(bannerUrl != null ? bannerUrl : "").append("\",");
        sb.append("\"itemList\":[");
        if (itemList != null && !itemList.isEmpty()) {
            for (int i = 0; i < itemList.size(); i++) {
                sb.append("\"").append(itemList.get(i)).append("\"");
                if (i < itemList.size() - 1) sb.append(",");
            }
        }
        sb.append("]");
        sb.append("}");
        return sb.toString();
    }
}
