package flapibirb.controller.decorator;

import flapibirb.controller.BirdInterface;

// >1 = higher jumps, <1 = weaker jumps

public class BirdVelocityDecorator extends BirdDecorator {

    private final double multiplier;

    public BirdVelocityDecorator(BirdInterface bird, double multiplier) {
        super(bird);
        this.multiplier = multiplier;
    }

    @Override
    public boolean jump() {
        boolean jumped = bird.jump();
        if (jumped) { // checks if jump happened
            bird.setVelocity(bird.getVelocity() * multiplier);
        }
        return jumped;
    }
}
