package duckkitchen.logic.game;

import duckkitchen.logic.cooking.Dish;
import duckkitchen.logic.cooking.Recipe;
import duckkitchen.logic.customer.Bar;
import duckkitchen.logic.customer.Customer;
import duckkitchen.logic.customer.ServeLog;
import duckkitchen.logic.fishing.Catch;
import duckkitchen.logic.fishing.Chest;
import duckkitchen.logic.fishing.Gear;
import duckkitchen.logic.fishing.Upgrade;
import duckkitchen.logic.fishing.Weather;
import duckkitchen.logic.prep.PreparedFish;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Stream;

/** Everything the player owns, and the rules that move food from the bag to the customer. */
public class GameState {

    private final GameClock clock = new GameClock();
    private final Bar bar;
    private final Gear gear = new Gear();
    private final Storage<Catch> bag = new Storage<>((int) gear.value(Upgrade.BOX));
    private final Storage<PreparedFish> preparedFish = new Storage<>((int) gear.value(Upgrade.BOX));
    private final Storage<Dish> dishes = new Storage<>(3);
    private final Weather weather;
    private final FishLog fishLog = new FishLog();
    private final ServeLog serveLog = new ServeLog();
    private int money;
    private String shopName = "";


    public GameState(Random random) { //random weather bar เป้นค่าเริ่มต้น
        this.bar = new Bar(3, random, gear);
        bar.setStock(() -> Stream.concat(getBag().getItems().stream().map(Catch::species),
                getPreparedFish().getItems().stream().map(PreparedFish::species)).toList());
        this.weather = new Weather(random);
    }


    public String getShopName() {
        return shopName;
    }


    public void setShopName(String shopName) {
        this.shopName = shopName;
    }


    public void restore(int money, double elapsedSeconds) {
        this.money = money;
        clock.advance(elapsedSeconds);
        update(0);
    }

    public void update(double seconds) { // โลกขยับเองแม้ผู้เล่นไม่ได้ทำอะไร
        clock.advance(seconds);
        weather.update(clock.getElapsedSeconds());
        bar.update(clock.getElapsedSeconds(), weather.isRaining());
        clearUnwantedPlates();
    }

    public Optional<PreparedFish> fishFor(Recipe recipe) {
        return preparedFish.getItems().stream()
                .filter(fish -> fish.species() == recipe.species())
                .findFirst();
    }

    public List<Integer> pendingSeats() { //ออเดอร์
        List<Dish> spare = new ArrayList<>(dishes.getItems());
        List<Integer> pending = new ArrayList<>();
        for (int seat = 0; seat < bar.getSeatCount(); seat++) {
            Customer customer = bar.getCustomer(seat);
            if (customer == null || !customer.order().isAccepted()) {
                continue;
            }
            Optional<Dish> plate = spare.stream()
                    .filter(dish -> dish.recipe().equals(customer.order().getRecipe()))
                    .findFirst();
            if (plate.isPresent()) {
                spare.remove(plate.get());
            } else {
                pending.add(seat);
            }
        }
        pending.sort(Comparator.comparingDouble(
                seat -> bar.getCustomer(seat).order().getAcceptedAt()));
        return pending;
    }

    public void cook(Recipe recipe, int cookStars) //ทำอาหาร หาปลาที่เตรียมแล้วที่ตรงกับสูตร เอาออก คิดเงิน
            throws MissingFishException, StorageFullException {
        PreparedFish fish =
                fishFor(recipe).orElseThrow(() -> new MissingFishException(recipe.name()));
        double worth = recipe.price() * fish.priceFactor()
                * recipe.method().starFactor(fish.stars(), cookStars);
        dishes.add(new Dish(recipe, cookStars == 3 && fish.perfect(), (int) Math.round(worth),
                cookStars));
        preparedFish.remove(fish);
    }


    private void clearUnwantedPlates() {
        for (Dish dish : List.copyOf(dishes.getItems())) {
            boolean wanted = false;
            for (int seat = 0; seat < bar.getSeatCount(); seat++) {
                Customer customer = bar.getCustomer(seat);
                wanted |= customer != null && customer.order().getRecipe().equals(dish.recipe());
            }
            if (!wanted) {
                dishes.remove(dish);
            }
        }
    }

    public Optional<Dish> dishFor(int seat) {
        Customer customer = bar.getCustomer(seat);
        if (customer == null) {
            return Optional.empty();
        }
        return dishes.getItems().stream()
                .filter(dish -> dish.recipe().equals(customer.order().getRecipe()))
                .findFirst();
    }


    public int serve(int seat) {//หาจานที่ลูกค้าสั่งไปเสริฟ
        Customer customer = bar.getCustomer(seat);
        Optional<Dish> dish = dishFor(seat);
        if (dish.isEmpty() || !customer.order().isAccepted()) {
            return 0;
        }
        int paid = dish.get().value();
        money += paid;
        serveLog.record(customer.kind(), customer.look(), customer.order().getRecipe(), paid,
                dish.get().stars());
        dishes.remove(dish.get());
        bar.leave(seat);
        return paid;
    }


    public void collect(Chest.Prize prize) {
        money += prize.money();
    } //ได้เงินจากหีบ

    public boolean buy(Upgrade upgrade) { // upgrade
        if (gear.isMax(upgrade) || money < upgrade.price(gear.level(upgrade))) {
            return false;
        }
        money -= upgrade.price(gear.level(upgrade));
        gear.raise(upgrade);
        fitBox();
        return true;
    }

    public void loadGear(String text) {
        gear.load(text);
        fitBox();
    }

    private void fitBox() { // setcap จาก gear
        bag.setCapacity((int) gear.value(Upgrade.BOX));
        preparedFish.setCapacity((int) gear.value(Upgrade.BOX));
        bar.setSeatCount((int) gear.value(Upgrade.SEATS));
    }


    // getter
    /** @return the kit the player has */
    public Gear getGear() {
        return gear;
    }

    /** @return what has been caught so far */
    public FishLog getFishLog() {
        return fishLog;
    }

    /** @return who has been served and what has been sold */
    public ServeLog getServeLog() {
        return serveLog;
    }

    /** @return the weather */
    public Weather getWeather() {
        return weather;
    }

    /** @return the game clock */
    public GameClock getClock() {
        return clock;
    }

    /** @return the counter with its customers */
    public Bar getBar() {
        return bar;
    }

    /** @return caught fish that still have scales */
    public Storage<Catch> getBag() {
        return bag;
    }

    /** @return scaled fish ready to cook */
    public Storage<PreparedFish> getPreparedFish() {
        return preparedFish;
    }

    /** @return plates ready to serve */
    public Storage<Dish> getDishes() {
        return dishes;
    }

    /** @return money earned so far */
    public int getMoney() {
        return money;
    }
}
