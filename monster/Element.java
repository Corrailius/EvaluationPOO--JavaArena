package monster;

public enum Element {
    FIRE, WATER, GRASS;

    public boolean isStrongAgainst(Element other) {
        switch (this) {
            case FIRE:
                return other == GRASS;
            case WATER:
                return other == FIRE;
            case GRASS:
                return other == WATER;
            default:
                return false;
        }
    }
}
