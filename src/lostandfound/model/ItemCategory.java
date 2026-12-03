package lostandfound.model;

public enum ItemCategory {
	
    ELECTRONICS, KEYS, WALLETS_AND_IDS, CLOTHING, BAGS, OTHER;

    @Override
    public String toString() {
        return switch (this) {
            case ELECTRONICS -> "Electronics";
            case KEYS -> "Keys";
            case WALLETS_AND_IDS -> "Wallets & IDs";
            case CLOTHING -> "Clothing";
            case BAGS -> "Bags";
            case OTHER -> "Other";
        };
    }
    
}