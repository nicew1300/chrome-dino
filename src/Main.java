import processing.core.PApplet;
import processing.core.PImage;

public class Main extends PApplet {

    // first values of everything
    Player player;
    Cactus cactus;
    PImage[] cactusSprites; // array of cactus images
    boolean gameOver = false; // when collision happens
    int score = 0;
    int bestScore = 0;
    float worldSpeed = 6;
    int spawnCountdownFrames = 20;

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

        public void startJump() {
            yVelocity = -jumpStrength;
            isJumping = true;
        }

        public void applyGravityAndMove() {
            // when yVelocity is 0 or positive, the player is falling down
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
        
        public void updateEveryFrame() {
            if (checkForJump() == true) {
                startJump();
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

        public void spawn() {
            active = true;
            // starts 20 pixels off the right edge of the window
            x = width + 20;

            // pick a random sprite from the array
            int spriteIndex = (int) random(cactusSprites.length); // random index from 0 to length-1
            sprite = cactusSprites[spriteIndex]; 
            

            float scale = random(0.75f, 1.25f); // 75% to 125% of original size

            if (spriteIndex != 2 && spriteIndex != 3) { 
                w = 35 * scale; // 35 is the original width
                h = 55 * scale; // 55 is the original height
            } else if (spriteIndex == 3) {
                w = 55 * scale;
                h = 35;
            } else {
                w = 45 * scale;
                h = 35;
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
        worldSpeed = 6;
        spawnCountdownFrames = (int) random(1, 90);

        player.y = player.startY;
        player.yVelocity = 0;
        player.isJumping = false;

        cactus.active = false;
    }

    // main logic of the game, runs every frame when not game over
    public void updateGameLogic() {
        player.updateEveryFrame();

        // score grows each frame while alive
        score += 1;

        // slowly increase game speed
        worldSpeed += 0.0150f;

        // spawn system: when no cactus is active, wait random time, then spawn
        if (!cactus.active) {
            // countdown decreases by 1 every frame
            spawnCountdownFrames -= 1;
            if (spawnCountdownFrames <= 0) {
                cactus.spawn();

                // reset countdown to a new random value for the next spawn
                spawnCountdownFrames = (int) random(1, 90);
            }
        }

        // move the cactus and check for collision
        cactus.update();

        if (cactus.collidesWithPlayer()) {
            gameOver = true;
            if (score > bestScore) {
                bestScore = score;
            }
        }
    }

    public void drawHud() {
        
        fill(0);
        textAlign(RIGHT, TOP);
        text("Score: " + (score / 6), width - 20, 15);
        text("Best: " + (bestScore / 6), width - 20, 40);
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
        player.display();
        drawHud();

        if (gameOver) {
            drawGameOverScreen();
        }
    }
}