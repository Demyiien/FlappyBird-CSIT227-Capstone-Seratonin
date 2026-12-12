package flapibirb.controller.decorator;

import flapibirb.controller.BirdInterface;

public class BirdSpriteDecorator extends BirdDecorator {

    public BirdSpriteDecorator(BirdInterface bird, String spritePath, String deadSpritePath) {
        super(bird);
        bird.setSprite(spritePath);
        bird.setDeadSprite(deadSpritePath);
    }
}
