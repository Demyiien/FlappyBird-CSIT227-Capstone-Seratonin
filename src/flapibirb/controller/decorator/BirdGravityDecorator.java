package flapibirb.controller.decorator;

import flapibirb.controller.BirdInterface;

// >1 = falls faster, <1 = lighter

public class BirdGravityDecorator extends BirdDecorator {

    private final double multiplier;

    public BirdGravityDecorator(BirdInterface bird, double multiplier) {
        super(bird);
        this.multiplier = multiplier;
    }

    @Override
    public void updatePhysics(int totalRows) {
        if (bird.isAlive()) {
            // changes the variable value of velocity, then calls updatePhysics which makes use of
            // the velocity variable and controls the gravity
            bird.setVelocity(bird.getVelocity() + bird.getGravity() * (multiplier - 1.0));
        }
        bird.updatePhysics(totalRows);
    }
}