# Alarm System

A Java-based desktop alarm system developed using Java Swing and IntelliJ IDEA's GUI Designer. The application provides users with an interactive interface for viewing the current time, configuring alarms, selecting multiple days, choosing a custom ringtone, and controlling active alarms.

The project was developed with **Human-Computer Interaction (HCI)** and **User Experience (UX)** principles in mind, with emphasis on usability, clear feedback, consistency, error prevention, user control, and accessible visual design.

## Table of Contents

- [Project Overview](#project-overview)
- [Features](#features)
- [HCI and UX Design](#hci-and-ux-design)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [Application Interface](#application-interface)
- [How the Alarm Works](#how-the-alarm-works)
- [Installation](#installation)
- [Running the Application](#running-the-application)
- [Using the Application](#using-the-application)
- [Setting an Alarm](#setting-an-alarm)
- [Selecting Multiple Days](#selecting-multiple-days)
- [Customising the Ringtone](#customising-the-ringtone)
- [Stopping an Alarm](#stopping-an-alarm)
- [Time and Date Handling](#time-and-date-handling)
- [Audio Functionality](#audio-functionality)
- [Input Validation](#input-validation)
- [HCI Design Principles](#hci-design-principles)
- [Usability Considerations](#usability-considerations)
- [Colour Scheme](#colour-scheme)
- [Testing](#testing)
- [Limitations](#limitations)
- [Future Improvements](#future-improvements)
- [Project Screenshots](#project-screenshots)
- [Design Rationale](#design-rationale)
- [Academic Purpose](#academic-purpose)
- [Author](#author)
- [License](#license)

---

## Project Overview

The Alarm System is a Java Swing desktop application designed to provide users with a simple way to create and manage a weekly alarm.

The application continuously displays the current time and date and allows the user to configure an alarm using a 24-hour time format. Users can select one or more days from Monday to Sunday, allowing the same alarm to operate on multiple days.

The system also supports custom WAV ringtone files. Users can select a ringtone from their computer, and the selected audio file will play when the alarm is triggered.

The application was designed as an HCI-focused project. Therefore, the interface does not only focus on functionality but also considers how users interact with the system and how easily they can understand, configure, and control an alarm.

---

## Features

### Current Time Display

The application displays the current system time using a 24-hour format and updates automatically every second.

Example:

```text
15:30:25
Tuesday, 25 August 2026
```

### Alarm Configuration

Users can enter an alarm time using the following format:

```text
HH:mm
```

Examples:

```text
06:30
08:45
13:00
18:30
23:15
```

The application validates the entered time before allowing the alarm to be configured.

### Multiple-Day Alarm Selection

Users can select one or multiple days of the week.

For example:

```text
Monday       Selected
Tuesday      Selected
Wednesday    Not selected
Thursday     Not selected
Friday       Selected
Saturday     Not selected
Sunday       Not selected
```

The alarm will therefore trigger at the configured time on Monday, Tuesday, and Friday.

### Alarm Enable and Disable

Users can enable or disable an alarm using the `Enable Alarm` checkbox.

### Custom Ringtone

Users can select a custom `.wav` audio file from their computer.

The selected ringtone is used when the alarm is triggered.

### Continuous Alarm Playback

When a custom ringtone is selected, the application uses Java's audio functionality to continuously play the ringtone until the user stops the alarm.

### Stop Alarm

The `STOP ALARM` button allows the user to stop the currently playing ringtone.

### Status Feedback

The application provides status messages to inform the user about the current state of the alarm.

Examples include:

```text
No alarm set
```

```text
Alarm set for Monday, Tuesday and Friday at 06:30
```

```text
Custom ringtone selected
```

```text
ALARM RINGING!
```

```text
Alarm stopped
```

### Error Handling

The application validates user input and provides feedback when an invalid configuration is detected.

Examples include:

- Invalid time format
- Invalid hour
- Invalid minute
- No day selected
- Invalid ringtone file

---

## HCI and UX Design

The application was designed as an HCI project, with the interface structured around common usability principles.

The main objective was to make the alarm configuration process simple and understandable without requiring users to remember complicated commands or procedures.

The application provides clear visual separation between:

- Current time
- Alarm configuration
- Day selection
- Ringtone configuration
- Alarm controls
- System status

This allows users to quickly identify the function they need.

---

## Technology Stack

| Technology | Purpose |
|---|---|
| Java | Main programming language |
| Java Swing | Graphical User Interface |
| IntelliJ IDEA | Development environment |
| IntelliJ GUI Designer | Drag-and-drop interface development |
| `Calendar` | Current date and time handling |
| `Timer` | Periodic clock and alarm checking |
| `SimpleDateFormat` | Time and date formatting |
| `javax.sound.sampled` | Audio playback |
| `JFileChooser` | Ringtone file selection |
| Git | Version control |
| GitHub | Source code hosting |

---

## Project Structure

A typical project structure is:

```text
AlarmSystem/
│
├── src/
│   └── AlarmSystem.java
│
├── screenshots/
│   ├── alarm-system.png
│   ├── alarm-configuration.png
│   └── alarm-ringing.png
│
├── sounds/
│   └── README.md
│
├── AlarmSystem.form
│
├── README.md
│
└── .gitignore
```

The exact structure may differ depending on the IntelliJ project configuration.

### `AlarmSystem.java`

Contains the application's main Java functionality, including:

- Current time updates
- Alarm configuration
- Alarm validation
- Day selection
- Alarm detection
- Ringtone playback
- Alarm stopping
- Status updates

### `AlarmSystem.form`

Contains the IntelliJ GUI Designer layout used to create the application's drag-and-drop interface.

### `screenshots/`

Contains screenshots demonstrating the application's interface and functionality.

### `sounds/`

Can be used to store or document sample ringtone files. The application can also allow users to select WAV files from their own computer.

---

## Application Interface

The application consists of several main sections.

### Current Time Section

The current time is displayed prominently at the top of the application.

```text
CURRENT TIME

15:30:25

Tuesday, 25 August 2026
```

The large font size improves visibility and allows the user to identify the current time immediately.

### Alarm Configuration Section

The alarm configuration section contains:

- Alarm time input
- Enable Alarm checkbox
- Set Alarm button

Example:

```text
Time: [ 06:30 ]

[ ] Enable Alarm

[ SET ALARM ]
```

### Alarm Days Section

The user can select one or more days:

```text
[ ] Monday
[ ] Tuesday
[ ] Wednesday
[ ] Thursday
[ ] Friday
[ ] Saturday
[ ] Sunday
```

### Ringtone Section

The ringtone section displays the currently selected ringtone and provides a button for selecting a custom audio file.

```text
Ringtone: Default System Beep

[ CHOOSE RINGTONE ]
```

### Alarm Control Section

The stop button provides direct control when the alarm is ringing.

```text
[ STOP ALARM ]
```

### Status Section

The status section communicates the current state of the system.

```text
STATUS: Alarm set for Monday, Tuesday at 06:30
```

---

## How the Alarm Works

The application uses a Java `Timer` to perform two tasks approximately every second:

1. Update the current time displayed on the interface.
2. Check whether the configured alarm should be triggered.

The general process is:

```text
Application starts
        |
        v
Display current time
        |
        v
User enters alarm time
        |
        v
User selects one or more days
        |
        v
User enables alarm
        |
        v
User selects optional ringtone
        |
        v
User selects SET ALARM
        |
        v
System continuously checks:
        |
        +--> Current day
        |
        +--> Current time
        |
        +--> Alarm time
        |
        +--> Alarm enabled
        |
        v
Does everything match?
        |
    +---+---+
    |       |
   No      Yes
    |       |
    |       v
    |   Trigger alarm
    |       |
    |       v
    |   Play ringtone
    |       |
    |       v
    |   User presses
    |   STOP ALARM
    |       |
    |       v
    |   Stop ringtone
    |
    +--> Continue checking
```

---

## Installation

### Requirements

Before running the project, ensure that the following software is installed:

- Java Development Kit (JDK)
- IntelliJ IDEA
- Git, if cloning the repository
- A computer with audio output for testing the ringtone functionality

The application is a Java desktop application and does not require an external database or web server.

---

## Running the Application

### Clone the Repository

Clone the project from GitHub:

```bash
git clone https://github.com/YOUR-USERNAME/YOUR-REPOSITORY.git
```

Navigate into the project directory:

```bash
cd YOUR-REPOSITORY
```

Open the project in IntelliJ IDEA.

### Run Using IntelliJ IDEA

1. Open IntelliJ IDEA.
2. Select `Open`.
3. Select the cloned project.
4. Allow IntelliJ to load the project.
5. Locate the `AlarmSystem` class.
6. Run the `main()` method.

The application window should appear.

---

## Using the Application

### Step 1: View the Current Time

When the application starts, the current system time is displayed automatically.

The clock updates every second.

### Step 2: Enter an Alarm Time

Enter the desired alarm time using the 24-hour format:

```text
06:30
```

The application expects:

```text
HH:mm
```

### Step 3: Select Alarm Days

Select one or more days.

For example:

```text
[✓] Monday
[✓] Tuesday
[ ] Wednesday
[ ] Thursday
[✓] Friday
[ ] Saturday
[ ] Sunday
```

### Step 4: Enable the Alarm

Ensure that:

```text
[✓] Enable Alarm
```

is selected.

### Step 5: Set the Alarm

Click:

```text
[ SET ALARM ]
```

The application validates the configuration and displays a confirmation message.

### Step 6: Wait for the Alarm

When the current day and time match the configured alarm, the alarm will trigger.

### Step 7: Stop the Alarm

Click:

```text
[ STOP ALARM ]
```

to stop the ringtone.

---

## Setting an Alarm

A valid alarm requires three main pieces of information:

```text
Alarm Time
+
At least one selected day
+
Alarm Enabled
```

For example:

```text
Time: 06:30

Monday: ✓
Tuesday: ✓
Wednesday: ✗
Thursday: ✗
Friday: ✓
Saturday: ✗
Sunday: ✗

Enable Alarm: ✓
```

The system will trigger the alarm at 06:30 on Monday, Tuesday, and Friday.

---

## Selecting Multiple Days

The application supports recurring weekly alarms.

For example:

```text
06:30
Monday
Tuesday
Wednesday
Thursday
Friday
```

can be used as a weekday alarm.

Alternatively:

```text
10:00
Saturday
Sunday
```

can be used as a weekend alarm.

This design reduces the amount of configuration required when the same alarm is needed on multiple days.

---

## Customising the Ringtone

Click:

```text
[ CHOOSE RINGTONE ]
```

The application opens a file selection dialog.

Select a WAV file from your computer.

For example:

```text
alarm.wav
morning.wav
school.wav
reminder.wav
```

The selected filename is displayed in the application.

Example:

```text
Ringtone: morning.wav
```

### Supported Format

The current implementation is designed to use:

```text
.wav
```

WAV files provide straightforward compatibility with Java's standard `javax.sound.sampled` audio library.

---

## Stopping an Alarm

When the alarm is ringing, the application provides the:

```text
[ STOP ALARM ]
```

button.

Selecting the button stops the currently playing audio and updates the status.

Example:

```text
STATUS: Alarm stopped
```

---

## Time and Date Handling

The application uses Java's `Calendar` class to obtain the current date and time.

The current time is formatted using:

```text
HH:mm:ss
```

while the alarm comparison uses:

```text
HH:mm
```

The date is displayed using:

```text
EEEE, dd MMMM yyyy
```

For example:

```text
15:30:25

Tuesday, 25 August 2026
```

The `Calendar` day constants are also used to determine whether the current day has been selected.

```java
Calendar.MONDAY
Calendar.TUESDAY
Calendar.WEDNESDAY
Calendar.THURSDAY
Calendar.FRIDAY
Calendar.SATURDAY
Calendar.SUNDAY
```

---

## Audio Functionality

The application uses Java's standard audio API:

```java
javax.sound.sampled
```

The main classes used include:

```java
AudioSystem
AudioInputStream
Clip
```

When a valid ringtone is selected, the audio file is loaded into a `Clip`.

The clip is configured to loop continuously:

```java
alarmClip.loop(Clip.LOOP_CONTINUOUSLY);
```

The ringtone continues until the user selects:

```text
[ STOP ALARM ]
```

This provides direct user control over the alarm.

---

## Input Validation

Input validation is included to prevent invalid alarm configurations.

The application checks that the time follows:

```text
HH:mm
```

Valid examples include:

```text
00:00
06:30
12:45
18:00
23:59
```

Invalid examples include:

```text
25:00
12:75
99:99
6:30
abc
```

The system also prevents the user from setting an alarm when no day has been selected.

This is an example of **error prevention**, an important HCI principle.

---

## HCI Design Principles

### Visibility of System Status

The application continuously displays the current time and date.

The status label also communicates the state of the alarm.

Examples:

```text
No alarm set
```

```text
Alarm set for Monday, Tuesday at 06:30
```

```text
ALARM RINGING!
```

This allows users to understand what the system is currently doing.

### User Control and Freedom

The user controls:

- Alarm time
- Alarm days
- Alarm activation
- Ringtone
- Alarm stopping

The user can stop an active alarm without closing the application.

### Error Prevention

The application prevents common configuration errors by checking:

- Time format
- Valid hour
- Valid minute
- Day selection
- Ringtone format

### Recognition Rather Than Recall

The application uses visible checkboxes for the days of the week rather than requiring users to type day names manually.

Users can immediately see which days have been selected.

### Consistency

The application uses consistent labels and controls throughout the interface.

Examples:

```text
SET ALARM
CHOOSE RINGTONE
STOP ALARM
```

Buttons use action-oriented labels so users understand what will happen when they interact with them.

### Feedback

The application provides confirmation after important actions.

For example, after configuring an alarm:

```text
Alarm successfully set.
```

The status section then displays the configured alarm.

### Simplicity

The interface focuses on the core tasks required for an alarm application.

The user does not need to navigate through multiple screens to configure an alarm.

### Accessibility

The design considers readability through:

- Large current-time display
- Clear labels
- High contrast
- Adequate spacing
- Distinct controls
- Text-based status information

Colour is not used as the only method of communicating system state.

---

## Usability Considerations

The application was designed around several usability goals.

### Learnability

A first-time user should be able to understand the main interface without requiring extensive instructions.

The basic workflow is:

```text
Enter Time
    ↓
Select Days
    ↓
Enable Alarm
    ↓
Set Alarm
```

### Efficiency

The application allows multiple days to be selected simultaneously.

This avoids requiring users to create separate configurations for every day.

### Memorability

The interface uses familiar GUI controls such as:

- Text fields
- Checkboxes
- Buttons
- File selection dialogs

These controls are common across desktop applications.

### Error Recovery

When an invalid input is detected, the application informs the user of the problem and provides instructions for correcting it.

For example:

```text
Please enter a valid time.

Use 24-hour format: HH:mm
Example: 06:30
```

### User Satisfaction

The visual design uses a simple colour palette and clear separation between interface sections to avoid unnecessary visual complexity.

---

## Colour Scheme

The application uses a restrained colour palette.

| Colour | Purpose |
|---|---|
| Dark Blue | Header and primary visual identity |
| Blue | Primary actions |
| Green | Successful/status information |
| Red | Alarm and stop actions |
| White | Content panels |
| Light Grey | Application background |
| Dark Grey | Standard text |

The use of red is restricted to alarm and stopping functionality, while green is used for successful status information.

The application does not rely solely on colour to communicate information.

---

## Testing

The following functionality should be tested before submitting the project.

| Test Case | Expected Result |
|---|---|
| Start application | Current time and date are displayed |
| Wait for clock update | Time updates every second |
| Enter valid time | Time is accepted |
| Enter invalid hour | Error message is displayed |
| Enter invalid minute | Error message is displayed |
| Enter incorrect time format | Error message is displayed |
| Set alarm without selecting a day | System prevents alarm configuration |
| Select one day | Alarm can be configured |
| Select multiple days | Alarm operates on all selected days |
| Disable alarm | Alarm does not trigger |
| Select WAV ringtone | Ringtone is stored for playback |
| Select invalid audio format | Error message is displayed |
| Alarm time matches current time | Alarm is triggered |
| Press Stop Alarm | Ringtone stops |
| Set new alarm | Previous alarm configuration is replaced |

---

## Limitations

### Single Alarm Configuration

The current implementation supports one recurring alarm configuration at a time.

For example:

```text
06:30 - Monday to Friday
```

It does not currently support several independent alarms such as:

```text
06:30 - Monday to Friday
08:00 - Saturday
18:00 - Sunday
```

### WAV Audio

The current implementation is designed primarily for WAV audio files.

Other formats such as MP3 may not work directly with `javax.sound.sampled`.

### Application Must Remain Running

The alarm is checked while the Java application is running.

Closing the application prevents the alarm from being triggered.

### No Persistent Storage

Alarm configurations are not currently stored in a database or configuration file.

Restarting the application requires the alarm to be configured again.

---

## Future Improvements

Future versions could extend the application with additional functionality.

### Multiple Alarms

Allow users to create and manage several independent alarms.

Example:

```text
06:30 | Monday-Friday | Enabled
08:00 | Saturday      | Enabled
18:00 | Sunday        | Disabled
```

### Alarm List

A table could display all configured alarms.

Possible columns:

```text
Time
Days
Ringtone
Status
Actions
```

### Edit and Delete

Users could modify or delete individual alarms.

### Snooze

Add a snooze feature with options such as:

```text
5 minutes
10 minutes
15 minutes
```

### Persistent Storage

Alarm configurations could be stored using:

- JSON
- XML
- SQLite
- MySQL

### Improved Audio Support

A future version could use a dedicated audio library to support additional formats such as MP3.

### Dark Mode

The application could provide both light and dark themes.

### Accessibility Enhancements

Future versions could include:

- Keyboard shortcuts
- Adjustable font sizes
- Screen reader support
- Additional accessibility preferences

### Notification System

The application could display a desktop notification when the alarm is triggered.

### Snooze and Dismiss Controls

Instead of only stopping the alarm, the system could provide:

```text
SNOOZE
DISMISS
```

This would provide additional user control.

---

## Project Screenshots

Screenshots demonstrating the application are stored in the `screenshots` directory.

### Main Interface

![Alarm System Main Interface](screenshots/alarm-system.png)

The main interface displays the current time, alarm configuration controls, day selection, ringtone controls, and system status.

### Alarm Configuration

![Alarm Configuration](screenshots/alarm-configuration.png)

The alarm configuration interface allows the user to enter a time, select multiple days, and enable the alarm.

### Alarm Ringing

![Alarm Ringing](screenshots/alarm-ringing.png)

The alarm interface provides feedback when the configured alarm is triggered and allows the user to stop the ringtone.

> If your screenshots use different filenames, update the image paths above to match the actual files in the `screenshots` directory.

---

## Design Rationale

The application prioritises simplicity and direct interaction.

The current time is placed prominently because it is the primary information users expect from an alarm application. Alarm configuration controls are grouped together, while day selection is separated into its own section to make recurring alarm configuration easier to understand.

The use of checkboxes allows multiple days to be selected simultaneously and makes the current configuration immediately visible.

The status section provides feedback after user actions, reducing uncertainty about whether an alarm has been configured successfully.

The ringtone selection functionality is separated from the alarm time configuration because ringtone selection is an optional customisation rather than a required part of setting an alarm.

The overall design therefore attempts to reduce cognitive load and support quick, predictable interaction.

---

## Academic Purpose

This project demonstrates the application of software development and HCI concepts within a practical Java desktop application.

The project demonstrates:

- Graphical User Interface development
- Drag-and-drop GUI design
- Event-driven programming
- Object-oriented programming
- Java Swing
- Date and time handling
- `Calendar`
- Timer-based processing
- File selection
- Audio processing
- Input validation
- User feedback
- Error prevention
- Usability
- User experience design
- Accessibility considerations

---

## Author

**Thabang Ashley Phahlamohlaka**

BSc Information Technology  
Software Development

This project was developed as part of an academic Human Computer Interaction and User Experience project.

---

## License

This project was developed for educational and academic purposes.

If you intend to reuse, modify, or distribute the project, please provide appropriate attribution to the original author.
