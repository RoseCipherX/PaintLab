# PaintLab

### Learn. Mix. Create.

**Developer:** Kadeshia Rose  
**GitHub:** RoseCipherX  
**University:** Saint Leo University  
**Course:** COM 437  
**Instructor:** Professor Ray Moore  
**Version:** 1.0.0  
**Date:** December 2026

---

## Project Overview

PaintLab is an interactive Android educational application designed to help aspiring and experienced artists develop their traditional painting skills. The application provides personalized painting lessons, interactive color theory education, and a virtual paint-mixing laboratory.

Unlike digital drawing applications, PaintLab encourages users to apply their knowledge to physical painting surfaces using traditional art materials.

## Project Objectives

- Make painting education accessible to artists of different experience levels.
- Provide structured and illustrated painting lessons.
- Help users understand color relationships and painting techniques.
- Allow users to experiment with color combinations before mixing physical paint.
- Track individual learning progress.
- Provide an educational experience without requiring an internet connection.

## Target Audience

PaintLab is designed for:

- Beginner artists learning painting fundamentals.
- Intermediate artists developing their techniques.
- Advanced artists refining their existing skills.
- Art students and independent learners.
- Individuals interested in traditional painting.

## Application Features

### Personalized Painting Studio

Users select their experience level and preferred painting medium to customize their learning experience.

Available experience levels:

- Beginner
- Intermediate
- Advanced

Painting media include acrylic, oil, and watercolor.

### Painting Lessons

PaintLab provides educational lessons based on the user's selected experience level and painting medium.

Lesson topics include:

- Essential painting supplies
- Basic brush techniques
- Light and shadow
- Creating textures
- Atmospheric perspective
- Realism and detail
- Medium-specific painting techniques

Selected lessons include educational illustrations and step-by-step instructions.

### Interactive Color Theory

The application contains an interactive twelve-color wheel that allows users to select colors and identify their classifications and complementary colors.

Additional topics include:

- Primary colors
- Secondary colors
- Tertiary colors
- Complementary colors
- Analogous colors
- Warm and cool colors
- Tints, shades, and tones

### Mixing Lab

The Mixing Lab allows users to select two colors and preview an approximate resulting color.

Example combinations:

| First Color | Second Color | Result |
|---|---|---|
| Red | Yellow | Orange |
| Yellow | Blue | Green |
| Blue | Red | Violet |
| Red | White | Lighter tint |
| White | Black | Gray |

The Mixing Lab is an educational simulation. Actual paint mixtures may vary depending on pigment composition, proportions, and painting medium.

### Learning Progress

Users can mark individual lessons as complete. Progress is stored locally and remains available after restarting the application.

### Sensor Integration

PaintLab uses the Android accelerometer to detect shaking movements and reset the Mixing Lab.

A manual reset button is also available.

### Studio Settings

Users can change their painting level, change their preferred painting medium, and enable or disable confirmation sounds.

## Application Navigation

Home Screen → Painting Level → Painting Medium → Painting Studio

The Painting Studio provides access to:

- Painting Lessons
- Color Theory
- Mixing Lab
- Studio Settings

## Development Tools and Technologies

| Technology | Purpose |
|---|---|
| Java | Application logic and functionality |
| XML | Android layouts and resources |
| Android Studio | Integrated development environment |
| Android SDK | Android application development |
| Android Emulator | Application testing |
| Gradle | Build automation and dependency management |
| Git | Local version control |
| GitHub | Repository hosting and project documentation |
| SharedPreferences | Local data persistence |
| Android Canvas | Interactive color wheel rendering |
| Accelerometer | Motion detection |
| ChatGPT | AI-assisted development and troubleshooting |

## Data Storage and Architecture

PaintLab uses a local, offline application architecture.

Android SharedPreferences stores user selections, lesson completion records, and application preferences.

A remote database, cloud server, and user authentication system are not required for the current version.

This approach reduces infrastructure complexity and allows artists to access educational content without an active internet connection.

## Installation Instructions

### Requirements

- Android Studio
- Compatible Android SDK
- Android emulator or compatible Android device
- Git

### Running PaintLab

1. Clone or download this GitHub repository.
2. Open Android Studio.
3. Select the option to open an existing project.
4. Navigate to the PaintLab project folder.
5. Allow Gradle to synchronize the project dependencies.
6. Select an Android emulator or connected Android device.
7. Click Run to build and launch the application.

Repository:

https://github.com/RoseCipherX/PaintLab

## Application Testing

The application was tested using an Android 11 (API 30) virtual device.

Testing included:

- Application installation and launch
- Screen navigation
- Painting level selection
- Painting medium selection
- Educational image rendering
- Interactive color wheel selection
- Color-mixing results
- Lesson completion tracking
- Progress persistence after restarting
- Manual Mixing Lab reset
- Simulated accelerometer input

## Known Limitations

- Confirmation sound playback could not be verified in the emulator.
- Additional testing on physical Android devices is recommended.
- Virtual color mixtures approximate traditional paint combinations and do not precisely simulate physical pigments.
- The current version contains a limited selection of educational lessons.

## Version Changelog

### Initial Development — Previous

- Established the application concept and educational objectives.
- Created the Android Studio project.
- Designed the cream and sage-green user interface.
- Implemented basic navigation and painting selections.
- Developed the initial educational screens.

### Version 1.0.0 — Current

- Expanded painting lessons and educational instructions.
- Added educational illustrations.
- Implemented an interactive color wheel.
- Developed the interactive Mixing Lab.
- Added persistent lesson completion tracking.
- Implemented accelerometer-based reset functionality.
- Added manual reset functionality.
- Improved navigation and interface consistency.
- Established Git version control.
- Published the application source code to GitHub.

### Version 1.1.0 — Proposed Future Updates

- Expand the painting lesson library.
- Introduce additional painting media.
- Add more detailed pigment-mixing simulations.
- Introduce instructional videos.
- Improve accessibility features.
- Expand progress tracking.
- Conduct additional physical-device testing.

## Developer Reflection

Developing PaintLab provided an opportunity to combine my personal interest in traditional painting with Android application development.

Throughout this project, I gained practical experience in user interface design, Java programming, event handling, local data persistence, sensor integration, application testing, debugging, and version control.

One of the most challenging aspects of development was resolving technical configuration issues within Android Studio and Git. These challenges reinforced the importance of troubleshooting, testing, and understanding how different development tools work together.

PaintLab demonstrates how mobile technology can support traditional artistic education without replacing the physical experience of creating art.

## AI Assistance Disclosure

ChatGPT was used to help with code generation, the creation of educational illustrations, and debugging. Implementation and emulator testing were conducted through an iterative, AI-assisted development process.

---

**PaintLab | Learn. Mix. Create.**

Discover your creativity, one brushstroke at a time.
