package org.example.model;

/** A product category. Only active categories with a name are shown to customers. */
public class Category {

    private final String id;
    private String name;
    private boolean active;

    public Category(String name) {
        this.id = IdGenerator.newId();
        this.name = Validation.requireText(name, "نام دسته‌بندی نباید خالی باشد.");
        this.active = true;
    }

    public void rename(String newName) {
        this.name = Validation.requireText(newName, "نام دسته‌بندی نباید خالی باشد.");
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public boolean isDisplayable() {
        return active && !name.isBlank();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isActive() {
        return active;
    }
}
