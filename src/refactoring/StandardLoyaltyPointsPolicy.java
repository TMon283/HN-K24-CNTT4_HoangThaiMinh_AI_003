public final class StandardLoyaltyPointsPolicy implements LoyaltyPointsPolicy {
    @Override
    public int calculatePoints(double total) {
        return (int) (total / 10000);
    }
}
