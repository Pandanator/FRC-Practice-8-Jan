package core

import edu.wpi.first.wpilibj.DriverStation
import edu.wpi.first.wpilibj.TimedRobot
import edu.wpi.first.wpilibj.livewindow.LiveWindow

class Robot : TimedRobot() {
    private val container = RobotContainer()

    override fun robotInit() {
        DriverStation.silenceJoystickConnectionWarning(true)
        LiveWindow.disableAllTelemetry()

        super.robotInit()

        container.robotInit()
    }

    override fun robotPeriodic() {
        super.robotPeriodic()
        container.robotPeriodic()
    }

    override fun teleopInit() {
        super.teleopInit()
        container.teleopInit()
    }

    override fun teleopPeriodic() {
        super.teleopPeriodic()
        container.teleopPeriodic()
    }

    override fun teleopExit() {
        super.teleopExit()
        container.teleopExit()
    }

    override fun autonomousInit() {
        super.autonomousInit()
        container.autonomousInit()
    }

    override fun autonomousPeriodic() {
        super.autonomousPeriodic()
        container.autonomousPeriodic()
    }

    override fun autonomousExit() {
        super.autonomousExit()
        container.autonomousExit()
    }

    override fun disabledInit() {
        super.disabledInit()
        container.disabledInit()
    }

    override fun disabledPeriodic() {
        super.disabledPeriodic()
        container.disabledPeriodic()
    }

    override fun disabledExit() {
        super.disabledExit()
        container.disabledExit()
    }
}