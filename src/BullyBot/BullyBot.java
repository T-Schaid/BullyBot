package BullyBot;

import robocode.AdvancedRobot;
import robocode.*;
import robocode.util.Utils;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

public class BullyBot extends AdvancedRobot
{
    // Gegnername -> Distanz (aus Scan)
    private final Map<String, Double> gegner = new HashMap<>();
    /**
     * run: Bully_Bot's default behavior
     */
    double zielAbstand = 80;
    int fightMode = 0;
    int scanMode = 0;
    int[] koordinaten = new int[2];
    public double letzteGegnerRichtung = 0;
    public long letzterScan = -1;
    public String letzterGegner = "";
    int[] battleFieldSize = new int[2];

    public void run() {
        //settings for advanced movement
        setAdjustGunForRobotTurn(true);
        setAdjustRadarForGunTurn(true);
        setAdjustRadarForRobotTurn(true);

        // setColors(Color.red,Color.blue,Color.green); // body,gun,radar
        setBodyColor(Color.pink);
        setGunColor(Color.pink);
        setRadarColor(Color.pink);

        // Robot main loop
        while(true) {
            if (fightMode == 1) {
                //NORMALER KAMP: Radar drehen, bis ein Gegner gefunden wird
                if (getRadarTurnRemaining() == 0) {
                    setTurnRadarRight(360);
                }
                scanMode = 1;
                execute();
            }
            else if (fightMode == 0) {
                //FAHRE AN DIE WAND / ECKENRICHTUNG
                getKoordinaten();
                getBattleFieldSize();
                int zielWinkel = 0;
                if (koordinaten[0] <= (battleFieldSize[0] / 2)) {
                    zielWinkel = 270;
                }
                else if (koordinaten[0] >= (battleFieldSize[0] / 2)) {
                    zielWinkel = 90;
                }
                if (koordinaten[1] <= (battleFieldSize[1] / 2)) {
                    if (zielWinkel == 270) {
                        zielWinkel = 225;
                    }
                    else if (zielWinkel == 90) {
                        zielWinkel = 135;
                    }
                }
                else if (koordinaten[1] >= (battleFieldSize[1] / 2)) {
                    if (zielWinkel == 270) {
                        zielWinkel = 315;
                    }
                    else if (zielWinkel == 90) {
                        zielWinkel = 45;
                    }
                }
                drehZu(zielWinkel);
                setAhead(100);
                execute();
                fightMode = 1;
            }
        }
    }

    public void getKoordinaten(){
        koordinaten[0] = (int) getX();
        koordinaten[1] = (int) getY();
    }

    public void getBattleFieldSize(){
        battleFieldSize[0] = (int) getBattleFieldWidth();
        battleFieldSize[1] = (int) getBattleFieldHeight();
    }

    private void drehZu(double zielWinkel) {
        setTurnRight(Utils.normalRelativeAngleDegrees(zielWinkel - getHeading()));
        while (Math.abs(getTurnRemaining()) > 0.1) {
            execute();
        }
    }

    /**
     * onScannedRobot: What to do when you see another robot
     */
    @Override
    public void onScannedRobot(ScannedRobotEvent e) {
        if (scanMode == 0) {
            //Map befüllen
            gegner.put(e.getName(), e.getDistance());
        }

        double gegnerWinkel = getHeadingRadians()
                + e.getBearingRadians();

        // Radar auf Gegner fixieren
        double radarWinkel = Utils.normalRelativeAngle(
                gegnerWinkel - getRadarHeadingRadians()
        );

        setTurnRadarRightRadians(2 * radarWinkel);

        // Gegner verfolgen und vorausschauend beschießen
        verfolgeGegner(e);
        circularPredictiveTargeting(e);
    }

    /**
     * onHitByBullet: What to do when you're hit by a bullet
     */
    @Override
    public void onHitByBullet(HitByBulletEvent e) {
        setBack(10);
    }

    /**
     * onHitWall: What to do when you hit a wall
     */
    @Override
    public void onHitWall(HitWallEvent e) {
        if (e.getBearing() >= -90 && e.getBearing() <= 90) {
            setBack(50);
        }
        else {
            setAhead(50);
        }
    }

    public void circularPredictiveTargeting(ScannedRobotEvent e) {
        double feuerkraft = Math.min(2.0, getEnergy());
        if (feuerkraft < 0.1) {
            return;
        }
        double kugelGeschwindigkeit = 20 - 3 * feuerkraft;

        // Absolute Richtung zum Gegner
        double gegnerWinkel = getHeadingRadians()
                + e.getBearingRadians();

        // Aktuelle Position des Gegners
        double gegnerX = getX()
                + Math.sin(gegnerWinkel) * e.getDistance();

        double gegnerY = getY()
                + Math.cos(gegnerWinkel) * e.getDistance();

        double richtung = e.getHeadingRadians();
        double geschwindigkeit = e.getVelocity();

        // Drehgeschwindigkeit des Gegners berechnen
        double drehGeschwindigkeit = 0;
        long zeitDifferenz = getTime() - letzterScan;

        if (letzterScan >= 0
                && zeitDifferenz > 0
                && letzterGegner.equals(e.getName())) {

            drehGeschwindigkeit = Utils.normalRelativeAngle(
                    richtung - letzteGegnerRichtung
            ) / zeitDifferenz;
        }

        // Werte für den nächsten Scan speichern
        letzteGegnerRichtung = richtung;
        letzterScan = getTime();
        letzterGegner = e.getName();

        double zukunftX = gegnerX;
        double zukunftY = gegnerY;

        int zeit = 0;

        // Zukünftige Bewegung des Gegners simulieren
        while (zeit < 100 && zeit * kugelGeschwindigkeit <
                Math.hypot(zukunftX - getX(), zukunftY - getY())) {

            zeit++;

            // Richtungsänderung berücksichtigen
            richtung += drehGeschwindigkeit;

            // Neue Position berechnen
            zukunftX += Math.sin(richtung) * geschwindigkeit;
            zukunftY += Math.cos(richtung) * geschwindigkeit;

            // Kollision mit Spielfeldgrenzen begrenzen
            if (zukunftX < 18 || zukunftY < 18
                    || zukunftX > getBattleFieldWidth() - 18
                    || zukunftY > getBattleFieldHeight() - 18) {

                zukunftX = Math.max(18, Math.min(
                        getBattleFieldWidth() - 18, zukunftX));

                zukunftY = Math.max(18, Math.min(
                        getBattleFieldHeight() - 18, zukunftY));
            }
        }

        // Winkel zur zukünftigen Position berechnen
        double zielWinkel = Math.atan2(
                zukunftX - getX(),
                zukunftY - getY()
        );

        double kanonenWinkel = Utils.normalRelativeAngle(
                zielWinkel - getGunHeadingRadians()
        );

        // Kanone ausrichten
        setTurnGunRightRadians(kanonenWinkel);

        // Schießen, sobald die Kanone ausgerichtet ist
        if (Math.abs(kanonenWinkel) < Math.toRadians(2)
                && getGunHeat() == 0) {

            setFire(feuerkraft);
        }
    }

    public void verfolgeGegner(ScannedRobotEvent e) {
        if (fightMode == 1) {
            // Gewünschter Abstand zum Gegner (Klassenfeld nutzen)
            double absWinkel = getHeadingRadians() + e.getBearingRadians();

            // Körper zum Gegner ausrichten
            double drehWinkel = Utils.normalRelativeAngle(
                    absWinkel - getHeadingRadians()
            );

            setTurnRightRadians(drehWinkel);

            // Abstand zum Gegner halten
            if (e.getDistance() > zielAbstand + 10) {
                setMaxVelocity(8);
                setAhead(e.getDistance() - zielAbstand);
            } else if (e.getDistance() < zielAbstand - 10) {
                setBack(zielAbstand - e.getDistance());
            } else {
                setAhead(0);
            }
        }
    }
}