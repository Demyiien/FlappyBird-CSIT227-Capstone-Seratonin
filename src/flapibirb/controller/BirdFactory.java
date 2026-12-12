package flapibirb.controller;

import flapibirb.controller.decorator.BirdGravityDecorator;
import flapibirb.controller.decorator.BirdSpriteDecorator;
import flapibirb.controller.decorator.BirdVelocityDecorator;
import flapibirb.model.Bird;
import flapibirb.model.Point;

public class BirdFactory {

    private BirdFactory() {}

    public static BirdInterface create(BirdType type, BirdSpriteType spriteType, String name, Point startPos, int cellSize) {
        BirdInterface bird = new Bird(name, startPos, cellSize);

        // instantiates decorators for velocity and gravity multipliers
        switch (type) {
            case LIYAHKEET:
                bird = new BirdVelocityDecorator(bird, 1.1);
                bird = new BirdGravityDecorator(bird, 0.9);
                break;
            case TJPARROT:
                bird = new BirdVelocityDecorator(bird, 0.9);
                bird = new BirdGravityDecorator(bird, 1.1);
                break;
            case SPARRHOW:
                bird = new BirdVelocityDecorator(bird, 1.2);
                break;
            case DAMIWREN:
                bird = new BirdGravityDecorator(bird, 0.8);
                break;
            case ZHINTELLA:
                bird = new BirdVelocityDecorator(bird, 1.1);
                bird = new BirdGravityDecorator(bird, 1.1);
                break;
            default:
                break;
        }

        // instantiates decorators for bird sprites
        switch (spriteType) {
            case DEFAULT_SKIN:
                switch (type) {
                    case LIYAHKEET:
                        bird = new BirdSpriteDecorator(
                                bird,
                                "assets/images/birds/liyahkeet.png",
                                "assets/images/birds/dead/liyahkeet.png"
                                );
                        break;
                    case TJPARROT:
                        bird = new BirdSpriteDecorator(
                                bird,
                                "assets/images/birds/tjparrot.png",
                                "assets/images/birds/dead/tjparrot.png"
                        );
                        break;
                    case SPARRHOW:
                        bird = new BirdSpriteDecorator(
                                bird,
                                "assets/images/birds/sparrhow.png",
                                "assets/images/birds/dead/sparrhow.png"
                        );
                        break;
                    case DAMIWREN:
                        bird = new BirdSpriteDecorator(
                                bird,
                                "assets/images/birds/damiwren.png",
                                "assets/images/birds/dead/damiwren.png"
                        );
                        break;
                    case ZHINTELLA:
                        bird = new BirdSpriteDecorator(
                                bird,
                                "assets/images/birds/zhitella.png",
                                "assets/images/birds/zhitella.png"
                        );
                        break;
                    case COOL_AND_NORMAL:
                        bird = new BirdSpriteDecorator(
                                bird,
                                "assets/images/birds/birbie.png",
                                "assets/images/birds/dead/birbie.png"
                        );
                        break;
                    default:
                        break;
                }
                break;
            case JAY_SERATOWL:
                bird = new BirdSpriteDecorator(
                        bird,
                        "assets/images/birds/seratowl.png",
                        "assets/images/birds/dead/seratowl.png"
                );
                break;
            case JUSTIN_BIEBIRB:
                bird = new BirdSpriteDecorator(
                        bird,
                        "assets/images/birds/justin.png",
                        "assets/images/birds/dead/justin.png"
                );
                break;
            default:
                break;
        }

        return bird;
    }
}
