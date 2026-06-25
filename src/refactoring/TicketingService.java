import java.util.List;

public class TicketingService {

    private final SeatPricingRegistry seatPricing;
    private final PromotionRegistry promotions;
    private final LoyaltyPointsPolicy loyaltyPointsPolicy;
    private final BookingNotifier bookingNotifier;

    public TicketingService() {
        this(
                SeatPricingRegistry.withDefaults(),
                PromotionRegistry.withDefaults(),
                new StandardLoyaltyPointsPolicy(),
                new ConsoleBookingNotifier()
        );
    }

    public TicketingService(
            SeatPricingRegistry seatPricing,
            PromotionRegistry promotions,
            LoyaltyPointsPolicy loyaltyPointsPolicy,
            BookingNotifier bookingNotifier
    ) {
        this.seatPricing = seatPricing;
        this.promotions = promotions;
        this.loyaltyPointsPolicy = loyaltyPointsPolicy;
        this.bookingNotifier = bookingNotifier;
    }

    public Ticket bookTicket(User user, ShowTime show, List<Seat> seats, String discountCode) {
        double total = calculateSeatTotal(show, seats);
        total = applyPromotion(total, discountCode);
        awardLoyaltyPoints(user, total);
        bookingNotifier.notify(user, "Ticket booked!");
        return new Ticket(user, show, seats, total);
    }

    private double calculateSeatTotal(ShowTime show, List<Seat> seats) {
        double total = 0;
        for (Seat seat : seats) {
            total += seatPricing.priceFor(seat.getType(), show);
        }
        return total;
    }

    private double applyPromotion(double total, String discountCode) {
        return promotions.apply(discountCode, total);
    }

    private void awardLoyaltyPoints(User user, double total) {
        int points = loyaltyPointsPolicy.calculatePoints(total);
        user.addPoints(points);
    }
}
