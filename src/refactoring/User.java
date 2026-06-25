public class User {
    private int points;

    public void addPoints(int loyaltyPoints) {
        points += loyaltyPoints;
    }

    public int getPoints() {
        return points;
    }
}
