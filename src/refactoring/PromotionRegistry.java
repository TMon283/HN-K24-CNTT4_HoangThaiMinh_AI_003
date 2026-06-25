import java.util.HashMap;
import java.util.Map;

public final class PromotionRegistry {
    private final Map<String, PromotionStrategy> strategies = new HashMap<>();

    public void register(String discountCode, PromotionStrategy strategy) {
        strategies.put(discountCode, strategy);
    }

    public double apply(String discountCode, double total) {
        if (discountCode == null) {
            return total;
        }
        PromotionStrategy strategy = strategies.get(discountCode);
        if (strategy == null) {
            return total;
        }
        return strategy.apply(total);
    }

    public static PromotionRegistry withDefaults() {
        PromotionRegistry registry = new PromotionRegistry();
        registry.register("STUDENT", total -> total * 0.9);
        registry.register("FESTIVAL", total -> total - 40000);
        return registry;
    }
}
