package top.mryan2005.takeoutorderingsystem.Mods;

public class UserInfo {
    private String name;
    private String phone;
    private String email;
    private int coupons;
    private int giftCards;
    private int level;

    // Getters and setters...

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getCoupons() {
        return coupons;
    }

    public void setCoupons(int coupons) {
        this.coupons = coupons;
    }

    public int getGiftCards() {
        return giftCards;
    }

    public void setGiftCards(int giftCards) {
        this.giftCards = giftCards;
    }

}
