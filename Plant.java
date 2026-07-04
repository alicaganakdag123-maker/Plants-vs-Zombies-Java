public abstract class Plant extends GameObject {
    protected int health;
    protected int cost;

    public Plant(int x, int y, int health, int cost) {
        super(x, y); // GameObject'in constructor'ına x ve y'yi gönderiyoruz
        this.health = health;
        this.cost = cost;
        this.isActive = true;
    }

    public void takeDamage(int damage) {
        this.health -= damage;
        if (this.health <= 0) {
            this.isActive = false; // Canı bittiyse ölür ve sahneden silinir
        }
    }

    public int getCost() { return cost; }
    public int getHealth() { return health; }
}