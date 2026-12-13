package duckkitchen.logic.cooking;

/** What goes into a soup or beside a fried dish, apart from the fish. */
public enum Ingredient {
    LEMONGRASS("Lemongrass"),
    LIME_LEAF("Lime leaf"),
    MUSHROOM("Mushroom"),
    CHILI("Chili"),
    MORNING_GLORY("Morning glory"),
    CAULIFLOWER("Cauliflower"),
    SHALLOT("Shallot"),
    TOFU("Tofu"),
    WAKAME("Wakame"),
    SCALLION("Scallion"),
    DAIKON("Daikon"),
    CELERY("Celery"),
    GINGER("Ginger"),
    POTATO("Potato"),
    CARROT("Carrot"),
    ONION("Onion"),
    PARSLEY("Parsley"),
    LEEK("Leek"),
    SHIITAKE("Shiitake"),
    NAPA("Napa cabbage"),
    CROWN_DAISY("Crown daisy"),
    GINSENG("Ginseng"),
    GOJI("Goji berries"),
    JUJUBE("Jujube"),
    TOMATO("Tomato"),
    LETTUCE("Lettuce"),
    CABBAGE("Cabbage"),
    CUCUMBER("Cucumber"),
    LEMON("Lemon"),
    PINEAPPLE("Pineapple");

    private final String displayName;

    Ingredient(String displayName) {
        this.displayName = displayName;
    }

    /** @return the English name */
    public String getDisplayName() {
        return displayName;
    }
}
