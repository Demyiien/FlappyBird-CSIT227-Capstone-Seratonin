package flapibirb.controller;

import flapibirb.controller.decorator.BirdGravityDecorator;
import flapibirb.controller.decorator.BirdSpriteDecorator;
import flapibirb.controller.decorator.BirdVelocityDecorator;
import flapibirb.model.Bird;
import flapibirb.model.Point;

public class BirdFactory {

    private BirdFactory() {}

    public static BirdInterface create(BirdType type, String name, Point startPos, int cellSize) {
        BirdInterface bird = new Bird(name, startPos, cellSize);

        switch (type) {
            case LIYAHKEET:
                bird = new BirdVelocityDecorator(bird, 1.1);
                bird = new BirdGravityDecorator(bird, 0.9);
                bird = new BirdSpriteDecorator(bird, "assets/images/birds/liyahkeet.png");
                break;
            case TJPARROT:
                bird = new BirdVelocityDecorator(bird, 0.9);
                bird = new BirdGravityDecorator(bird, 1.1);
                bird = new BirdSpriteDecorator(bird, "assets/images/birds/tjparrot.png");
                break;
            case SPARRHOW:
                bird = new BirdVelocityDecorator(bird, 1.2);
                bird = new BirdSpriteDecorator(bird, "assets/images/birds/sparrhow.png");
                break;
            case DAMIWREN:
                bird = new BirdGravityDecorator(bird, 0.8);
                bird = new BirdSpriteDecorator(bird, "assets/images/birds/damiwren.png");
                break;
            case ZHINTELLA:
                bird = new BirdVelocityDecorator(bird, 1.1);
                bird = new BirdGravityDecorator(bird, 1.1);
                bird = new BirdSpriteDecorator(bird, "assets/images/birds/zhitella.png");
                break;
            case COOL_AND_NORMAL:
                bird = new BirdSpriteDecorator(bird, "assets/images/birds/birbie.png");
                break;
            case JAY_SERATOWL:
                bird = new BirdSpriteDecorator(bird, "assets/images/birds/seratowl.png");
                break;
            case JUSTIN_BIEBIRB:
                bird = new BirdSpriteDecorator(bird, "assets/images/birds/justin.png");
                break;
            default:
                break;
        }

        return bird;
    }
}
