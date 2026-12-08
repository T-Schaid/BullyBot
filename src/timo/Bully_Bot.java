package timo;

import robocode.AdvancedRobot;
import robocode.*;
import java.awt.Color;

public class Bully_Bot extends AdvancedRobot
{
    /**
     * run: Bully_Bot's default behavior
     */
    int fightMode = 0;
    int[] koordinaten = new int[2];
    public void run() {
        // Initialization of the robot should be put here

        // After trying out your robot, try uncommenting the import at the top,
        // and the next line:

        // setColors(Color.red,Color.blue,Color.green); // body,gun,radar
        setBodyColor(Color.pink);
        setGunColor(Color.pink);
        setRadarColor(Color.pink);



        // Robot main loop
        while(true) {

            if (fightMode == 1) {
                //NORMALER KAMPF
                ahead(100);
                turnGunRight(360);
                back(100);
                turnGunRight(360);
            }
            else if (fightMode == 0) {
                //FAHRE AN DIE WAND
                getKoordinaten();

            }
        }
    }

    public void getKoordinaten(){
        koordinaten[0] = (int) getX();
        koordinaten[1] = (int) getY();
    }

    /**
     * onScannedRobot: What to do when you see another robot
     */
    public void onScannedRobot(ScannedRobotEvent e) {
        // Replace the next line with any behavior you would like
        fire(1);
    }

    /**
     * onHitByBullet: What to do when you're hit by a bullet
     */
    public void onHitByBullet(HitByBulletEvent e) {
        // Replace the next line with any behavior you would like
        back(10);
    }

    /**
     * onHitWall: What to do when you hit a wall
     */
    public void onHitWall(HitWallEvent e) {
        // Replace the next line with any behavior you would like
        back(20);
    }
}