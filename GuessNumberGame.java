import java.util.Random;

int secretNumber;
String input = "";
String message = "";
int attempts = 5;
float bgOffset = 0;
float faceX, faceY;
float moodLevel = 1.0;
float targetMood = 1.0;

enum GameState {
  START, PLAYING, WIN, LOSE
}
GameState state = GameState.START;

void setup() {
  size(800, 600);
  smooth();
  textAlign(CENTER, CENTER);
  faceX = width/2;
  faceY = 150;
  generateNumber();
}

void draw() {
  drawAnimatedBackground();

  moodLevel += (targetMood - moodLevel) * 0.05;
  drawCharacter();

  switch (state) {
    case START:
      drawStartScreen();
      break;
    case PLAYING:
      drawGameScreen();
      break;
    case WIN:
      drawWinScreen();
      break;
    case LOSE:
      drawLoseScreen();
      break;
  }
}

void drawAnimatedBackground() {
  bgOffset += 0.5;
  background(20, 30, 50);

  for (int i = 0; i < width; i += 40) {
    stroke(40, 80, 120);
    strokeWeight(2);
    line(i + bgOffset % 40, 0, i + bgOffset % 40, height);
  }

  noFill();
  stroke(60, 100, 150, 80);
  strokeWeight(2);
  for (int i = 0; i < 5; i++) {
    ellipse(width/2, height/2, 200 + i*100, 200 + i*100);
  }
}

void drawCharacter() {
  float angle = atan2(mouseY - faceY, mouseX - faceX);

  fill(255, 200, 100);
  stroke(200, 150, 50);
  strokeWeight(3);
  ellipse(faceX, faceY, 200, 220);

  fill(255, 150, 120, 150);
  noStroke();
  ellipse(faceX - 80, faceY + 20, 50, 40);
  ellipse(faceX + 80, faceY + 20, 50, 40);

  float ex = cos(angle) * 18;
  float ey = sin(angle) * 18;

  drawEye(faceX - 50, faceY - 40, ex, ey);
  drawEye(faceX + 50, faceY - 40, ex, ey);

  fill(255, 180, 100);
  triangle(faceX - 12, faceY + 5, faceX + 12, faceY + 5, faceX, faceY + 28);

  drawMouth();
}

void drawEye(float x, float y, float ex, float ey) {
  fill(255);
  stroke(150, 100, 60);
  strokeWeight(3);
  ellipse(x, y, 70, 80);

  fill(220, 240, 255);
  noStroke();
  ellipse(x + ex * 0.3, y + ey * 0.3, 45, 55);

  fill(40, 60, 100);
  ellipse(x + ex, y + ey, 28, 40);

  fill(255, 255, 255, 200);
  ellipse(x + ex + 10, y + ey - 12, 12, 15);
}

void drawMouth() {
  noFill();
  stroke(150, 80, 60);
  strokeWeight(4);

  if (moodLevel > 0.6) {
    arc(faceX, faceY + 50, 70 * moodLevel, 40, 0, PI);
  } else if (moodLevel > 0.2) {
    line(faceX - 35, faceY + 50, faceX + 35, faceY + 50);
  } else {
    arc(faceX, faceY + 65, 70 * (1 - moodLevel), 35, PI, TWO_PI);
  }
}

void generateNumber() {
  secretNumber = int(random(1, 11));
  attempts = 5;
  input = "";
  message = "";
  moodLevel = 1;
  targetMood = 1;
}

void drawStartScreen() {
  targetMood = 1;
  fill(255);
  textSize(48);
  text("Guess The Number", width/2, 380);
  textSize(20);
  text("Pick a number between 1 and 10", width/2, 430);
  drawButton(width/2, 510, 220, 65, "START GAME");
}

void drawGameScreen() {
  fill(255);
  textSize(24);
  text("Guess a number between 1 and 10", width/2, 320);
  drawInputBox();
  drawButton(width/2, 450, 180, 50, "GUESS");
  drawAttempts();
  drawMessage();
}

void drawInputBox() {
  fill(255);
  stroke(100, 200, 255);
  strokeWeight(3);
  rectMode(CENTER);
  rect(width/2, 370, 250, 60, 15);
  fill(0);
  textSize(32);
  text(input, width/2, 360);
}

void drawAttempts() {
  fill(255);
  textSize(14);
  text("Attempts left:", 100, 520);
  for (int i = 0; i < attempts; i++) {
    fill(0, 220, 255);
    ellipse(250 + i * 40, 520, 30, 30);
  }
}

void drawMessage() {
  if (message.equals("")) return;
  fill(255);
  textSize(20);
  text(message, width/2, 470);
}

void drawWinScreen() {
  targetMood = 1;
  fill(0, 255, 150);
  textSize(56);
  text("YOU WIN!", width/2, 380);
  textSize(20);
  text("Click to play again", width/2, 480);
}

void drawLoseScreen() {
  targetMood = 0;
  fill(255, 100, 100);
  textSize(48);
  text("GAME OVER", width/2, 360);
  textSize(22);
  text("The number was: " + secretNumber, width/2, 430);
  text("Click to try again", width/2, 490);
}

void drawButton(float x, float y, float w, float h, String label) {
  boolean hover = mouseX > x - w/2 && mouseX < x + w/2 &&
                  mouseY > y - h/2 && mouseY < y + h/2;
  fill(hover ? color(255, 200, 0) : color(200, 180, 150));
  rectMode(CENTER);
  rect(x, y, w, h, 15);
  fill(0);
  textSize(20);
  text(label, x, y);
}

void mousePressed() {
  if (state == GameState.START) state = GameState.PLAYING;
  else if (state == GameState.WIN || state == GameState.LOSE) {
    generateNumber();
    state = GameState.PLAYING;
  } else if (state == GameState.PLAYING &&
             mouseX > width/2 - 80 && mouseX < width/2 + 80 &&
             mouseY > 385 && mouseY < 435) {
    checkGuess();
  }
}

void keyPressed() {
  if (state != GameState.PLAYING) return;

  if (key >= '0' && key <= '9' && input.length() < 2) input += key;
  else if (keyCode == BACKSPACE && input.length() > 0)
    input = input.substring(0, input.length() - 1);
  else if (keyCode == ENTER || keyCode == RETURN)
    checkGuess();
}

void checkGuess() {
  if (input.equals("")) return;

  int guess = int(input);
  if (guess < 1 || guess > 10) {
    message = "Choose a number between 1 and 10";
    input = "";
    return;
  }

  attempts--;
  targetMood = attempts / 5.0;

  if (guess == secretNumber) state = GameState.WIN;
  else if (attempts == 0) state = GameState.LOSE;
  else message = guess < secretNumber ? "Try higher" : "Try lower";

  input = "";
}