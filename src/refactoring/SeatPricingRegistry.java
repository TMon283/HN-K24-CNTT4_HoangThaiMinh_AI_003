import java.util.HashMap;
import java.util.Map;
import java.util.function.ToDoubleFunction;

public final class SeatPricingRegistry {
    private final Map<String, ToDoubleFunction<ShowTime>> pricers = new HashMap<>();
    private ToDoubleFunction<ShowTime> defaultPricer = ShowTime::getBasePrice;

    public void register(String seatType, ToDoubleFunction<ShowTime> priceCalculator) {
        pricers.put(seatType, priceCalculator);
    }

    public void setDefaultPricer(ToDoubleFunction<ShowTime> defaultPricer) {
        this.defaultPricer = defaultPricer;
    }

    public double priceFor(String seatType, ShowTime show) {
        ToDoubleFunction<ShowTime> pricer = pricers.getOrDefault(seatType, defaultPricer);
        return pricer.applyAsDouble(show);
    }

    public static SeatPricingRegistry withDefaults() {
        SeatPricingRegistry registry = new SeatPricingRegistry();
        registry.register("VIP", show -> show.getBasePrice() + 20000);
        registry.register("SWEETBOX", show -> show.getBasePrice() + 50000);
        return registry;
    }
}
