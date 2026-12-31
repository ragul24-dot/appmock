package com.findora.app.model;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Represents a classification category for lost and found item reports.
 */
public class Category {

    private String categoryId;
    private String name;
    private String description;
    private String iconName;
    private int itemCount;
    private boolean active;

    public Category() {
        this.categoryId = "";
        this.name = "";
        this.description = "";
        this.iconName = "ic_category";
        this.itemCount = 0;
        this.active = true;
    }

    public Category(String categoryId, String name, String description, String iconName) {
        this(categoryId, name, description, iconName, 0, true);
    }

    public Category(
            String categoryId,
            String name,
            String description,
            String iconName,
            int itemCount,
            boolean active
    ) {
        this.categoryId = categoryId;
        this.name = name;
        this.description = description;
        this.iconName = iconName;
        this.itemCount = itemCount;
        this.active = active;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIconName() {
        return iconName;
    }

    public void setIconName(String iconName) {
        this.iconName = iconName;
    }

    public int getItemCount() {
        return itemCount;
    }

    public void setItemCount(int itemCount) {
        this.itemCount = itemCount;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public static List<Category> getDefaultCategories() {
        return Arrays.asList(
                new Category("cat_electronics", "Electronics", "Phones, laptops, earbuds, chargers", "ic_category"),
                new Category("cat_documents", "ID & Documents", "ID cards, wallets, passports, licenses", "ic_bookmark"),
                new Category("cat_keys", "Keys", "House, bike, car, and locker keys", "ic_lock"),
                new Category("cat_bags", "Bags & Accessories", "Backpacks, watches, glasses, umbrellas", "ic_gallery"),
                new Category("cat_books", "Books & Notes", "Textbooks, notebooks, study folders", "ic_edit"),
                new Category("cat_other", "Other", "Miscellaneous lost or found items", "ic_lost_item")
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Category)) return false;
        Category category = (Category) o;
        return Objects.equals(categoryId, category.categoryId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(categoryId);
    }

    @Override
    public String toString() {
        return name;
    }
}
