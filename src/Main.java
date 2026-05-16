import processing.core.PApplet;
import processing.core.PImage;

public class Main extends PApplet {

    // first values of everything
    Player player;
    Cactus cactus;
    Cactus cactus2; // second cactus for spawning when speed is low
    PImage[] cactusSprites; // array of cactus images
    boolean gameOver = false; // when collision happens
    int score = 0;
    int bestScore = 0;
    float worldSpeed = 10.0f; // how fast the world moves left, starts at 10 and increases over time
    int spawnCountdownFrames = 20;
    boolean downArrowHeld = false;

    public static void main(String[] args) {
        PApplet.main(Main.class);
    }

    public void settings() {
        size(800, 400);
    }

    public class Player {
        public Player(float x, float startY) {
            this.x = x;
            this.startY = startY;
            this.y = startY; // first position, on the ground
            this.dinoSprite = loadImage("./images/dino.png");
        }
        
        // dino sprite
        
        PImage dinoSprite;
        float x;
        float y;
        float startY;
        float gravity = 0.85f; // how much downward pull is added every frame
        float yVelocity = 0; // current vertical speed
        float jumpStrength = 15; // how strong jump is when started
        boolean isJumping = false;
        boolean isDucking = false;

        public void startJump() {
            // we make yVelocity negative jumpStrength because - is going up
            // in applyGravityAndMove() we then use this yVelocity to move the player up, while gravity slowly reduces it
            yVelocity = -jumpStrength;
            isJumping = true;
        }

        public void applyGravityAndMove() {
            // when yVelocity is negative, the player is moving up
            // when yVelocity is positive, the player is moving down
            yVelocity += gravity; // upward speed decreases by gravity
            y += yVelocity; // move player vertically by current speed

            // never sink below ground
            if (y >= startY) {
                y = startY;
                yVelocity = 0;
                isJumping = false;
            }
        }

        public boolean checkForJump() {
            // Only allow jump if space/mouse is pressed AND player is on the ground (not jumping)
            boolean jumpPressed = (keyPressed && key == ' ') || mousePressed;
            boolean onGround = (y >= startY);
            
            if (jumpPressed && onGround && !isJumping) {
                return true;
            }
            return false;
        }

        public boolean checkForDuck() {
            return downArrowHeld;
        }
        
        public void updateEveryFrame() {
            boolean duckHeld = checkForDuck();

            if (checkForJump() == true) {
                startJump();
            }

            isDucking = duckHeld;
            // if duck is held and player is in the air, increase gravity to fall faster, otherwise normal gravity op
            if (duckHeld && y < startY) {
                gravity = 1.5f;
                jumpStrength = 12.0f; // reduce jump strength when ducking to prevent super high jumps
                yVelocity += 0.5f; // add extra downward speed immediately when ducking in the air for snappier feel
            } else {
                gravity = 0.85f;
                jumpStrength = 15.0f; // reset jump strength when not ducking
            }

            applyGravityAndMove();
        }

        public void display() {
            image(dinoSprite, x, y, 50, 50);
        }
    }



    public class Cactus {
        PImage sprite;
        float x;
        float y;
        float w;
        float h;
        boolean active = false;
        boolean anotherSpawned = false;

        public void spawn() {
            active = true;
            // starts 20 pixels off the right edge of the window
            x = width + 20;

            // pick a random sprite from the array
            int spriteIndex = (int) random(cactusSprites.length); // random index from 0 to length-1
            sprite = cactusSprites[spriteIndex]; 
            

            float scale = random(0.8f, 1.5f); // 75% to 125% of original size

            if (spriteIndex == 0 || spriteIndex == 1) {
                w = 50 * scale;
                h = 60 * scale;
            } else {
                w = 70; // no scaling for wide cactuses, they look weird when scaled
                h = 40 * scale;
            }
            

            // put cactus on same ground as dino feet
            float groundFeetY = player.startY + 50; // player's startY is top of player, add 50 to get feet level
            y = groundFeetY - h;
        }

        // move cactus left and check if it goes off screen
        public void update() {
            if (!active) {
                return;
            }

            x -= worldSpeed;

            // if cactus goes off left edge, deactivate it
            if (x + w < 0) {
                active = false;
            }
        }

        public boolean collidesWithPlayer() {
            if (!active) {
                return false; // check is false
            }

            float px = player.x; // player left edge
            float py = player.y; // player top edge
            // player is a 50x50 square
            float pw = 50; // player width
            float ph = 50; // player height

            boolean overlapX = px < x + w && px + pw > x;
            boolean overlapY = py < y + h && py + ph > y;

            // AND GATE: both must be true for collision to happen
            return overlapX && overlapY;
        }

        public void display() {
            if (active) {
                image(sprite, x, y, w, h);
            }
        }
    }
    
    public void setup() {
        player = new Player(100, 200);
        cactus = new Cactus();
        cactus2 = new Cactus();

        // load cactus sprites into the array
        cactusSprites = new PImage[4];
        cactusSprites[0] = loadImage("./images/cactus.png");
        cactusSprites[1] = loadImage("./images/cactuss.png");
        cactusSprites[2] = loadImage("./images/cactusss.png");
        cactusSprites[3] = loadImage("./images/cactussss.png");

        textSize(20);
    }

    public void resetGame() {
        gameOver = false;
        score = 0;
        worldSpeed = 10.0f;
        player.isDucking = false;
        downArrowHeld = false;
        spawnCountdownFrames = (int) random(10, 90);

        player.y = player.startY;
        player.yVelocity = 0;
        player.isJumping = false;

        cactus.active = false;
        cactus2.active = false;
    }

    // main logic of the game, runs every frame when not game over
    public void updateGameLogic() {
        player.updateEveryFrame();

        // score grows each frame while alive
        score += 1;

        // slowly increase game speed
        worldSpeed += 0.0100f;

        // spawn system: when no cactus is active, wait random time, then spawn
        if (!cactus.active) {
            // countdown decreases by 1 every frame
            spawnCountdownFrames -= 1;
            if (spawnCountdownFrames <= 0) {
                cactus.spawn();

                // reset countdown to a new random value for the next spawn
                spawnCountdownFrames = (int) random(10, 90);
            }
        }

        // spawn a second cactus if speed is low and first one is behind player
        if (!cactus2.active && cactus.active && worldSpeed < 20.0f && cactus.x + cactus.w < player.x) {
            cactus2.spawn();
        }

        // move both cacti and check for collision
        cactus.update();
        cactus2.update();

        if (cactus.collidesWithPlayer() || cactus2.collidesWithPlayer()) {
            gameOver = true;
            if (score > bestScore) {
                bestScore = score;
            }
        }
    }

    public void drawHud() {
        
        fill(0);
        textAlign(RIGHT, TOP);
        // why divide by 6? because score increases by 1 every frame, and there are 60 frames in a second, so dividing by 6 gives us a score that increases by 10 every second, which is more readable
        text("Score: " + (score / 6), width - 20, 15);
        text("Best: " + (bestScore / 6), width - 20, 40);
        // format "%.2f" means 2 decimal places for the speed
        text("Speed: " + String.format("%.2f", worldSpeed), width - 20, 65);
    }

    public void drawGameOverScreen() {
        fill(0, 170);
        rect(0, 0, width, height);

        fill(255);
        textAlign(CENTER, CENTER);
        textSize(34);
        text("GAME OVER", width / 2, height / 2 - 25);

        textSize(18);
        text("Press B to restart", width / 2, height / 2 + 15);
    }

    public boolean restartPressed() {
        return keyPressed && key == 'b';
    }

    // when something is pressed, if its the down arrow, set downArrowHeld to true
    public void keyPressed() {
        if (key == CODED && keyCode == DOWN) {
            downArrowHeld = true;
        }
    }

    // when something is released, if its the down arrow, set downArrowHeld to false
    public void keyReleased() {
        if (key == CODED && keyCode == DOWN) {
            downArrowHeld = false;
        }
    }

    public void draw() {
        background(255);

        // Ground line
        stroke(80);
        // draw a line across the screen at the height of the player's feet
        line(0, player.startY + 50, width, player.startY + 50);

        if (!gameOver) {
            updateGameLogic();
        } else if (restartPressed()) {
            resetGame();
        }

        cactus.display();
        cactus2.display();
        player.display();
        drawHud();

        if (gameOver) {
            drawGameOverScreen();
        }
    }
}