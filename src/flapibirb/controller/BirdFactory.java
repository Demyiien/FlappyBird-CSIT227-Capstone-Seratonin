package flapibirb.controller;

import flapibirb.controller.decorator.*;
import flapibirb.model.Bird;
import flapibirb.model.Point;

public class BirdFactory {

    // where the values are actually modified
    // since we're operating on a multiplier system, 1 = no change

    private BirdFactory() {}

    public static BirdInterface create(BirdType type, String name, Point startPos, int cellSize) {
        BirdInterface bird = new Bird(name, startPos, cellSize);

        switch (type) {
            case JOSH:   // slightly heavier
                bird = new BirdGravityDecorator(bird, 1.5);
                break;
            case TJ:  // lighter
                bird = new BirdGravityDecorator(bird, 0.6);
                bird = new BirdSpriteDecorator(bird, "assets/images/tjParrot.png");
                break;
            case DOM:  // higher jumps, slightly heavy
                bird = new BirdVelocityDecorator(bird, 1.25);
                bird = new BirdGravityDecorator(bird, 1.25);
                break;
            case TRIN:  // higher jumps
                bird = new BirdVelocityDecorator(bird, 1.3);
                break;
            case ALLIYAH:
            default:
                bird = new BirdSpriteDecorator(bird, "assets/images/liyahBird.png");
                break; // normal flappy bird
        }
        return bird;
    }
}