package duckkitchen.logic.customer;

/** The twelve animals that eat at the bar. */
public enum CustomerKind {
    CAT("Cat"),
    CAPYBARA("Capybara"),
    OTTER("Otter"),
    PANDA("Panda"),
    SHIBA("Shiba"),
    RABBIT("Rabbit"),
    PENGUIN("Penguin"),
    FROG("Frog"),
    BEAR("Bear"),
    DUGONG("Dugong"),
    FOX("Fox"),
    HAMSTER("Hamster");

    private final String name;

    CustomerKind(String name) {
        this.name = name;
    }

    /** @return the display name */
    public String getName() {
        return name;
    }
}
